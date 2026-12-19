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
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.BookingEntity
import com.example.data.BookingStatus
import com.example.data.formatInr
import com.example.ui.components.BookingStatusBadge
import com.example.ui.components.BrandHeaderGradient
import com.example.ui.components.PrimaryOrangeButton
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeContainer
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.RatingGold

@Composable
fun CustomerBookingsScreen(
    bookings: List<BookingEntity>,
    activeFilter: BookingStatus?,
    ratingTarget: BookingEntity?,
    onFilterSelect: (BookingStatus?) -> Unit,
    onCancelBooking: (String) -> Unit,
    onOpenChat: (BookingEntity) -> Unit,
    onNotify: (String) -> Unit,
    onOpenRating: (BookingEntity) -> Unit,
    onDismissRating: () -> Unit,
    onSubmitRating: (String, Int) -> Unit,
    onExploreServices: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val filtered = if (activeFilter == null) bookings
    else bookings.filter { it.getStatusEnum() == activeFilter }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        BrandHeaderGradient(
            modifier = Modifier.clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = statusBarTop + 18.dp, bottom = 20.dp, start = 16.dp, end = 16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "My Bookings",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${bookings.size} total booking${if (bookings.size == 1) "" else "s"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }
        }

        LazyRow(
            modifier = Modifier.padding(top = 14.dp, bottom = 6.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChipPill(
                    label = "All",
                    selected = activeFilter == null,
                    onClick = { onFilterSelect(null) }
                )
            }
            items(BookingStatus.entries) { status ->
                FilterChipPill(
                    label = status.label,
                    selected = activeFilter == status,
                    onClick = { onFilterSelect(status) }
                )
            }
        }

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(BrandOrangeContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EventNote,
                            contentDescription = null,
                            tint = BrandOrange,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Text(
                        text = if (bookings.isEmpty()) "No bookings yet" else "No ${activeFilter?.label?.lowercase()} bookings",
                        style = MaterialTheme.typography.titleMedium,
                        color = BrandNavy,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Book a verified plumber, electrician, AC pro, or cleaner in under 60 seconds.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    PrimaryOrangeButton(
                        text = "Explore Services",
                        onClick = onExploreServices,
                        testTag = "explore_services_empty_button"
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { booking ->
                    CustomerBookingCard(
                        booking = booking,
                        onCallProvider = { openPhoneDialer(context, booking.providerPhone, onNotify) },
                        onChatProvider = { onOpenChat(booking) },
                        onCancel = { onCancelBooking(booking.id) },
                        onRate = { onOpenRating(booking) }
                    )
                }
            }
        }
    }

    if (ratingTarget != null) {
        RateServiceDialog(
            serviceName = ratingTarget.serviceName,
            onDismiss = onDismissRating,
            onSubmit = { stars -> onSubmitRating(ratingTarget.id, stars) }
        )
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) BrandNavy else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (selected) BrandNavy else MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.height(48.dp)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else BrandNavy,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun CustomerBookingCard(
    booking: BookingEntity,
    onCallProvider: () -> Unit,
    onChatProvider: () -> Unit,
    onCancel: () -> Unit,
    onRate: () -> Unit
) {
    val status = booking.getStatusEnum()
    val profession = booking.getProfessionEnum()
    val paymentMethod = booking.getPaymentMethodEnum()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("booking_card_${booking.id}"),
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
                            text = booking.serviceName,
                            style = MaterialTheme.typography.titleSmall,
                            color = BrandNavy,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "ID: ${booking.id} • ${profession.title}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                BookingStatusBadge(status = status)
            }

            // Payment Method Pill ("Pay Cash After Service" or "Paid via UPI")
            PaymentMethodBadge(paymentMethod = paymentMethod, isProviderView = false)

            if (booking.utrNumber.isNotBlank()) {
                Text(
                    text = if (status == BookingStatus.PAYMENT_VERIFICATION_PENDING) {
                        "UTR: ${booking.utrNumber} • Verifying payment in Paytm…"
                    } else {
                        "UTR: ${booking.utrNumber} • Payment Verified ✓"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (status == BookingStatus.PAYMENT_VERIFICATION_PENDING) Color(0xFFB45309) else BrandNavy,
                    fontWeight = FontWeight.Medium
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                InfoIconRow(Icons.Rounded.CalendarToday, "${booking.scheduledDate} at ${booking.scheduledSlot}")
                InfoIconRow(Icons.Rounded.LocationOn, "${booking.address}, ${booking.city}")
                InfoIconRow(Icons.Rounded.Person, "Assigned Pro: ${booking.providerName}")
            }

            // Call & Chat buttons for Provider when booking is CONFIRMED
            if (status == BookingStatus.CONFIRMED) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onCallProvider,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandNavy,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("customer_call_provider_${booking.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = "Call Provider",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Call", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onChatProvider,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, InfoBlue.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("customer_chat_provider_${booking.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Chat,
                            contentDescription = "Chat with Provider",
                            tint = InfoBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Chat", color = InfoBlue, fontWeight = FontWeight.Bold)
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
                        text = "Total Amount",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatInr(booking.totalAmount),
                        style = MaterialTheme.typography.titleMedium,
                        color = BrandNavy,
                        fontWeight = FontWeight.Bold
                    )
                }

                when (status) {
                    BookingStatus.PAYMENT_VERIFICATION_PENDING,
                    BookingStatus.PENDING,
                    BookingStatus.CONFIRMED -> {
                        OutlinedButton(
                            onClick = onCancel,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("cancel_booking_${booking.id}")
                        ) {
                            Text(
                                text = "Cancel",
                                style = MaterialTheme.typography.labelMedium,
                                color = ErrorRed,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    BookingStatus.COMPLETED -> {
                        if (booking.userRating > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = "Rated",
                                    tint = RatingGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = " ${booking.userRating}/5 Rated",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrandNavy,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Button(
                                onClick = onRate,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Rate Service")
                            }
                        }
                    }

                    BookingStatus.CANCELLED -> Unit
                }
            }
        }
    }
}

@Composable
private fun InfoIconRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = BrandOrange,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RateServiceDialog(
    serviceName: String,
    onDismiss: () -> Unit,
    onSubmit: (Int) -> Unit
) {
    var selectedStars by remember { mutableIntStateOf(5) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Rate $serviceName",
                style = MaterialTheme.typography.titleLarge,
                color = BrandNavy,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "How was your experience with our service professional?",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Row(horizontalArrangement = Arrangement.Center) {
                    (1..5).forEach { star ->
                        IconButton(onClick = { selectedStars = star }) {
                            Icon(
                                imageVector = if (star <= selectedStars) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = "$star stars",
                                tint = RatingGold,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(selectedStars) },
                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange)
            ) {
                Text("Submit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Later", color = BrandNavy)
            }
        }
    )
}
