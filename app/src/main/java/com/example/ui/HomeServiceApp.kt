package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.UserRole
import com.example.ui.screens.AdminPaymentPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BookingChatScreen
import com.example.ui.screens.CustomerBookingsScreen
import com.example.ui.screens.CustomerHomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProviderDashboardScreen
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeContainer

private data class NavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun HomeServiceApp(
    viewModel: AppViewModel = viewModel()
) {
    val sessionResolved by viewModel.sessionResolved.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val customerState by viewModel.customerState.collectAsStateWithLifecycle()
    val filteredServices by viewModel.filteredServices.collectAsStateWithLifecycle()
    val nearbyProviders by viewModel.nearbyProviders.collectAsStateWithLifecycle()
    val customerBookings by viewModel.customerBookings.collectAsStateWithLifecycle()
    val allProviderJobs by viewModel.allProviderJobs.collectAsStateWithLifecycle()
    val activeChatBooking by viewModel.activeChatBooking.collectAsStateWithLifecycle()
    val activeChatMessages by viewModel.activeChatMessages.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    var selectedTab by rememberSaveable(currentUser?.role) { mutableIntStateOf(0) }
    var showAdminPanel by rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = BrandNavy,
                    contentColor = Color.White,
                    actionColor = BrandOrange,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .padding(
                            start = 12.dp,
                            end = 12.dp,
                            bottom = if (currentUser != null) 88.dp else 16.dp
                        )
                )
            }
        }
    ) { _ ->
        if (!sessionResolved) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BrandNavy),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = BrandOrange, modifier = Modifier.size(40.dp))
            }
            return@Scaffold
        }

        val user = currentUser
        if (user == null) {
            AuthScreen(
                state = authState,
                onSwitchMode = viewModel::switchAuthMode,
                onPhoneChange = viewModel::onPhoneChange,
                onOtpChange = viewModel::onOtpChange,
                onFullNameChange = viewModel::onFullNameChange,
                onRoleSelect = viewModel::onRoleSelect,
                onToggleProfession = viewModel::onToggleProfession,
                onLocationTextChange = viewModel::onAuthLocationTextChange,
                onCityPresetSelect = viewModel::onAuthCityPresetSelect,
                onSuggestionsVisibilityChange = viewModel::onAuthSuggestionsVisibilityChange,
                onExperienceChange = viewModel::onExperienceChange,
                onSendOtp = viewModel::sendOtp,
                onResendOtp = viewModel::resendOtp,
                onAutoFillDemoOtp = viewModel::autoFillDemoOtp,
                onVerifyOtp = viewModel::verifyOtpAndContinue,
                onBackFromOtp = viewModel::backFromOtp,
                onQuickDemoLogin = viewModel::quickDemoLogin
            )
        } else if (showAdminPanel) {
            AdminPaymentPanelScreen(
                allBookings = allProviderJobs,
                onBack = { showAdminPanel = false },
                onVerifyPayment = viewModel::verifyPayment
            )
        } else if (activeChatBooking != null) {
            BookingChatScreen(
                booking = activeChatBooking!!,
                currentUser = user,
                messages = activeChatMessages,
                onBack = viewModel::closeChat,
                onSendMessage = viewModel::sendChatMessage,
                onNotify = viewModel::notifyMessage
            )
        } else {
            val isProvider = user.getRoleEnum() == UserRole.PROVIDER
            val tabs = if (isProvider) {
                listOf(
                    NavTab("Jobs", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard, "nav_jobs"),
                    NavTab("Profile", Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
                )
            } else {
                listOf(
                    NavTab("Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
                    NavTab("Bookings", Icons.Rounded.EventNote, Icons.Outlined.EventNote, "nav_bookings"),
                    NavTab("Profile", Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
                )
            }

            if (selectedTab >= tabs.size) selectedTab = 0

            // Handle system back button cleanly inside secondary tabs
            if (selectedTab != 0) {
                BackHandler { selectedTab = 0 }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 700.dp

                val contentBody: @Composable (Modifier) -> Unit = { bodyMod ->
                    if (isProvider) {
                        when (selectedTab) {
                            0 -> ProviderDashboardScreen(
                                provider = user,
                                allJobs = allProviderJobs,
                                onToggleOnline = viewModel::toggleProviderOnline,
                                onAcceptJob = viewModel::acceptJob,
                                onCompleteJob = viewModel::completeJob,
                                onVerifyPayment = viewModel::verifyPayment,
                                onOpenAdminPanel = { showAdminPanel = true },
                                onOpenChat = viewModel::openChat,
                                onNotify = viewModel::notifyMessage,
                                modifier = bodyMod
                            )
                            else -> ProfileScreen(
                                user = user,
                                onSwitchRole = viewModel::switchRoleDemo,
                                onOpenAdminPanel = { showAdminPanel = true },
                                onLogout = viewModel::logout,
                                modifier = bodyMod
                            )
                        }
                    } else {
                        when (selectedTab) {
                            0 -> CustomerHomeScreen(
                                user = user,
                                uiState = customerState,
                                services = filteredServices,
                                nearbyProviders = nearbyProviders,
                                onSearchQueryChange = viewModel::onSearchQueryChange,
                                onCategorySelect = viewModel::onCategorySelect,
                                onBookNowClick = viewModel::openBookingSheet,
                                onBookProviderClick = viewModel::bookNearbyProvider,
                                onLocationModeChange = viewModel::setLocationMode,
                                onLocationInputChange = viewModel::onLocationInputChange,
                                onSearchManualLocation = viewModel::searchManualLocation,
                                onRequestGpsLocation = viewModel::fetchCurrentGpsLocation,
                                onLocationPermissionDenied = viewModel::onLocationPermissionDenied,
                                onChangeLocationClick = viewModel::openChangeLocationPanel,
                                onOpenLocationPicker = { viewModel.setLocationSheetVisible(true) },
                                onDismissLocationPicker = { viewModel.setLocationSheetVisible(false) },
                                onSelectCityPreset = viewModel::selectCityPreset,
                                onDismissBookingSheet = viewModel::dismissBookingSheet,
                                onBookingDateSelect = viewModel::onBookingDateSelect,
                                onBookingSlotSelect = viewModel::onBookingSlotSelect,
                                onBookingAddressChange = viewModel::onBookingAddressChange,
                                onBookingNotesChange = viewModel::onBookingNotesChange,
                                onPaymentMethodSelect = viewModel::onPaymentMethodSelect,
                                onUtrChange = viewModel::onUtrChange,
                                onPaymentScreenshotPicked = viewModel::onPaymentScreenshotPicked,
                                onNotify = viewModel::notifyMessage,
                                onConfirmBooking = { viewModel.confirmBooking { selectedTab = 1 } },
                                onOpenBookingsTab = { selectedTab = 1 },
                                modifier = bodyMod
                            )
                            1 -> CustomerBookingsScreen(
                                bookings = customerBookings,
                                activeFilter = customerState.bookingFilter,
                                ratingTarget = customerState.ratingBookingTarget,
                                onFilterSelect = viewModel::setBookingFilter,
                                onCancelBooking = viewModel::cancelBooking,
                                onOpenChat = viewModel::openChat,
                                onNotify = viewModel::notifyMessage,
                                onOpenRating = viewModel::openRatingDialog,
                                onDismissRating = viewModel::dismissRatingDialog,
                                onSubmitRating = viewModel::submitRating,
                                onExploreServices = { selectedTab = 0 },
                                modifier = bodyMod
                            )
                            else -> ProfileScreen(
                                user = user,
                                onSwitchRole = viewModel::switchRoleDemo,
                                onOpenAdminPanel = { showAdminPanel = true },
                                onLogout = viewModel::logout,
                                modifier = bodyMod
                            )
                        }
                    }
                }

                if (useNavRail) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            tabs.forEachIndexed { index, tab ->
                                val selected = selectedTab == index
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { selectedTab = index },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = BrandOrange,
                                        selectedTextColor = BrandNavy,
                                        indicatorColor = BrandOrangeContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                        contentBody(Modifier.weight(1f))
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize()) {
                        contentBody(Modifier.fillMaxSize())

                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 8.dp,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        ) {
                            tabs.forEachIndexed { index, tab ->
                                val selected = selectedTab == index
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { selectedTab = index },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = BrandOrange,
                                        selectedTextColor = BrandNavy,
                                        indicatorColor = BrandOrangeContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
