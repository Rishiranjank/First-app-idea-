package com.example.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

sealed class GpsLocationResult {
    data class Success(
        val latitude: Double,
        val longitude: Double,
        val cityLabel: String,
        val pincode: String
    ) : GpsLocationResult()

    data class Error(val message: String) : GpsLocationResult()
}

data class ResolvedLocation(
    val latitude: Double,
    val longitude: Double,
    val displayName: String,
    val city: String,
    val pincode: String
)

object LocationHelper {

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentGpsLocation(context: Context): GpsLocationResult {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return GpsLocationResult.Error("Location service is unavailable on this device.")

        val gpsEnabled = runCatching { locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
        val networkEnabled = runCatching { locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
        val passiveEnabled = runCatching { locationManager.isProviderEnabled(LocationManager.PASSIVE_PROVIDER) }.getOrDefault(false)

        if (!gpsEnabled && !networkEnabled && !passiveEnabled) {
            return GpsLocationResult.Error("GPS is turned off. Please enable Location or switch to Pincode search.")
        }

        // 1. Try fresh fix with timeout
        val provider = when {
            gpsEnabled -> LocationManager.GPS_PROVIDER
            networkEnabled -> LocationManager.NETWORK_PROVIDER
            else -> LocationManager.PASSIVE_PROVIDER
        }

        val freshLocation: Location? = withTimeoutOrNull(8_000L) {
            getSingleLocationFix(context, locationManager, provider)
        }

        // 2. Fallback to most recent last known location across available providers
        val bestLocation: Location? = freshLocation ?: listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        ).mapNotNull { prov ->
            runCatching { locationManager.getLastKnownLocation(prov) }.getOrNull()
        }.maxByOrNull { it.time }

        if (bestLocation == null) {
            return GpsLocationResult.Error("Unable to get a GPS signal right now. Try moving outdoors or use Pincode mode.")
        }

        val resolved = reverseGeocodeOrNearestCity(context, bestLocation.latitude, bestLocation.longitude)
        return GpsLocationResult.Success(
            latitude = bestLocation.latitude,
            longitude = bestLocation.longitude,
            cityLabel = resolved.displayName,
            pincode = resolved.pincode
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun getSingleLocationFix(
        context: Context,
        locationManager: LocationManager,
        provider: String
    ): Location? = suspendCancellableCoroutine { cont ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val cancellationSignal = CancellationSignal()
            cont.invokeOnCancellation { cancellationSignal.cancel() }
            runCatching {
                locationManager.getCurrentLocation(
                    provider,
                    cancellationSignal,
                    context.mainExecutor
                ) { location ->
                    if (cont.isActive) cont.resume(location)
                }
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        } else {
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    runCatching { locationManager.removeUpdates(this) }
                    if (cont.isActive) cont.resume(location)
                }

                @Deprecated("Deprecated in Java")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                override fun onProviderEnabled(provider: String) {}
                override fun onProviderDisabled(provider: String) {}
            }
            cont.invokeOnCancellation { runCatching { locationManager.removeUpdates(listener) } }
            runCatching {
                @Suppress("DEPRECATION")
                locationManager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    suspend fun reverseGeocodeOrNearestCity(
        context: Context,
        latitude: Double,
        longitude: Double
    ): ResolvedLocation = withContext(Dispatchers.IO) {
        if (Geocoder.isPresent()) {
            val address: Address? = runCatching {
                val geocoder = Geocoder(context, Locale("en", "IN"))
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
            }.getOrNull()

            if (address != null) {
                val locality = address.subLocality ?: address.locality ?: address.subAdminArea ?: address.adminArea
                val city = address.locality ?: address.subAdminArea ?: address.adminArea ?: "India"
                val pin = address.postalCode ?: ""
                val display = if (locality != null && locality != city) "$locality, $city" else city
                return@withContext ResolvedLocation(
                    latitude = latitude,
                    longitude = longitude,
                    displayName = display,
                    city = city,
                    pincode = pin
                )
            }
        }

        // Offline fallback: match closest known Indian city coordinates
        val nearest = INDIAN_CITIES.minByOrNull {
            calculateDistanceKm(latitude, longitude, it.latitude, it.longitude)
        } ?: INDIAN_CITIES.first()
        val dist = calculateDistanceKm(latitude, longitude, nearest.latitude, nearest.longitude)
        val label = if (dist <= 25.0) nearest.displayShort else String.format(Locale.US, "%.3f°N, %.3f°E", latitude, longitude)
        ResolvedLocation(
            latitude = latitude,
            longitude = longitude,
            displayName = label,
            city = nearest.city,
            pincode = nearest.pinCode
        )
    }

    suspend fun resolveManualLocationQuery(
        context: Context,
        rawQuery: String
    ): ResolvedLocation? = withContext(Dispatchers.IO) {
        val query = rawQuery.trim()
        if (query.isEmpty()) return@withContext null
        val qLower = query.lowercase(Locale.ROOT)

        // 1. Check exact pincode match first
        val exactPin = INDIAN_CITIES.firstOrNull { it.pinCode == query }
        if (exactPin != null) {
            return@withContext ResolvedLocation(
                latitude = exactPin.latitude,
                longitude = exactPin.longitude,
                displayName = exactPin.displayShort,
                city = exactPin.city,
                pincode = exactPin.pinCode
            )
        }

        // 2. Check locality / city name match in built-in directory (covers Doraha, Ludhiana, Delhi, etc.)
        val matchedCity = INDIAN_CITIES.firstOrNull {
            it.locality.lowercase(Locale.ROOT).contains(qLower) ||
                it.city.lowercase(Locale.ROOT).contains(qLower) ||
                it.pinCode.startsWith(query)
        }
        if (matchedCity != null) {
            return@withContext ResolvedLocation(
                latitude = matchedCity.latitude,
                longitude = matchedCity.longitude,
                displayName = matchedCity.displayShort,
                city = matchedCity.city,
                pincode = matchedCity.pinCode
            )
        }

        // 3. Fallback to Android Geocoder for any other Indian pincode / city
        if (Geocoder.isPresent()) {
            val geocoded: Address? = runCatching {
                val geocoder = Geocoder(context, Locale("en", "IN"))
                @Suppress("DEPRECATION")
                geocoder.getFromLocationName("$query, India", 1)?.firstOrNull()
            }.getOrNull()
            if (geocoded != null) {
                val locality = geocoded.subLocality ?: geocoded.locality ?: query
                val city = geocoded.locality ?: geocoded.subAdminArea ?: geocoded.adminArea ?: query
                val pin = geocoded.postalCode ?: (if (query.all { it.isDigit() }) query else "")
                return@withContext ResolvedLocation(
                    latitude = geocoded.latitude,
                    longitude = geocoded.longitude,
                    displayName = if (locality != city) "$locality, $city" else city,
                    city = city,
                    pincode = pin
                )
            }
        }
        null
    }
}
