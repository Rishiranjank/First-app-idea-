package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.BookingEntity
import com.example.data.BookingStatus
import com.example.data.ChatMessageEntity
import com.example.data.DATE_SLOTS
import com.example.data.GpsLocationResult
import com.example.data.HomeServiceRepository
import com.example.data.INDIAN_CITIES
import com.example.data.IndianCity
import com.example.data.LocationHelper
import com.example.data.LocationMode
import com.example.data.PaymentMethod
import com.example.data.ProviderDirectoryItem
import com.example.data.ProviderWithDistance
import com.example.data.SERVICE_CATALOG
import com.example.data.SERVICE_PROVIDERS_DIRECTORY
import com.example.data.ServiceCatalogItem
import com.example.data.ServiceProfession
import com.example.data.TIME_SLOTS
import com.example.data.UserEntity
import com.example.data.UserRole
import com.example.data.calculateDistanceKm
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuthMode { LOGIN, REGISTER }

data class AuthFormState(
    val mode: AuthMode = AuthMode.LOGIN,
    val phone: String = "",
    val otpSent: Boolean = false,
    val generatedOtp: String = "",
    val otpInput: String = "",
    val fullName: String = "",
    val selectedRole: UserRole = UserRole.CUSTOMER,
    val selectedProfessions: Set<ServiceProfession> = setOf(ServiceProfession.PLUMBER),
    val selectedCity: String = "${INDIAN_CITIES.first().locality}, ${INDIAN_CITIES.first().city} (${INDIAN_CITIES.first().pinCode})",
    val selectedCityPreset: IndianCity? = null,
    val showCitySuggestions: Boolean = false,
    val experienceYears: Int = 3,
    val errorMessage: String? = null,
    val isLoading: Boolean = false
)

data class CustomerUiState(
    val searchQuery: String = "",
    val selectedCategory: ServiceProfession? = null,
    val selectedServiceForBooking: ServiceCatalogItem? = null,
    val bookingDate: String = DATE_SLOTS.first(),
    val bookingSlot: String = TIME_SLOTS[1],
    val bookingAddress: String = "Flat 302, Sunrise Residency, Near Main Market",
    val bookingNotes: String = "",
    val showLocationSheet: Boolean = false,
    val showLocationControls: Boolean = true,
    val bookingFilter: BookingStatus? = null,
    val ratingBookingTarget: BookingEntity? = null,
    // Location Mode: GPS vs Manual Pincode/City
    val locationMode: LocationMode = LocationMode.PINCODE,
    val locationInput: String = "",
    val activeLocationLabel: String = INDIAN_CITIES.first().displayShort,
    val activePincode: String = INDIAN_CITIES.first().pinCode,
    val activeLatitude: Double = INDIAN_CITIES.first().latitude,
    val activeLongitude: Double = INDIAN_CITIES.first().longitude,
    val isLocatingGps: Boolean = false,
    val isSearchingLocation: Boolean = false,
    val locationError: String? = null,
    val gpsUsedLast: Boolean = false,
    val radiusKm: Double = 10.0,
    val selectedProviderBookingNote: String? = null,
    val selectedPaymentMethod: PaymentMethod = PaymentMethod.UPI,
    val utrNumber: String = "",
    val paymentScreenshotUri: String = "",
    val paymentError: String? = null
)

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val repository = HomeServiceRepository(
        userDao = db.userDao(),
        bookingDao = db.bookingDao(),
        chatDao = db.chatDao(),
        sessionDao = db.sessionDao()
    )

    val currentUser: StateFlow<UserEntity?> = repository.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val customerBookings: StateFlow<List<BookingEntity>> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else repository.observeCustomerBookings(user.phone)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProviderJobs: StateFlow<List<BookingEntity>> = repository.allBookings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _authState = MutableStateFlow(AuthFormState())
    val authState: StateFlow<AuthFormState> = _authState.asStateFlow()

    private val _customerState = MutableStateFlow(CustomerUiState())
    val customerState: StateFlow<CustomerUiState> = _customerState.asStateFlow()

    private val _sessionResolved = MutableStateFlow(false)
    val sessionResolved: StateFlow<Boolean> = _sessionResolved.asStateFlow()

    private val _activeChatBooking = MutableStateFlow<BookingEntity?>(null)
    val activeChatBooking: StateFlow<BookingEntity?> = _activeChatBooking.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeChatMessages: StateFlow<List<ChatMessageEntity>> = _activeChatBooking.flatMapLatest { booking ->
        if (booking == null) flowOf(emptyList()) else repository.observeChatMessages(booking.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    // Providers strictly within 10 km radius using Haversine formula, sorted nearest first
    val nearbyProviders: StateFlow<List<ProviderWithDistance>> =
        combine(_customerState) { states ->
            val st = states[0]
            val q = st.searchQuery.trim().lowercase()
            SERVICE_PROVIDERS_DIRECTORY
                .map { provider ->
                    val dist = calculateDistanceKm(
                        st.activeLatitude,
                        st.activeLongitude,
                        provider.latitude,
                        provider.longitude
                    )
                    ProviderWithDistance(provider = provider, distanceKm = dist)
                }
                .filter { entry ->
                    val withinRadius = entry.distanceKm <= st.radiusKm
                    val matchesCategory = st.selectedCategory == null || entry.provider.profession == st.selectedCategory
                    val matchesQuery = q.isEmpty() ||
                        entry.provider.name.lowercase().contains(q) ||
                        entry.provider.profession.title.lowercase().contains(q) ||
                        entry.provider.city.lowercase().contains(q) ||
                        entry.provider.locality.lowercase().contains(q)
                    withinRadius && matchesCategory && matchesQuery
                }
                .sortedBy { it.distanceKm }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Services strictly limited to professions that have at least one provider within 10 km
    val filteredServices: StateFlow<List<ServiceCatalogItem>> =
        combine(_customerState) { states ->
            val st = states[0]
            val q = st.searchQuery.trim().lowercase()
            val availableProfessionsIn10Km = SERVICE_PROVIDERS_DIRECTORY
                .filter { provider ->
                    calculateDistanceKm(
                        st.activeLatitude,
                        st.activeLongitude,
                        provider.latitude,
                        provider.longitude
                    ) <= st.radiusKm
                }
                .map { it.profession }
                .toSet()

            SERVICE_CATALOG.filter { item ->
                val servedIn10Km = availableProfessionsIn10Km.contains(item.profession)
                val matchesCategory = st.selectedCategory == null || item.profession == st.selectedCategory
                val matchesQuery = q.isEmpty() ||
                    item.name.lowercase().contains(q) ||
                    item.profession.title.lowercase().contains(q) ||
                    item.summary.lowercase().contains(q)
                servedIn10Km && matchesCategory && matchesQuery
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeedData()
            _sessionResolved.value = true
        }
        // Keep customer home location synced to the logged-in user's saved coordinates from Room
        viewModelScope.launch {
            var lastSyncedPhone: String? = null
            currentUser.collect { user ->
                if (user != null && user.phone != lastSyncedPhone) {
                    lastSyncedPhone = user.phone
                    _customerState.update {
                        it.copy(
                            activeLocationLabel = user.city,
                            activePincode = user.pincode,
                            activeLatitude = user.latitude,
                            activeLongitude = user.longitude,
                            locationInput = ""
                        )
                    }
                } else if (user == null) {
                    lastSyncedPhone = null
                }
            }
        }
    }

    // --- Location Mode: GPS & Manual Pincode/City ---

    fun setLocationMode(mode: LocationMode) {
        _customerState.update {
            it.copy(
                locationMode = mode,
                locationError = null,
                showLocationControls = true
            )
        }
    }

    fun toggleLocationControls() {
        _customerState.update {
            it.copy(showLocationControls = !it.showLocationControls)
        }
    }

    fun openChangeLocationPanel() {
        _customerState.update {
            it.copy(
                showLocationControls = true,
                locationMode = LocationMode.PINCODE,
                locationError = null
            )
        }
    }

    fun onLocationInputChange(raw: String) {
        _customerState.update {
            it.copy(locationInput = raw, locationError = null)
        }
    }

    fun searchManualLocation() {
        val raw = _customerState.value.locationInput.trim()
        if (raw.length < 3) {
            _customerState.update {
                it.copy(locationError = "Type a City or 6-digit Pincode (e.g., Doraha, Ludhiana, Delhi).")
            }
            return
        }
        viewModelScope.launch {
            _customerState.update { it.copy(isSearchingLocation = true, locationError = null) }
            val resolved = LocationHelper.resolveManualLocationQuery(getApplication(), raw)
            if (resolved == null) {
                // Unknown custom location -> store 0.0,0.0 so Haversine safely yields 0 providers within 10 km
                _customerState.update {
                    it.copy(
                        isSearchingLocation = false,
                        activeLocationLabel = raw,
                        activePincode = if (raw.all { ch -> ch.isDigit() }) raw else "",
                        activeLatitude = 0.0,
                        activeLongitude = 0.0,
                        gpsUsedLast = false,
                        locationError = null
                    )
                }
                currentUser.value?.let { user ->
                    repository.updateUserLocation(
                        phone = user.phone,
                        city = raw,
                        pincode = if (raw.all { ch -> ch.isDigit() }) raw else "",
                        latitude = 0.0,
                        longitude = 0.0
                    )
                }
                _snackbarEvents.tryEmit("Aapke 10 km ke andar koi provider nahi hai, location badal ke try karein.")
            } else {
                val count = SERVICE_PROVIDERS_DIRECTORY.count {
                    calculateDistanceKm(resolved.latitude, resolved.longitude, it.latitude, it.longitude) <= _customerState.value.radiusKm
                }
                _customerState.update {
                    it.copy(
                        isSearchingLocation = false,
                        activeLocationLabel = resolved.displayName,
                        activePincode = resolved.pincode,
                        activeLatitude = resolved.latitude,
                        activeLongitude = resolved.longitude,
                        gpsUsedLast = false,
                        locationError = null
                    )
                }
                currentUser.value?.let { user ->
                    repository.updateUserLocation(
                        phone = user.phone,
                        city = resolved.displayName,
                        pincode = resolved.pincode,
                        latitude = resolved.latitude,
                        longitude = resolved.longitude
                    )
                }
                if (count == 0) {
                    _snackbarEvents.tryEmit("Aapke 10 km ke andar koi provider nahi hai, location badal ke try karein.")
                } else {
                    _snackbarEvents.tryEmit("Showing $count provider${if (count == 1) "" else "s"} within 10 km of ${resolved.displayName}")
                }
            }
        }
    }

    fun fetchCurrentGpsLocation() {
        viewModelScope.launch {
            _customerState.update {
                it.copy(
                    locationMode = LocationMode.GPS,
                    showLocationControls = true,
                    isLocatingGps = true,
                    locationError = null
                )
            }
            when (val result = LocationHelper.fetchCurrentGpsLocation(getApplication())) {
                is GpsLocationResult.Success -> {
                    val count = SERVICE_PROVIDERS_DIRECTORY.count {
                        calculateDistanceKm(result.latitude, result.longitude, it.latitude, it.longitude) <= _customerState.value.radiusKm
                    }
                    _customerState.update {
                        it.copy(
                            isLocatingGps = false,
                            activeLocationLabel = result.cityLabel,
                            activePincode = result.pincode,
                            activeLatitude = result.latitude,
                            activeLongitude = result.longitude,
                            gpsUsedLast = true,
                            locationError = null
                        )
                    }
                    currentUser.value?.let { user ->
                        repository.updateUserLocation(
                            phone = user.phone,
                            city = result.cityLabel,
                            pincode = result.pincode,
                            latitude = result.latitude,
                            longitude = result.longitude
                        )
                    }
                    if (count == 0) {
                        _snackbarEvents.tryEmit("Aapke 10 km ke andar koi provider nahi hai, location badal ke try karein.")
                    } else {
                        _snackbarEvents.tryEmit("GPS updated: ${result.cityLabel} ($count pro${if (count == 1) "" else "s"} within 10 km)")
                    }
                }

                is GpsLocationResult.Error -> {
                    _customerState.update {
                        it.copy(
                            isLocatingGps = false,
                            locationError = result.message
                        )
                    }
                }
            }
        }
    }

    fun onLocationPermissionDenied() {
        _customerState.update {
            it.copy(
                isLocatingGps = false,
                locationError = "Location permission denied. Switch to Pincode mode to search manually."
            )
        }
    }

    fun selectCityPreset(city: IndianCity) {
        val count = SERVICE_PROVIDERS_DIRECTORY.count {
            calculateDistanceKm(city.latitude, city.longitude, it.latitude, it.longitude) <= _customerState.value.radiusKm
        }
        _customerState.update {
            it.copy(
                activeLocationLabel = city.displayShort,
                activePincode = city.pinCode,
                activeLatitude = city.latitude,
                activeLongitude = city.longitude,
                locationInput = city.pinCode,
                locationMode = LocationMode.PINCODE,
                gpsUsedLast = false,
                locationError = null,
                showLocationSheet = false
            )
        }
        viewModelScope.launch {
            currentUser.value?.let { user ->
                repository.updateUserLocation(
                    phone = user.phone,
                    city = city.displayShort,
                    pincode = city.pinCode,
                    latitude = city.latitude,
                    longitude = city.longitude
                )
            }
        }
        _snackbarEvents.tryEmit("Showing $count provider${if (count == 1) "" else "s"} within 10 km of ${city.displayShort}")
    }

    fun bookNearbyProvider(provider: ProviderDirectoryItem) {
        val matchingService = SERVICE_CATALOG.firstOrNull { it.profession == provider.profession }
            ?: SERVICE_CATALOG.first()
        _customerState.update {
            it.copy(
                selectedServiceForBooking = matchingService.copy(
                    price = provider.startingPrice,
                    name = "${provider.profession.title} • ${provider.name}"
                ),
                bookingDate = DATE_SLOTS.first(),
                bookingSlot = TIME_SLOTS[1],
                bookingNotes = "Preferred provider: ${provider.name} (${provider.locality}, ${provider.city})",
                selectedProviderBookingNote = provider.name
            )
        }
    }

    // --- Auth Actions ---

    fun switchAuthMode(mode: AuthMode) {
        _authState.update {
            it.copy(
                mode = mode,
                otpSent = false,
                otpInput = "",
                generatedOtp = "",
                errorMessage = null
            )
        }
    }

    fun onPhoneChange(raw: String) {
        val digits = raw.filter { it.isDigit() }.take(10)
        _authState.update { it.copy(phone = digits, errorMessage = null) }
    }

    fun onOtpChange(raw: String) {
        val digits = raw.filter { it.isDigit() }.take(4)
        _authState.update { it.copy(otpInput = digits, errorMessage = null) }
    }

    fun onFullNameChange(name: String) {
        _authState.update { it.copy(fullName = name, errorMessage = null) }
    }

    fun onRoleSelect(role: UserRole) {
        _authState.update { it.copy(selectedRole = role, errorMessage = null) }
    }

    fun onToggleProfession(profession: ServiceProfession) {
        _authState.update { state ->
            val next = state.selectedProfessions.toMutableSet()
            if (next.contains(profession)) {
                if (next.size > 1) next.remove(profession)
            } else {
                next.add(profession)
            }
            state.copy(selectedProfessions = next, errorMessage = null)
        }
    }

    fun onAuthLocationTextChange(text: String) {
        _authState.update {
            it.copy(
                selectedCity = text,
                selectedCityPreset = null,
                showCitySuggestions = true,
                errorMessage = null
            )
        }
    }

    fun onAuthCityPresetSelect(city: IndianCity) {
        _authState.update {
            it.copy(
                selectedCity = "${city.locality}, ${city.city} (${city.pinCode})",
                selectedCityPreset = city,
                showCitySuggestions = false,
                errorMessage = null
            )
        }
    }

    fun onAuthSuggestionsVisibilityChange(visible: Boolean) {
        _authState.update { it.copy(showCitySuggestions = visible) }
    }

    fun onExperienceChange(years: Int) {
        _authState.update { it.copy(experienceYears = years.coerceIn(1, 30)) }
    }

    fun sendOtp() {
        val state = _authState.value
        if (state.phone.length != 10) {
            _authState.update { it.copy(errorMessage = "Please enter a valid 10-digit Indian mobile number.") }
            return
        }
        if (state.mode == AuthMode.REGISTER) {
            if (state.fullName.trim().length < 2) {
                _authState.update { it.copy(errorMessage = "Please enter your full name.") }
                return
            }
            if (state.selectedCity.trim().length < 3) {
                _authState.update { it.copy(errorMessage = "Please enter your City, Locality, or Pincode.") }
                return
            }
            if (state.selectedRole == UserRole.PROVIDER && state.selectedProfessions.isEmpty()) {
                _authState.update { it.copy(errorMessage = "Please select at least one profession.") }
                return
            }
        }
        val otp = repository.generateOtp()
        _authState.update {
            it.copy(
                otpSent = true,
                generatedOtp = otp,
                otpInput = "",
                showCitySuggestions = false,
                errorMessage = null
            )
        }
        _snackbarEvents.tryEmit("Demo OTP sent to +91 ${state.phone}: $otp")
    }

    fun resendOtp() {
        val otp = repository.generateOtp()
        _authState.update { it.copy(generatedOtp = otp, otpInput = "", errorMessage = null) }
        _snackbarEvents.tryEmit("New Demo OTP: $otp")
    }

    fun autoFillDemoOtp() {
        _authState.update { it.copy(otpInput = it.generatedOtp, errorMessage = null) }
    }

    fun verifyOtpAndContinue() {
        val state = _authState.value
        if (state.otpInput.length != 4 || state.otpInput != state.generatedOtp) {
            _authState.update { it.copy(errorMessage = "Incorrect OTP. Please enter ${state.generatedOtp}.") }
            return
        }
        viewModelScope.launch {
            _authState.update { it.copy(isLoading = true, errorMessage = null) }
            val existing = repository.findUserByPhone(state.phone)
            if (state.mode == AuthMode.LOGIN) {
                if (existing != null) {
                    repository.loginExistingUser(state.phone)
                    _customerState.update {
                        it.copy(
                            activeLocationLabel = existing.city,
                            activePincode = existing.pincode,
                            activeLatitude = existing.latitude,
                            activeLongitude = existing.longitude
                        )
                    }
                    _authState.value = AuthFormState()
                    _snackbarEvents.tryEmit("Welcome back, ${existing.fullName}!")
                } else {
                    _authState.update {
                        it.copy(
                            isLoading = false,
                            mode = AuthMode.REGISTER,
                            otpSent = false,
                            otpInput = "",
                            errorMessage = "New number! Please complete quick registration below."
                        )
                    }
                }
            } else {
                // Geocode the entered location (preset or custom typed text)
                val preset = state.selectedCityPreset
                val rawLocation = state.selectedCity.trim()
                val resolved = if (preset != null) {
                    Triple(preset.displayShort, preset.pinCode, preset.latitude to preset.longitude)
                } else {
                    val geo = LocationHelper.resolveManualLocationQuery(getApplication(), rawLocation)
                    if (geo != null) {
                        Triple(geo.displayName, geo.pincode, geo.latitude to geo.longitude)
                    } else {
                        val digitsPin = Regex("\\b\\d{6}\\b").find(rawLocation)?.value ?: ""
                        Triple(rawLocation, digitsPin, 0.0 to 0.0)
                    }
                }
                val (savedLabel, savedPin, latLng) = resolved

                val created = repository.registerUser(
                    phone = state.phone,
                    fullName = state.fullName,
                    role = state.selectedRole,
                    professions = state.selectedProfessions,
                    city = savedLabel,
                    pincode = savedPin,
                    latitude = latLng.first,
                    longitude = latLng.second,
                    experienceYears = state.experienceYears
                )
                _customerState.update {
                    it.copy(
                        activeLocationLabel = created.city,
                        activePincode = created.pincode,
                        activeLatitude = created.latitude,
                        activeLongitude = created.longitude,
                        locationInput = ""
                    )
                }
                _authState.value = AuthFormState()
                val roleLabel = if (created.getRoleEnum() == UserRole.PROVIDER) "Service Provider" else "Customer"
                _snackbarEvents.tryEmit("Registered as $roleLabel! Location saved: ${created.city}")
            }
        }
    }

    fun quickDemoLogin(role: UserRole) {
        viewModelScope.launch {
            val phone = if (role == UserRole.CUSTOMER) "9876543210" else "9876500001"
            val name = if (role == UserRole.CUSTOMER) "Aarav Patel" else "Rajesh Kumar"
            val profs = if (role == UserRole.PROVIDER) {
                setOf(ServiceProfession.PLUMBER, ServiceProfession.ELECTRICIAN, ServiceProfession.AC_REPAIR)
            } else emptySet()
            val defaultCity = INDIAN_CITIES.first() // Doraha, Ludhiana (141421)
            repository.registerUser(
                phone = phone,
                fullName = name,
                role = role,
                professions = profs,
                city = defaultCity.displayShort,
                pincode = defaultCity.pinCode,
                latitude = defaultCity.latitude,
                longitude = defaultCity.longitude,
                experienceYears = 6
            )
            _customerState.update {
                it.copy(
                    activeLocationLabel = defaultCity.displayShort,
                    activePincode = defaultCity.pinCode,
                    activeLatitude = defaultCity.latitude,
                    activeLongitude = defaultCity.longitude
                )
            }
            _authState.value = AuthFormState()
        }
    }

    fun backFromOtp() {
        _authState.update { it.copy(otpSent = false, otpInput = "", errorMessage = null) }
    }

    // --- Customer Home & Booking Actions ---

    fun onSearchQueryChange(query: String) {
        _customerState.update { it.copy(searchQuery = query) }
    }

    fun onCategorySelect(profession: ServiceProfession?) {
        _customerState.update {
            val next = if (it.selectedCategory == profession) null else profession
            it.copy(selectedCategory = next)
        }
    }

    fun openBookingSheet(service: ServiceCatalogItem) {
        _customerState.update {
            it.copy(
                selectedServiceForBooking = service,
                bookingDate = DATE_SLOTS.first(),
                bookingSlot = TIME_SLOTS[1],
                bookingNotes = "",
                selectedProviderBookingNote = null,
                utrNumber = "",
                paymentScreenshotUri = "",
                paymentError = null
            )
        }
    }

    fun dismissBookingSheet() {
        _customerState.update {
            it.copy(
                selectedServiceForBooking = null,
                selectedProviderBookingNote = null,
                paymentError = null
            )
        }
    }

    fun onBookingDateSelect(date: String) {
        _customerState.update { it.copy(bookingDate = date) }
    }

    fun onBookingSlotSelect(slot: String) {
        _customerState.update { it.copy(bookingSlot = slot) }
    }

    fun onBookingAddressChange(address: String) {
        _customerState.update { it.copy(bookingAddress = address) }
    }

    fun onBookingNotesChange(notes: String) {
        _customerState.update { it.copy(bookingNotes = notes) }
    }

    fun onPaymentMethodSelect(method: PaymentMethod) {
        _customerState.update { it.copy(selectedPaymentMethod = method, paymentError = null) }
    }

    fun onUtrChange(raw: String) {
        val digits = raw.filter { it.isDigit() }.take(12)
        _customerState.update { it.copy(utrNumber = digits, paymentError = null) }
    }

    fun onPaymentScreenshotPicked(uri: String) {
        _customerState.update { it.copy(paymentScreenshotUri = uri, paymentError = null) }
    }

    fun confirmBooking(onSuccess: () -> Unit = {}) {
        val service = _customerState.value.selectedServiceForBooking ?: return
        val user = currentUser.value ?: return
        val st = _customerState.value

        if (st.selectedPaymentMethod == PaymentMethod.UPI) {
            if (st.utrNumber.length != 12) {
                _customerState.update {
                    it.copy(paymentError = "Please enter the valid 12-digit UTR / Transaction ID.")
                }
                return
            }
            if (st.paymentScreenshotUri.isBlank()) {
                _customerState.update {
                    it.copy(paymentError = "Please upload your payment screenshot before tapping I Have Paid.")
                }
                return
            }
        }

        val address = st.bookingAddress.ifBlank { st.activeLocationLabel }
        viewModelScope.launch {
            val booking = repository.createBooking(
                service = service,
                user = user.copy(city = st.activeLocationLabel),
                address = address,
                date = st.bookingDate,
                slot = st.bookingSlot,
                notes = st.bookingNotes,
                paymentMethod = st.selectedPaymentMethod,
                utrNumber = st.utrNumber,
                paymentScreenshotUri = st.paymentScreenshotUri
            )
            _customerState.update {
                it.copy(
                    selectedServiceForBooking = null,
                    selectedProviderBookingNote = null,
                    utrNumber = "",
                    paymentScreenshotUri = "",
                    paymentError = null
                )
            }
            val msg = if (st.selectedPaymentMethod == PaymentMethod.UPI) {
                "Booking ${booking.id} submitted • Payment Verification Pending"
            } else {
                "Booking ${booking.id} confirmed • Pay Cash After Service"
            }
            _snackbarEvents.tryEmit(msg)
            onSuccess()
        }
    }

    fun verifyPayment(bookingId: String) {
        viewModelScope.launch {
            repository.verifyPayment(bookingId)
            _snackbarEvents.tryEmit("Payment verified! Booking $bookingId is now Confirmed.")
        }
    }

    // --- In-App Booking Chat ---

    fun openChat(booking: BookingEntity) {
        _activeChatBooking.value = booking
    }

    fun closeChat() {
        _activeChatBooking.value = null
    }

    fun sendChatMessage(text: String) {
        val booking = _activeChatBooking.value ?: return
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.sendChatMessage(booking.id, user, text)
        }
    }

    fun notifyMessage(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    fun setLocationSheetVisible(visible: Boolean) {
        _customerState.update { it.copy(showLocationSheet = visible) }
    }

    fun setBookingFilter(status: BookingStatus?) {
        _customerState.update { it.copy(bookingFilter = status) }
    }

    fun cancelBooking(bookingId: String) {
        viewModelScope.launch {
            repository.cancelBooking(bookingId)
            _snackbarEvents.tryEmit("Booking $bookingId cancelled.")
        }
    }

    fun openRatingDialog(booking: BookingEntity) {
        _customerState.update { it.copy(ratingBookingTarget = booking) }
    }

    fun dismissRatingDialog() {
        _customerState.update { it.copy(ratingBookingTarget = null) }
    }

    fun submitRating(bookingId: String, stars: Int) {
        viewModelScope.launch {
            repository.rateBooking(bookingId, stars)
            _customerState.update { it.copy(ratingBookingTarget = null) }
            _snackbarEvents.tryEmit("Thank you for rating $stars★!")
        }
    }

    // --- Service Provider Actions ---

    fun toggleProviderOnline(online: Boolean) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.setProviderAvailability(user.phone, online)
            _snackbarEvents.tryEmit(if (online) "You are now Online for new jobs." else "Paused new job alerts.")
        }
    }

    fun acceptJob(bookingId: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.acceptJob(bookingId, user)
            _snackbarEvents.tryEmit("Job $bookingId accepted! Customer notified.")
        }
    }

    fun completeJob(bookingId: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.completeJob(bookingId, user)
            _snackbarEvents.tryEmit("Job $bookingId marked Completed! Earnings updated.")
        }
    }

    // --- Shared Account Actions ---

    fun switchRoleDemo() {
        val user = currentUser.value ?: return
        val target = if (user.getRoleEnum() == UserRole.CUSTOMER) UserRole.PROVIDER else UserRole.CUSTOMER
        viewModelScope.launch {
            repository.switchDemoRole(user, target)
            _snackbarEvents.tryEmit("Switched view to ${target.label}")
        }
    }

    fun logout() {
        viewModelScope.launch {
            _activeChatBooking.value = null
            repository.logout()
            _authState.value = AuthFormState()
        }
    }
}
