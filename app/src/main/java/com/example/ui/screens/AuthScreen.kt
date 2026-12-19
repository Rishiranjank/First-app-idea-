package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.INDIAN_CITIES
import com.example.data.IndianCity
import com.example.data.ServiceProfession
import com.example.data.UserRole
import com.example.ui.AuthFormState
import com.example.ui.AuthMode
import com.example.ui.components.BrandHeaderGradient
import com.example.ui.components.BrandLogoBadge
import com.example.ui.components.PrimaryOrangeButton
import com.example.ui.components.RoleToggleCard
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeContainer
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedContainer
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoBlueContainer
import com.example.ui.theme.SuccessGreen

@Composable
fun AuthScreen(
    state: AuthFormState,
    onSwitchMode: (AuthMode) -> Unit,
    onPhoneChange: (String) -> Unit,
    onOtpChange: (String) -> Unit,
    onFullNameChange: (String) -> Unit,
    onRoleSelect: (UserRole) -> Unit,
    onToggleProfession: (ServiceProfession) -> Unit,
    onLocationTextChange: (String) -> Unit,
    onCityPresetSelect: (IndianCity) -> Unit,
    onSuggestionsVisibilityChange: (Boolean) -> Unit,
    onExperienceChange: (Int) -> Unit,
    onSendOtp: () -> Unit,
    onResendOtp: () -> Unit,
    onAutoFillDemoOtp: () -> Unit,
    onVerifyOtp: () -> Unit,
    onBackFromOtp: () -> Unit,
    onQuickDemoLogin: (UserRole) -> Unit,
    modifier: Modifier = Modifier
) {
    if (state.otpSent) {
        BackHandler { onBackFromOtp() }
    }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Deep Navy Brand Hero Banner
            BrandHeaderGradient(
                modifier = Modifier.clip(
                    RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            top = statusBarTop + 20.dp,
                            bottom = 36.dp,
                            start = 20.dp,
                            end = 20.dp
                        )
                        .widthIn(max = 560.dp)
                        .align(Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    BrandLogoBadge()

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TrustStatPill(label = "4.8★ Rated", modifier = Modifier.weight(1f))
                        TrustStatPill(label = "Verified Pros", modifier = Modifier.weight(1f))
                        TrustStatPill(label = "30-Day Warranty", modifier = Modifier.weight(1f))
                    }

                    // Mode Switcher Tabs (Login / Register)
                    if (!state.otpSent) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.12f)
                        ) {
                            Row(modifier = Modifier.padding(4.dp)) {
                                AuthTabButton(
                                    label = "Mobile OTP Login",
                                    selected = state.mode == AuthMode.LOGIN,
                                    onClick = { onSwitchMode(AuthMode.LOGIN) },
                                    testTag = "tab_login",
                                    modifier = Modifier.weight(1f)
                                )
                                AuthTabButton(
                                    label = "Register",
                                    selected = state.mode == AuthMode.REGISTER,
                                    onClick = { onSwitchMode(AuthMode.REGISTER) },
                                    testTag = "tab_register",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Elevated Form Card Overlapping slightly
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 16.dp)
                    .padding(top = 16.dp, bottom = 16.dp),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                AnimatedContent(
                    targetState = state.otpSent,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "otp_step"
                ) { isOtpStep ->
                    if (isOtpStep) {
                        OtpVerificationStep(
                            state = state,
                            onOtpChange = onOtpChange,
                            onVerify = onVerifyOtp,
                            onResend = onResendOtp,
                            onAutoFill = onAutoFillDemoOtp,
                            onBack = onBackFromOtp
                        )
                    } else if (state.mode == AuthMode.LOGIN) {
                        LoginFormStep(
                            state = state,
                            onPhoneChange = onPhoneChange,
                            onSendOtp = onSendOtp,
                            onSwitchToRegister = { onSwitchMode(AuthMode.REGISTER) }
                        )
                    } else {
                        RegisterFormStep(
                            state = state,
                            onFullNameChange = onFullNameChange,
                            onPhoneChange = onPhoneChange,
                            onRoleSelect = onRoleSelect,
                            onToggleProfession = onToggleProfession,
                            onLocationTextChange = onLocationTextChange,
                            onCityPresetSelect = onCityPresetSelect,
                            onSuggestionsVisibilityChange = onSuggestionsVisibilityChange,
                            onExperienceChange = onExperienceChange,
                            onSendOtp = onSendOtp,
                            onSwitchToLogin = { onSwitchMode(AuthMode.LOGIN) }
                        )
                    }
                }
            }

            // Instant Demo Explore Card
            if (!state.otpSent) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 24.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = null,
                                tint = BrandNavy,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Quick Preview (Instant Demo Sign-In)",
                                style = MaterialTheme.typography.labelMedium,
                                color = BrandNavy,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onQuickDemoLogin(UserRole.CUSTOMER) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("demo_customer_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, BrandNavy.copy(alpha = 0.35f)),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Text(
                                    text = "As Customer",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrandNavy,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                            OutlinedButton(
                                onClick = { onQuickDemoLogin(UserRole.PROVIDER) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("demo_provider_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.55f)),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Text(
                                    text = "As Provider",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrandOrange,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrustStatPill(label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.14f)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun AuthTabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(48.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) BrandOrange else Color.Transparent
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else Color.White.copy(alpha = 0.8f),
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LoginFormStep(
    state: AuthFormState,
    onPhoneChange: (String) -> Unit,
    onSendOtp: () -> Unit,
    onSwitchToRegister: () -> Unit
) {
    Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Login with Mobile OTP",
                style = MaterialTheme.typography.headlineSmall,
                color = BrandNavy,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "We'll send a 4-digit verification code to your Indian mobile number.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        IndianPhoneTextField(
            phone = state.phone,
            onPhoneChange = onPhoneChange
        )

        ErrorBanner(message = state.errorMessage)

        PrimaryOrangeButton(
            text = "Send OTP",
            onClick = onSendOtp,
            icon = Icons.AutoMirrored.Rounded.ArrowForward,
            testTag = "send_otp_button",
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "New to Book Your Home Service?",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(
                onClick = onSwitchToRegister,
                modifier = Modifier.testTag("go_to_register_button")
            ) {
                Text(
                    text = "Register",
                    style = MaterialTheme.typography.labelLarge,
                    color = BrandOrange,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun RegisterFormStep(
    state: AuthFormState,
    onFullNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onRoleSelect: (UserRole) -> Unit,
    onToggleProfession: (ServiceProfession) -> Unit,
    onLocationTextChange: (String) -> Unit,
    onCityPresetSelect: (IndianCity) -> Unit,
    onSuggestionsVisibilityChange: (Boolean) -> Unit,
    onExperienceChange: (Int) -> Unit,
    onSendOtp: () -> Unit,
    onSwitchToLogin: () -> Unit
) {
    val filteredSuggestions = remember(state.selectedCity) {
        val q = state.selectedCity.trim().lowercase()
        if (q.isEmpty()) {
            INDIAN_CITIES.take(6)
        } else {
            INDIAN_CITIES.filter {
                it.locality.lowercase().contains(q) ||
                    it.city.lowercase().contains(q) ||
                    it.pinCode.contains(q) ||
                    it.displayShort.lowercase().contains(q)
            }.take(6)
        }
    }

    Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Create Your Account",
                style = MaterialTheme.typography.headlineSmall,
                color = BrandNavy,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Choose how you'd like to use Book Your Home Service.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Two-role selector: Customer & Service Provider
        Text(
            text = "Select Role",
            style = MaterialTheme.typography.titleSmall,
            color = BrandNavy,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RoleToggleCard(
                title = UserRole.CUSTOMER.label,
                subtitle = UserRole.CUSTOMER.subtitle,
                icon = Icons.Rounded.Person,
                selected = state.selectedRole == UserRole.CUSTOMER,
                onClick = { onRoleSelect(UserRole.CUSTOMER) },
                testTag = "role_customer_card",
                modifier = Modifier.weight(1f)
            )
            RoleToggleCard(
                title = UserRole.PROVIDER.label,
                subtitle = UserRole.PROVIDER.subtitle,
                icon = Icons.Rounded.Engineering,
                selected = state.selectedRole == UserRole.PROVIDER,
                onClick = { onRoleSelect(UserRole.PROVIDER) },
                testTag = "role_provider_card",
                modifier = Modifier.weight(1f)
            )
        }

        // Conditional Service Provider Profession Options
        AnimatedVisibility(
            visible = state.selectedRole == UserRole.PROVIDER,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(BrandOrangeContainer.copy(alpha = 0.35f))
                    .border(1.dp, BrandOrange.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Badge,
                        contentDescription = null,
                        tint = BrandOrange,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Select Your Profession(s)",
                        style = MaterialTheme.typography.titleSmall,
                        color = BrandNavy,
                        fontWeight = FontWeight.Bold
                    )
                }

                // 2-column grid of all 6 professions
                val rows = ServiceProfession.entries.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { profession ->
                                ProfessionSelectTile(
                                    profession = profession,
                                    selected = state.selectedProfessions.contains(profession),
                                    onClick = { onToggleProfession(profession) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Experience Stepper
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Work Experience",
                            style = MaterialTheme.typography.labelLarge,
                            color = BrandNavy
                        )
                        Text(
                            text = "${state.experienceYears} years in field",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = { onExperienceChange(state.experienceYears - 1) },
                            modifier = Modifier.testTag("exp_minus_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = "Decrease experience",
                                    tint = BrandNavy,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = "${state.experienceYears}y",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrandNavy,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = { onExperienceChange(state.experienceYears + 1) },
                            modifier = Modifier.testTag("exp_plus_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(BrandOrange),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Increase experience",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Full Name Field
        OutlinedTextField(
            value = state.fullName,
            onValueChange = onFullNameChange,
            label = { Text("Full Name") },
            placeholder = { Text("e.g., Aarav Patel") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = BrandNavy
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BrandOrange,
                focusedLabelColor = BrandOrange,
                cursorColor = BrandOrange
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("register_name_input")
        )

        // Mobile Number
        IndianPhoneTextField(
            phone = state.phone,
            onPhoneChange = onPhoneChange
        )

        // Editable Location Field with Live Suggestions + Custom Text Support
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = state.selectedCity,
                onValueChange = onLocationTextChange,
                label = { Text("City / Locality / Pincode") },
                placeholder = { Text("e.g., Doraha, Ludhiana (141421)") },
                supportingText = {
                    Text(
                        text = "Type your own locality/pincode or pick a suggestion below",
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = BrandOrange
                    )
                },
                trailingIcon = {
                    TextButton(
                        onClick = { onSuggestionsVisibilityChange(!state.showCitySuggestions) },
                        modifier = Modifier.testTag("toggle_city_suggestions")
                    ) {
                        Text(
                            text = if (state.showCitySuggestions) "Hide" else "List",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandOrange,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandOrange,
                    focusedLabelColor = BrandOrange,
                    cursorColor = BrandOrange
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("register_city_field")
            )

            AnimatedVisibility(visible = state.showCitySuggestions && filteredSuggestions.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(6.dp)) {
                        filteredSuggestions.forEach { city ->
                            Surface(
                                onClick = { onCityPresetSelect(city) },
                                shape = RoundedCornerShape(10.dp),
                                color = Color.Transparent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("suggestion_${city.pinCode}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = BrandOrange,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${city.locality}, ${city.city} (${city.pinCode})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BrandNavy,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        ErrorBanner(message = state.errorMessage)

        PrimaryOrangeButton(
            text = "Get OTP & Register",
            onClick = onSendOtp,
            icon = Icons.AutoMirrored.Rounded.ArrowForward,
            testTag = "register_send_otp_button",
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Already registered?",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = onSwitchToLogin) {
                Text(
                    text = "Login with OTP",
                    style = MaterialTheme.typography.labelLarge,
                    color = BrandOrange,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ProfessionSelectTile(
    profession: ServiceProfession,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(52.dp)
            .testTag("profession_${profession.name.lowercase()}"),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) BrandNavy else Color.White,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) BrandNavy else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = profession.icon,
                contentDescription = profession.title,
                tint = if (selected) BrandOrange else profession.accentColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = profession.title,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else BrandNavy,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
                maxLines = 1
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Selected",
                    tint = BrandOrange,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun OtpVerificationStep(
    state: AuthFormState,
    onOtpChange: (String) -> Unit,
    onVerify: () -> Unit,
    onResend: () -> Unit,
    onAutoFill: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("otp_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = BrandNavy
                )
            }
            Column {
                Text(
                    text = "Verify Mobile OTP",
                    style = MaterialTheme.typography.headlineSmall,
                    color = BrandNavy,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Sent to +91 ${state.phone}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Demo OTP Info Helper Card (clearly labeled on-device demo)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = InfoBlueContainer,
            border = BorderStroke(1.dp, InfoBlue.copy(alpha = 0.25f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Sms,
                        contentDescription = null,
                        tint = InfoBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "Demo OTP: ${state.generatedOtp}",
                            style = MaterialTheme.typography.labelLarge,
                            color = BrandNavy,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Simulated local SMS for testing",
                            style = MaterialTheme.typography.labelSmall,
                            color = InfoBlue
                        )
                    }
                }
                TextButton(
                    onClick = onAutoFill,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("autofill_otp_button")
                ) {
                    Text(
                        text = "Auto-fill",
                        style = MaterialTheme.typography.labelMedium,
                        color = BrandOrange,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 4-Digit OTP Box Row
        OtpInputBoxes(
            otp = state.otpInput,
            onOtpChange = onOtpChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("otp_input_field")
        )

        ErrorBanner(message = state.errorMessage)

        PrimaryOrangeButton(
            text = if (state.mode == AuthMode.REGISTER) "Verify & Create Account" else "Verify & Login",
            onClick = onVerify,
            enabled = state.otpInput.length == 4 && !state.isLoading,
            icon = Icons.Rounded.Shield,
            testTag = "verify_otp_button",
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Didn't receive the code?",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(
                onClick = onResend,
                modifier = Modifier.testTag("resend_otp_button")
            ) {
                Text(
                    text = "Resend OTP",
                    style = MaterialTheme.typography.labelLarge,
                    color = BrandOrange,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun OtpInputBoxes(
    otp: String,
    onOtpChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BasicTextField(
        value = otp,
        onValueChange = { raw -> onOtpChange(raw.filter { it.isDigit() }.take(4)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        singleLine = true,
        modifier = modifier,
        decorationBox = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                repeat(4) { index ->
                    val char = otp.getOrNull(index)?.toString() ?: ""
                    val isFocused = otp.length == index
                    Box(
                        modifier = Modifier
                            .size(width = 62.dp, height = 62.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (char.isNotEmpty()) BrandOrangeContainer.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            )
                            .border(
                                width = if (isFocused || char.isNotEmpty()) 2.dp else 1.dp,
                                color = when {
                                    isFocused -> BrandOrange
                                    char.isNotEmpty() -> BrandNavy
                                    else -> MaterialTheme.colorScheme.outline
                                },
                                shape = RoundedCornerShape(16.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = char,
                            style = MaterialTheme.typography.headlineMedium,
                            color = BrandNavy,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun IndianPhoneTextField(
    phone: String,
    onPhoneChange: (String) -> Unit
) {
    OutlinedTextField(
        value = phone,
        onValueChange = onPhoneChange,
        label = { Text("Mobile Number") },
        placeholder = { Text("98765 43210") },
        prefix = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Text(
                    text = "IN +91",
                    style = MaterialTheme.typography.labelLarge,
                    color = BrandNavy,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(18.dp)
                        .background(MaterialTheme.colorScheme.outline)
                )
            }
        },
        trailingIcon = {
            if (phone.length == 10) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Valid number",
                    tint = SuccessGreen
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.PhoneAndroid,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = BrandOrange,
            focusedLabelColor = BrandOrange,
            cursorColor = BrandOrange
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("phone_input_field")
    )
}

@Composable
private fun ErrorBanner(message: String?) {
    AnimatedVisibility(visible = message != null) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = ErrorRedContainer
        ) {
            Text(
                text = message.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = ErrorRed,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
            )
        }
    }
}
