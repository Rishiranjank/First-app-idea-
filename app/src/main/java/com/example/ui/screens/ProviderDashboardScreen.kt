package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BookingEntity
import com.example.data.BookingStatus
import com.example.data.UserEntity
import com.example.data.formatInr
import com.example.ui.components.BookingStatusBadge
import com.example.ui.components.BrandHeaderGradient
import com.example.ui.components.SectionHeader
import com.example.ui.components.VerifiedProPill
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeContainer
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.RatingGold
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer

@Composable
fun ProviderDashboardScreen(
    provider: UserEntity,
    allJobs: List<BookingEntity>,
    onToggleOnline: (Boolean) -> Unit,
    onAcceptJob: (String) -> Unit,
    onCompleteJob: (String) -> Unit,
    onVerifyPayment: (String) -> Unit,
    onOpenAdminPanel: () -> Unit,
    onOpenChat: (BookingEntity) -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val professions = remember(provider.professionsCsv) { provider.getProfessionsList() }
    var showOnlyMySkills by remember { mutableStateOf(false) }
    var proofPreviewBooking by remember { mutableStateOf<BookingEntity?>(null) }

    val relevantJobs = remember(allJobs, professions, showOnlyMySkills) {
        if (!showOnlyMySkills || professions.isEmpty()) allJobs
        else allJobs.filter { professions.contains(it.getProfessionEnum()) }
    }

    val pendingCount = allJobs.count { it.getStatusEnum() == BookingStatus.PENDING }
    val activeCount = allJobs.count { it.getStatusEnum() == BookingStatus.CONFIRMED }
    val earnings = allJobs
        .filter { it.getStatusEnum() == BookingStatus.COMPLETED }
        .sumOf { it.totalAmount }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 104.dp)
    ) {
        item {
            BrandHeaderGradient(
                modifier = Modifier.clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = statusBarTop + 16.dp, bottom = 22.dp, start = 16.dp, end = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                            VerifiedProPill()
                            Text(
                                text = provider.fullName,
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${provider.city} • ${provider.experienceYears} yrs exp",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.14f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (provider.isAvailableOnline) "Online" else "Paused",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (provider.isAvailableOnline) Color(0xFF7BFF7B) else Color.White.copy(alpha = 0.8f),
                                    fontWeight = FontWeight.Bold
                                )
                                Switch(
                                    checked = provider.isAvailableOnline,
                                    onCheckedChange = onToggleOnline,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = SuccessGreen,
                                        uncheckedThumbColor = Color.White,
                                        uncheckedTrackColor = Color.White.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier.testTag("provider_online_switch")
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val verifyCount = allJobs.count { it.getStatusEnum() == BookingStatus.PAYMENT_VERIFICATION_PENDING }
                        Surface(
                            onClick = onOpenAdminPanel,
                            shape = RoundedCornerShape(12.dp),
                            color = if (verifyCount > 0) Color(0xFFFFF3CD) else Color.White.copy(alpha = 0.16f),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("open_admin_panel_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (verifyCount > 0) "Verify Payments ($verifyCount)" else "Admin Panel",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (verifyCount > 0) Color(0xFFB45309) else Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (professions.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(professions) { prof ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = BrandOrange
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = prof.icon,
                                            contentDescription = prof.title,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = prof.title,
                                            style = MaterialTheme.typography.labelSmall,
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
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProviderStatCard(
                    title = "Earnings",
                    value = formatInr(earnings),
                    icon = Icons.Rounded.CurrencyRupee,
                    accent = SuccessGreen,
                    bg = SuccessGreenContainer,
                    modifier = Modifier.weight(1f)
                )
                ProviderStatCard(
                    title = "New Leads",
                    value = pendingCount.toString(),
                    icon = Icons.Rounded.WorkOutline,
                    accent = BrandOrange,
                    bg = BrandOrangeContainer,
                    modifier = Modifier.weight(1f)
                )
                ProviderStatCard(
                    title = "Rating",
                    value = String.format("%.1f", provider.rating),
                    icon = Icons.Rounded.Star,
                    accent = RatingGold,
                    bg = Color(0xFFFFF8E8),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            SectionHeader(
                title = "Service Requests",
                subtitle = "$activeCount active • $pendingCount waiting acceptance",
                actionLabel = if (showOnlyMySkills) "Show All" else "My Skills",
                onActionClick = { showOnlyMySkills = !showOnlyMySkills },
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
            )
        }

        if (relevantJobs.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TaskAlt,
                            contentDescription = null,
                            tint = BrandOrange,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "No matching jobs right now",
                            style = MaterialTheme.typography.titleSmall,
                            color = BrandNavy,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Tap 'Show All' to inspect leads across all categories.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(relevantJobs, key = { it.id }) { job ->
                ProviderJobCard(
                    job = job,
                    onAccept = { onAcceptJob(job.id) },
                    onComplete = { onCompleteJob(job.id) },
                    onVerifyPayment = { onVerifyPayment(job.id) },
                    onPreviewScreenshot = { proofPreviewBooking = job },
                    onCallCustomer = { openPhoneDialer(context, job.customerPhone, onNotify) },
                    onChatCustomer = { onOpenChat(job) },
                    onWhatsAppCustomer = {
                        openWhatsAppChat(
                            context = context,
                            phone = job.customerPhone,
                            message = "Namaste ${job.customerName}, I am your ${job.getProfessionEnum().title} from Book Your Home Service for booking ${job.id}.",
                            onError = onNotify
                        )
                    },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }
    }

    proofPreviewBooking?.let { booking ->
        PaymentScreenshotPreviewDialog(
            uriString = booking.paymentScreenshotUri,
            utrNumber = booking.utrNumber,
            onDismiss = { proofPreviewBooking = null }
        )
    }
}

@Composable
private fun ProviderStatCard(
    title: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = BrandNavy,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ProviderJobCard(
    job: BookingEntity,
    onAccept: () -> Unit,
    onComplete: () -> Unit,
    onVerifyPayment: () -> Unit,
    onPreviewScreenshot: () -> Unit,
    onCallCustomer: () -> Unit,
    onChatCustomer: () -> Unit,
    onWhatsAppCustomer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val status = job.getStatusEnum()
    val profession = job.getProfessionEnum()
    val paymentMethod = job.getPaymentMethodEnum()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("provider_job_${job.id}"),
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(profession.accentColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = profession.icon,
                            contentDescription = profession.title,
                            tint = profession.accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = job.serviceName,
                            style = MaterialTheme.typography.titleSmall,
                            color = BrandNavy,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${job.customerName} • ${profession.title}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                BookingStatusBadge(status = status)
            }

            // Payment Status Pill ("Collect Cash" or "Paid via UPI")
            PaymentMethodBadge(paymentMethod = paymentMethod, isProviderView = true)

            if (job.utrNumber.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (status == BookingStatus.PAYMENT_VERIFICATION_PENDING) Color(0xFFFFF3CD) else SuccessGreenContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "UTR: ${job.utrNumber}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (status == BookingStatus.PAYMENT_VERIFICATION_PENDING) Color(0xFFB45309) else SuccessGreen,
                            fontWeight = FontWeight.Bold
                        )
                        if (job.paymentScreenshotUri.isNotBlank()) {
                            Surface(
                                onClick = onPreviewScreenshot,
                                shape = RoundedCornerShape(6.dp),
                                color = Color.White,
                                modifier = Modifier.height(32.dp)
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "View Proof",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrandNavy,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        tint = BrandOrange,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${job.scheduledDate}, ${job.scheduledSlot}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = BrandOrange,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${job.address}, ${job.city}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Customer Phone Privacy: hidden until Accept Job!
                if (status == BookingStatus.PENDING) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Phone hidden",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Phone hidden until job is accepted",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else if (status == BookingStatus.CONFIRMED || status == BookingStatus.COMPLETED) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhoneAndroid,
                            contentDescription = "Customer phone",
                            tint = SuccessGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Customer: +91 ${job.customerPhone}",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandNavy,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (job.notes.isNotBlank()) {
                    Text(
                        text = "Note: ${job.notes}",
                        style = MaterialTheme.typography.bodySmall,
                        color = BrandNavy,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // 3 Contact Buttons revealed ONLY after provider accepts the job (CONFIRMED)
            if (status == BookingStatus.CONFIRMED) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onCallCustomer,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandNavy,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1.25f)
                            .height(48.dp)
                            .testTag("call_customer_${job.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = "Call Customer",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Call Customer",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = onChatCustomer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, InfoBlue.copy(alpha = 0.5f)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(0.85f)
                            .height(48.dp)
                            .testTag("chat_customer_${job.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Chat,
                            contentDescription = "Chat",
                            tint = InfoBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Chat",
                            style = MaterialTheme.typography.labelSmall,
                            color = InfoBlue,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }

                    Button(
                        onClick = onWhatsAppCustomer,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF25D366),
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("whatsapp_customer_${job.id}")
                    ) {
                        Text(
                            text = "WhatsApp",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (paymentMethod == com.example.data.PaymentMethod.CASH) "Collect Amount" else "Job Payout",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatInr(job.totalAmount),
                        style = MaterialTheme.typography.titleMedium,
                        color = BrandNavy,
                        fontWeight = FontWeight.Bold
                    )
                }

                when (status) {
                    BookingStatus.PAYMENT_VERIFICATION_PENDING -> {
                        Button(
                            onClick = onVerifyPayment,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("verify_payment_${job.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Verify Payment",
                                modifier = Modifier.size(16.dp)
                            )
                            Text(" Verify Payment", fontWeight = FontWeight.Bold)
                        }
                    }

                    BookingStatus.PENDING -> {
                        Button(
                            onClick = onAccept,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("accept_job_${job.id}")
                        ) {
                            Text("Accept Job", fontWeight = FontWeight.Bold)
                        }
                    }

                    BookingStatus.CONFIRMED -> {
                        Button(
                            onClick = onComplete,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("complete_job_${job.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(" Mark Done", fontWeight = FontWeight.Bold)
                        }
                    }

                    BookingStatus.COMPLETED -> {
                        Surface(
                            shape = CircleShape,
                            color = SuccessGreenContainer
                        ) {
                            Text(
                                text = "Paid",
                                style = MaterialTheme.typography.labelMedium,
                                color = SuccessGreen,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }

                    BookingStatus.CANCELLED -> Unit
                }
            }
        }
    }
}
