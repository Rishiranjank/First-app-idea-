package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PinDrop
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WrongLocation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.DATE_SLOTS
import com.example.data.INDIAN_CITIES
import com.example.data.IndianCity
import com.example.data.LocationMode
import com.example.data.PaymentMethod
import com.example.data.ProviderDirectoryItem
import com.example.data.ProviderWithDistance
import com.example.data.ServiceCatalogItem
import com.example.data.ServiceProfession
import com.example.data.TIME_SLOTS
import com.example.data.UPI_PAYEE_NAME
import com.example.data.UPI_PAYEE_VPA
import com.example.data.UserEntity
import com.example.data.formatDistanceKm
import com.example.data.formatInr
import androidx.compose.ui.text.input.KeyboardType
import com.example.ui.CustomerUiState
import com.example.ui.components.BrandHeaderGradient
import com.example.ui.components.PriceDisplay
import com.example.ui.components.PrimaryOrangeButton
import com.example.ui.components.RatingChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.VerifiedProPill
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeContainer
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedContainer
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoBlueContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerHomeScreen(
    user: UserEntity,
    uiState: CustomerUiState,
    services: List<ServiceCatalogItem>,
    nearbyProviders: List<ProviderWithDistance>,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelect: (ServiceProfession?) -> Unit,
    onBookNowClick: (ServiceCatalogItem) -> Unit,
    onBookProviderClick: (ProviderDirectoryItem) -> Unit,
    onLocationModeChange: (LocationMode) -> Unit,
    onLocationInputChange: (String) -> Unit,
    onSearchManualLocation: () -> Unit,
    onRequestGpsLocation: () -> Unit,
    onLocationPermissionDenied: () -> Unit,
    onChangeLocationClick: () -> Unit,
    onOpenLocationPicker: () -> Unit,
    onDismissLocationPicker: () -> Unit,
    onSelectCityPreset: (IndianCity) -> Unit,
    onDismissBookingSheet: () -> Unit,
    onBookingDateSelect: (String) -> Unit,
    onBookingSlotSelect: (String) -> Unit,
    onBookingAddressChange: (String) -> Unit,
    onBookingNotesChange: (String) -> Unit,
    onPaymentMethodSelect: (PaymentMethod) -> Unit,
    onUtrChange: (String) -> Unit,
    onPaymentScreenshotPicked: (String) -> Unit,
    onNotify: (String) -> Unit,
    onConfirmBooking: () -> Unit,
    onOpenBookingsTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val fineGranted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fineGranted || coarseGranted) {
            onRequestGpsLocation()
        } else {
            onLocationPermissionDenied()
        }
    }

    val triggerGpsFetch: () -> Unit = {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            onRequestGpsLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 104.dp)
    ) {
        // Curved Dark Navy Header with Location Toggle (GPS / Pincode) + Search Bars
        item {
            BrandHeaderGradient(
                modifier = Modifier.clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = statusBarTop + 14.dp, bottom = 22.dp, start = 16.dp, end = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Active Location Header Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onOpenLocationPicker)
                                .padding(vertical = 4.dp, horizontal = 4.dp)
                                .testTag("location_picker_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BrandOrange),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (uiState.gpsUsedLast) Icons.Rounded.MyLocation else Icons.Rounded.LocationOn,
                                    contentDescription = "Active location",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (uiState.gpsUsedLast) "GPS Location • 10 km" else "Service Location • 10 km",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.78f)
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = "Change location",
                                        tint = BrandOrange,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = buildString {
                                        append(uiState.activeLocationLabel)
                                        if (uiState.activePincode.isNotBlank()) {
                                            append(" • ")
                                            append(uiState.activePincode)
                                        }
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            onClick = onChangeLocationClick,
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("change_location_button")
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Change",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrandOrange,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        IconButton(
                            onClick = onOpenBookingsTab,
                            modifier = Modifier.testTag("notifications_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsNone,
                                    contentDescription = "View bookings",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    // Dual Location Switcher Panel (GPS vs Pincode)
                    LocationModeControlCard(
                        uiState = uiState,
                        onModeChange = onLocationModeChange,
                        onLocationInputChange = onLocationInputChange,
                        onSubmitManualSearch = {
                            focusManager.clearFocus()
                            onSearchManualLocation()
                        },
                        onUseCurrentGpsClick = triggerGpsFetch,
                        onQuickCityClick = onSelectCityPreset
                    )

                    // Greeting line
                    Text(
                        text = "Namaste, ${user.fullName.substringBefore(" ")} 👋",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )

                    // Service Search Bar
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        shadowElevation = 4.dp
                    ) {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = {
                                Text(
                                    text = "Search AC repair, plumber, cleaning…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF7B8798),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "Search services",
                                    tint = BrandOrange
                                )
                            },
                            trailingIcon = {
                                if (uiState.searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { onSearchQueryChange("") },
                                        modifier = Modifier.testTag("clear_search_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Clear search",
                                            tint = BrandNavy
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedTextColor = BrandNavy,
                                unfocusedTextColor = BrandNavy,
                                cursorColor = BrandOrange
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_search_input")
                        )
                    }
                }
            }
        }

        // Service Categories Section (All 6 professions)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(
                    title = "Categories",
                    subtitle = "Filter providers & services by skill",
                    actionLabel = if (uiState.selectedCategory != null) "Show All" else null,
                    onActionClick = if (uiState.selectedCategory != null) {
                        { onCategorySelect(null) }
                    } else null
                )

                val rows = ServiceProfession.entries.chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { triple ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            triple.forEach { profession ->
                                CategoryGridCard(
                                    profession = profession,
                                    selected = uiState.selectedCategory == profession,
                                    onClick = { onCategorySelect(profession) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Nearby Service Providers Within 10 km Section
        item {
            val radiusText = if (uiState.radiusKm % 1.0 == 0.0) uiState.radiusKm.toInt().toString() else uiState.radiusKm.toString()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SectionHeader(
                    title = "Providers Within $radiusText km",
                    subtitle = "${nearbyProviders.size} verified pro${if (nearbyProviders.size == 1) "" else "s"} near ${uiState.activeLocationLabel}"
                )
            }
        }

        if (nearbyProviders.isEmpty()) {
            item {
                EmptyNearbyProvidersState(
                    locationLabel = uiState.activeLocationLabel,
                    onSelectPreset = onSelectCityPreset,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        } else {
            items(nearbyProviders, key = { it.provider.id }) { entry ->
                NearbyProviderCard(
                    entry = entry,
                    onBookClick = { onBookProviderClick(entry.provider) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }

        // Promotional Hero Banner (using generated img_hero_services.jpg)
        if (uiState.searchQuery.isBlank() && uiState.selectedCategory == null) {
            item {
                PromoHeroBanner(
                    onBookAcClick = {
                        services.firstOrNull { it.profession == ServiceProfession.AC_REPAIR }
                            ?.let(onBookNowClick)
                    },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp)
                )
            }
        }

        // Brand Promise Strip
        if (uiState.searchQuery.isBlank()) {
            item {
                LazyRow(
                    modifier = Modifier.padding(top = 4.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        PromiseBadge(
                            icon = Icons.Rounded.Verified,
                            title = "Background Verified",
                            subtitle = "ID & skill checked pros"
                        )
                    }
                    item {
                        PromiseBadge(
                            icon = Icons.Rounded.Shield,
                            title = "₹100 Off First Booking",
                            subtitle = "On orders above ₹500"
                        )
                    }
                    item {
                        PromiseBadge(
                            icon = Icons.Rounded.AccessTime,
                            title = "60-Min Arrival",
                            subtitle = "On-time slot guarantee"
                        )
                    }
                }
            }
        }

        // Popular Services Header
        item {
            val sectionTitle = when {
                uiState.selectedCategory != null -> "${uiState.selectedCategory.title} Services"
                uiState.searchQuery.isNotBlank() -> "Matching Services"
                else -> "Popular Services"
            }
            val sectionSub = "${services.size} top-rated packages in ${uiState.activeLocationLabel}"
            SectionHeader(
                title = sectionTitle,
                subtitle = sectionSub,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 12.dp)
            )
        }

        if (services.isEmpty()) {
            if (nearbyProviders.isNotEmpty()) {
                item {
                    EmptySearchState(
                        query = uiState.searchQuery,
                        onReset = {
                            onSearchQueryChange("")
                            onCategorySelect(null)
                        }
                    )
                }
            }
        } else {
            items(services, key = { it.id }) { service ->
                PopularServiceCard(
                    service = service,
                    onBookNowClick = { onBookNowClick(service) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }
    }

    // Location Selector Sheet
    if (uiState.showLocationSheet) {
        ModalBottomSheet(
            onDismissRequest = onDismissLocationPicker,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Select Service Location",
                    style = MaterialTheme.typography.titleLarge,
                    color = BrandNavy,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "See verified providers within 10 km of your pincode or GPS",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                INDIAN_CITIES.forEach { city ->
                    val isSelected = uiState.activeLocationLabel == city.displayShort
                    Surface(
                        onClick = { onSelectCityPreset(city) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) BrandOrangeContainer.copy(alpha = 0.6f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = if (isSelected) BorderStroke(1.5.dp, BrandOrange) else null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = if (isSelected) BrandOrange else BrandNavy
                                )
                                Column {
                                    Text(
                                        text = city.locality,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = BrandNavy,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${city.city} • Pincode ${city.pinCode}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected city",
                                    tint = BrandOrange
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Booking Confirmation Bottom Sheet
    val targetService = uiState.selectedServiceForBooking
    if (targetService != null) {
        BookingBottomSheet(
            service = targetService,
            city = uiState.activeLocationLabel,
            selectedDate = uiState.bookingDate,
            selectedSlot = uiState.bookingSlot,
            address = uiState.bookingAddress,
            notes = uiState.bookingNotes,
            selectedPaymentMethod = uiState.selectedPaymentMethod,
            utrNumber = uiState.utrNumber,
            paymentScreenshotUri = uiState.paymentScreenshotUri,
            paymentError = uiState.paymentError,
            onDateSelect = onBookingDateSelect,
            onSlotSelect = onBookingSlotSelect,
            onAddressChange = onBookingAddressChange,
            onNotesChange = onBookingNotesChange,
            onPaymentMethodSelect = onPaymentMethodSelect,
            onUtrChange = onUtrChange,
            onPaymentScreenshotPicked = onPaymentScreenshotPicked,
            onNotify = onNotify,
            onDismiss = onDismissBookingSheet,
            onConfirm = onConfirmBooking
        )
    }
}

@Composable
private fun LocationModeControlCard(
    uiState: CustomerUiState,
    onModeChange: (LocationMode) -> Unit,
    onLocationInputChange: (String) -> Unit,
    onSubmitManualSearch: () -> Unit,
    onUseCurrentGpsClick: () -> Unit,
    onQuickCityClick: (IndianCity) -> Unit
) {
    val quickPresets = listOf(
        INDIAN_CITIES.first { it.locality == "Doraha" },
        INDIAN_CITIES.first { it.locality == "Ludhiana Central" },
        INDIAN_CITIES.first { it.locality == "Connaught Place" },
        INDIAN_CITIES.first { it.locality == "Sector 17" },
        INDIAN_CITIES.first { it.locality == "Indiranagar" }
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Segmented Toggle: GPS vs Pincode
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = BrandNavy.copy(alpha = 0.55f)
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    LocationTogglePill(
                        label = "GPS",
                        icon = Icons.Rounded.MyLocation,
                        selected = uiState.locationMode == LocationMode.GPS,
                        onClick = { onModeChange(LocationMode.GPS) },
                        testTag = "toggle_location_gps",
                        modifier = Modifier.weight(1f)
                    )
                    LocationTogglePill(
                        label = "Pincode",
                        icon = Icons.Rounded.PinDrop,
                        selected = uiState.locationMode == LocationMode.PINCODE,
                        onClick = { onModeChange(LocationMode.PINCODE) },
                        testTag = "toggle_location_pincode",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            AnimatedContent(
                targetState = uiState.locationMode,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "location_mode_content"
            ) { mode ->
                if (mode == LocationMode.GPS) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onUseCurrentGpsClick,
                            enabled = !uiState.isLocatingGps,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandOrange,
                                contentColor = Color.White,
                                disabledContainerColor = BrandOrange.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("use_current_location_button")
                        ) {
                            if (uiState.isLocatingGps) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Getting GPS location…", fontWeight = FontWeight.Bold)
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.MyLocation,
                                    contentDescription = "Use GPS",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Use My Current Location", fontWeight = FontWeight.Bold)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.14f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NearMe,
                                    contentDescription = null,
                                    tint = Color(0xFF7BFFB5),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = String.format(
                                        Locale.US,
                                        "Active: %.4f°N, %.4f°E • Within 10 km",
                                        uiState.activeLatitude,
                                        uiState.activeLongitude
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White
                            ) {
                                OutlinedTextField(
                                    value = uiState.locationInput,
                                    onValueChange = onLocationInputChange,
                                    placeholder = {
                                        Text(
                                            text = "Type City or Pincode",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF7B8798),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.PinDrop,
                                            contentDescription = "Pincode or city",
                                            tint = BrandOrange,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    trailingIcon = {
                                        if (uiState.locationInput.isNotEmpty()) {
                                            IconButton(onClick = { onLocationInputChange("") }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Clear pincode",
                                                    tint = BrandNavy,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(onSearch = { onSubmitManualSearch() }),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color.Transparent,
                                        unfocusedBorderColor = Color.Transparent,
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        focusedTextColor = BrandNavy,
                                        unfocusedTextColor = BrandNavy,
                                        cursorColor = BrandOrange
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("pincode_search_input")
                                )
                            }

                            Button(
                                onClick = onSubmitManualSearch,
                                enabled = !uiState.isSearchingLocation,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrandOrange,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                modifier = Modifier
                                    .height(54.dp)
                                    .testTag("pincode_search_button")
                            ) {
                                if (uiState.isSearchingLocation) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Text(
                                        text = "Find",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Quick Pincode/City suggestion chips
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(quickPresets) { preset ->
                                val isCurrent = uiState.activePincode == preset.pinCode
                                Surface(
                                    onClick = { onQuickCityClick(preset) },
                                    shape = RoundedCornerShape(50),
                                    color = if (isCurrent) BrandOrange else Color.White.copy(alpha = 0.16f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isCurrent) BrandOrange else Color.White.copy(alpha = 0.25f)
                                    ),
                                    modifier = Modifier
                                        .height(40.dp)
                                        .testTag("quick_city_${preset.pinCode}")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 11.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${if (preset.locality == "Connaught Place") "Delhi" else if (preset.locality == "Ludhiana Central") "Ludhiana" else preset.locality} (${preset.pinCode})",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Location Error Notice if any
            if (uiState.locationError != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ErrorRedContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = uiState.locationError,
                        style = MaterialTheme.typography.labelSmall,
                        color = ErrorRed,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LocationTogglePill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(9.dp),
        color = if (selected) Color.White else Color.Transparent,
        modifier = modifier
            .height(48.dp)
            .testTag(testTag)
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) BrandOrange else Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) BrandNavy else Color.White.copy(alpha = 0.85f),
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun NearbyProviderCard(
    entry: ProviderWithDistance,
    onBookClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val provider = entry.provider
    val profession = provider.profession

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("nearby_provider_${provider.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(profession.accentColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = profession.icon,
                            contentDescription = profession.title,
                            tint = profession.accentColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = provider.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = BrandNavy,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${profession.title} • ${provider.experienceYears} yrs exp",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Distance Pill (e.g., "3.2 km away")
                Surface(
                    shape = RoundedCornerShape(50),
                    color = BrandOrangeContainer,
                    border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NearMe,
                            contentDescription = "Distance",
                            tint = BrandOrange,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = formatDistanceKm(entry.distanceKm),
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandOrange,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }

            // City + Rating + Jobs Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = "City",
                        tint = InfoBlue,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${provider.locality}, ${provider.city}",
                        style = MaterialTheme.typography.bodySmall,
                        color = BrandNavy,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                RatingChip(
                    rating = provider.rating,
                    reviewCount = "${provider.completedJobs} jobs"
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Price + Available Tag + Book Now
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Starts at ${formatInr(provider.startingPrice)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = BrandNavy,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = SuccessGreenContainer,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Text(
                            text = "Available Today",
                            style = MaterialTheme.typography.labelSmall,
                            color = SuccessGreen,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Button(
                    onClick = onBookClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandOrange,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("book_provider_${provider.id}")
                ) {
                    Text(
                        text = "Book Now",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyNearbyProvidersState(
    locationLabel: String,
    onSelectPreset: (IndianCity) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = InfoBlueContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, InfoBlue.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.WrongLocation,
                contentDescription = null,
                tint = BrandNavy,
                modifier = Modifier.size(34.dp)
            )
            Text(
                text = "Aapke 10 km ke andar koi provider nahi hai, location badal ke try karein.",
                style = MaterialTheme.typography.titleSmall,
                color = BrandNavy,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Location: $locationLabel • Pick a nearby hub below:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Doraha", "Ludhiana Central", "Connaught Place").forEach { key ->
                    val city = INDIAN_CITIES.first { it.locality == key }
                    Surface(
                        onClick = { onSelectPreset(city) },
                        shape = RoundedCornerShape(50),
                        color = BrandOrange,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (key == "Connaught Place") "Delhi" else if (key == "Ludhiana Central") "Ludhiana" else key,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PromoHeroBanner(
    onBookAcClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(172.dp),
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 4.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_services),
                contentDescription = "Trusted Indian home service expert",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.0f to BrandNavy.copy(alpha = 0.94f),
                                0.56f to BrandNavy.copy(alpha = 0.80f),
                                1.0f to Color.Transparent
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.68f)
                    .padding(18.dp)
                    .align(Alignment.CenterStart),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = BrandOrange
                ) {
                    Text(
                        text = "FLAT ₹100 OFF",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "Expert Home Care,\nRight on Time",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 22.sp
                )
                Button(
                    onClick = onBookAcClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = BrandNavy
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("hero_cta_button")
                ) {
                    Text(
                        text = "Book AC Service",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryGridCard(
    profession: ServiceProfession,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(98.dp)
            .testTag("category_${profession.name.lowercase()}"),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) BrandNavy else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) BrandOrange else MaterialTheme.colorScheme.outlineVariant
        ),
        shadowElevation = if (selected) 4.dp else 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (selected) BrandOrange else profession.accentColor.copy(alpha = 0.13f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = profession.icon,
                    contentDescription = profession.title,
                    tint = if (selected) Color.White else profession.accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = profession.shortLabel,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else BrandNavy,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "From ₹${profession.startingPrice}",
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PromiseBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(BrandOrangeContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = BrandOrange,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = BrandNavy,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PopularServiceCard(
    service: ServiceCatalogItem,
    onBookNowClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("service_card_${service.id}"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 108.dp, height = 118.dp)
                    .clip(RoundedCornerShape(14.dp))
            ) {
                Image(
                    painter = painterResource(id = service.imageRes),
                    contentDescription = service.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (service.badge != null) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp),
                        shape = RoundedCornerShape(6.dp),
                        color = BrandNavy
                    ) {
                        Text(
                            text = service.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = service.profession.title.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = BrandOrange,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccessTime,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = service.duration,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = service.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = BrandNavy,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                RatingChip(
                    rating = service.rating,
                    reviewCount = service.reviewCount
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PriceDisplay(
                        price = service.price,
                        originalPrice = service.originalPrice
                    )
                    Button(
                        onClick = onBookNowClick,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandOrange,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("book_now_${service.id}")
                    ) {
                        Text(
                            text = "Book Now",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptySearchState(
    query: String,
    onReset: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(BrandOrangeContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.SearchOff,
                contentDescription = null,
                tint = BrandOrange,
                modifier = Modifier.size(32.dp)
            )
        }
        Text(
            text = "No matching services found",
            style = MaterialTheme.typography.titleMedium,
            color = BrandNavy,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = if (query.isNotBlank()) "We couldn't find results for \"$query\". Try searching AC, plumber, or cleaning."
            else "Reset filters to explore all available home services.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        TextButton(onClick = onReset) {
            Text(
                text = "Reset Filters",
                style = MaterialTheme.typography.labelLarge,
                color = BrandOrange,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BookingBottomSheet(
    service: ServiceCatalogItem,
    city: String,
    selectedDate: String,
    selectedSlot: String,
    address: String,
    notes: String,
    selectedPaymentMethod: PaymentMethod,
    utrNumber: String,
    paymentScreenshotUri: String,
    paymentError: String?,
    onDateSelect: (String) -> Unit,
    onSlotSelect: (String) -> Unit,
    onAddressChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onPaymentMethodSelect: (PaymentMethod) -> Unit,
    onUtrChange: (String) -> Unit,
    onPaymentScreenshotPicked: (String) -> Unit,
    onNotify: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val context = LocalContext.current
    val convenienceFee = 49
    val discount = if (service.price >= 500) 100 else 0
    val total = (service.price + convenienceFee - discount).coerceAtLeast(service.price)

    val screenshotPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            onPaymentScreenshotPicked(uri.toString())
            onNotify("Payment screenshot attached!")
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = service.imageRes),
                    contentDescription = service.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    VerifiedProPill()
                    Text(
                        text = service.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = BrandNavy,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RatingChip(rating = service.rating, reviewCount = service.reviewCount)
                        Text(
                            text = service.duration,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = service.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "What's Included",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrandNavy,
                        fontWeight = FontWeight.Bold
                    )
                    service.includes.forEach { bullet ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = SuccessGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = bullet,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Text(
                text = "Select Date",
                style = MaterialTheme.typography.titleSmall,
                color = BrandNavy,
                fontWeight = FontWeight.Bold
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DATE_SLOTS) { date ->
                    val selected = date == selectedDate
                    Surface(
                        onClick = { onDateSelect(date) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) BrandNavy else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (selected) BrandNavy else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = date,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else BrandNavy,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Text(
                text = "Select Time Slot",
                style = MaterialTheme.typography.titleSmall,
                color = BrandNavy,
                fontWeight = FontWeight.Bold
            )
            val slotRows = TIME_SLOTS.chunked(3)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                slotRows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { slot ->
                            val selected = slot == selectedSlot
                            Surface(
                                onClick = { onSlotSelect(slot) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) BrandOrangeContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    if (selected) 1.5.dp else 1.dp,
                                    if (selected) BrandOrange else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = slot,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) BrandOrange else BrandNavy,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = address,
                onValueChange = onAddressChange,
                label = { Text("Flat / House No. & Landmark ($city)") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = BrandOrange
                    )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("booking_address_input")
            )
            OutlinedTextField(
                value = notes,
                onValueChange = onNotesChange,
                label = { Text("Issue note (optional)") },
                placeholder = { Text("e.g., Call before arriving at gate") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SummaryRow("Service Charge", formatInr(service.price))
                    SummaryRow("Safety & Convenience Fee", formatInr(convenienceFee))
                    if (discount > 0) {
                        SummaryRow("Intro Offer Discount", "- ${formatInr(discount)}", valueColor = SuccessGreen)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Total Payable",
                            style = MaterialTheme.typography.titleSmall,
                            color = BrandNavy,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = formatInr(total),
                            style = MaterialTheme.typography.titleMedium,
                            color = BrandOrange,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Payment Options Section (2 Radio Buttons)
            Text(
                text = "Payment Options",
                style = MaterialTheme.typography.titleSmall,
                color = BrandNavy,
                fontWeight = FontWeight.Bold
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PaymentMethod.entries.forEach { method ->
                    val isSelected = selectedPaymentMethod == method
                    Surface(
                        onClick = { onPaymentMethodSelect(method) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) BrandOrangeContainer.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) BrandOrange else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("payment_option_${method.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { onPaymentMethodSelect(method) },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = BrandOrange,
                                    unselectedColor = BrandNavy
                                )
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = method.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = BrandNavy,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = method.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Expanded QR Code UPI Payment Section
            AnimatedVisibility(visible = selectedPaymentMethod == PaymentMethod.UPI) {
                UpiQrPaymentSection(
                    amount = total,
                    utrNumber = utrNumber,
                    screenshotUri = paymentScreenshotUri,
                    errorMessage = paymentError,
                    onCopyUpiId = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("UPI ID", UPI_PAYEE_VPA))
                        onNotify("UPI ID copied: $UPI_PAYEE_VPA")
                    },
                    onPayWithUpiApp = {
                        val uri = Uri.Builder()
                            .scheme("upi")
                            .authority("pay")
                            .appendQueryParameter("pa", UPI_PAYEE_VPA)
                            .appendQueryParameter("pn", UPI_PAYEE_NAME)
                            .appendQueryParameter("am", total.toString())
                            .appendQueryParameter("cu", "INR")
                            .appendQueryParameter("tn", "Book Your Home Service - ${service.name}")
                            .build()
                        val intent = Intent(Intent.ACTION_VIEW, uri)
                        runCatching {
                            context.startActivity(Intent.createChooser(intent, "Pay with UPI App"))
                        }.onFailure {
                            onNotify("No UPI app found. Please scan the QR code or use Cash After Service.")
                        }
                    },
                    onUtrChange = onUtrChange,
                    onPickScreenshot = {
                        screenshotPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                )
            }

            val confirmLabel = if (selectedPaymentMethod == PaymentMethod.UPI) {
                "I Have Paid • ${formatInr(total)}"
            } else {
                "Confirm Booking (Cash) • ${formatInr(total)}"
            }
            PrimaryOrangeButton(
                text = confirmLabel,
                onClick = onConfirm,
                icon = Icons.Rounded.CheckCircle,
                testTag = "confirm_booking_button",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun UpiQrPaymentSection(
    amount: Int,
    utrNumber: String,
    screenshotUri: String,
    errorMessage: String?,
    onCopyUpiId: () -> Unit,
    onPayWithUpiApp: () -> Unit,
    onUtrChange: (String) -> Unit,
    onPickScreenshot: () -> Unit
) {
    val previewBitmap = rememberUriImageBitmap(screenshotUri)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("upi_qr_section"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.5.dp, BrandNavy.copy(alpha = 0.18f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Scan & Pay ${formatInr(amount)}",
                style = MaterialTheme.typography.titleMedium,
                color = BrandNavy,
                fontWeight = FontWeight.Bold
            )

            // Centered QR Code Image (res/drawable/my_qr.png)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 3.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.my_qr),
                        contentDescription = "UPI QR code for $UPI_PAYEE_NAME",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(196.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Text(
                        text = UPI_PAYEE_NAME,
                        style = MaterialTheme.typography.labelLarge,
                        color = BrandNavy,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // UPI ID row with Copy Button
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "UPI ID",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = UPI_PAYEE_VPA,
                            style = MaterialTheme.typography.titleSmall,
                            color = BrandNavy,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    TextButton(
                        onClick = onCopyUpiId,
                        modifier = Modifier.testTag("copy_upi_id_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy UPI ID",
                            tint = BrandOrange,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Copy",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrandOrange,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Pay with any UPI App Deep Link Button
            Button(
                onClick = onPayWithUpiApp,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandNavy,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("pay_with_upi_app_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Pay with any UPI App",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Field 1: 12-Digit UTR / Transaction ID
            OutlinedTextField(
                value = utrNumber,
                onValueChange = onUtrChange,
                label = { Text("Enter UTR / Transaction ID (12 digit)") },
                placeholder = { Text("e.g., 435678901234") },
                supportingText = {
                    Text("${utrNumber.length}/12 digits entered")
                },
                trailingIcon = {
                    if (utrNumber.length == 12) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Valid UTR",
                            tint = SuccessGreen
                        )
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandOrange,
                    focusedLabelColor = BrandOrange,
                    cursorColor = BrandOrange,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("utr_input_field")
            )

            // Field 2: Upload Payment Screenshot (Zero-Permission Photo Picker)
            Surface(
                onClick = onPickScreenshot,
                shape = RoundedCornerShape(14.dp),
                color = if (screenshotUri.isNotBlank()) SuccessGreenContainer.copy(alpha = 0.65f) else Color.White,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (screenshotUri.isNotBlank()) SuccessGreen else BrandOrange.copy(alpha = 0.55f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("upload_screenshot_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (previewBitmap != null) {
                        Image(
                            bitmap = previewBitmap,
                            contentDescription = "Uploaded payment screenshot preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(BrandOrangeContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (screenshotUri.isNotBlank()) Icons.Rounded.Image else Icons.Rounded.UploadFile,
                                contentDescription = "Upload screenshot",
                                tint = BrandOrange,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (screenshotUri.isNotBlank()) "Payment Screenshot Attached ✓" else "Upload Payment Screenshot",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (screenshotUri.isNotBlank()) SuccessGreen else BrandNavy,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (screenshotUri.isNotBlank()) "Tap to change image" else "Choose from gallery (Paytm / GPay / PhonePe)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (errorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ErrorRedContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = ErrorRed,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Text(
                text = "Note: After tapping 'I Have Paid', booking status stays Payment Verification Pending until verified in Paytm.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    valueColor: Color = BrandNavy
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = valueColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}
