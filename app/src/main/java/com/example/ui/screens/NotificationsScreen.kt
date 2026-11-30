package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.MoreTime
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AlertNotificationEntity
import com.example.ui.AlertFilter
import com.example.ui.GuardianUiState
import com.example.ui.Routes
import com.example.ui.components.AdaptiveTabScaffold
import com.example.ui.components.PulsingDot
import com.example.ui.theme.ErrorColor
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.SecondaryContainer
import com.example.ui.theme.SecondaryFixed
import com.example.ui.theme.Tertiary
import com.example.ui.theme.TertiaryContainer
import com.example.ui.theme.TertiaryFixed

@Composable
fun NotificationsScreen(
    uiState: GuardianUiState,
    onSelectChild: (Int) -> Unit,
    onSelectFilter: (AlertFilter) -> Unit,
    onMarkAllRead: () -> Unit,
    onGrantExtension: (AlertNotificationEntity) -> Unit,
    onDismissAlert: (Int) -> Unit,
    onUpdateStudyTarget: (Int) -> Unit,
    onNavigateTab: (String) -> Unit,
    onClearMessage: () -> Unit
) {
    val childName = uiState.activeChild?.nickname ?: "Leo"
    val filteredAlerts = remember(uiState.alerts, uiState.selectedAlertFilter) {
        if (uiState.selectedAlertFilter == AlertFilter.ALL) {
            uiState.alerts
        } else {
            uiState.alerts.filter { it.category == uiState.selectedAlertFilter.key }
        }
    }

    var showStudyTargetDialog by remember { mutableStateOf(false) }
    var showSafeSearchLogsDialog by remember { mutableStateOf(false) }

    AdaptiveTabScaffold(
        currentRoute = Routes.NOTIFICATIONS,
        children = uiState.childProfiles,
        activeChildIndex = uiState.activeChildIndex,
        unreadAlertsCount = uiState.unreadAlertCount,
        statusMessage = uiState.statusBannerMessage,
        onClearMessage = onClearMessage,
        onSelectChild = onSelectChild,
        onNavigateTab = onNavigateTab
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live Guard Pulse Banner
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        PulsingDot(color = TertiaryContainer, size = 9.dp)
                        Text(
                            text = "AI Sentinel active for $childName",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Surface(color = TertiaryFixed, shape = CircleShape) {
                        Text(
                            text = "All Systems Nominal",
                            style = MaterialTheme.typography.labelSmall,
                            color = Tertiary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Header + Mark All Read
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "REAL-TIME TELEMETRY",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Alerts & Intelligence",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                TextButton(
                    onClick = onMarkAllRead,
                    modifier = Modifier.testTag("mark_all_read_btn")
                ) {
                    Icon(Icons.Filled.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Mark all read",
                        style = MaterialTheme.typography.labelMedium.copy(textDecoration = TextDecoration.Underline)
                    )
                }
            }

            // Category Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AlertFilter.entries.forEach { filter ->
                    val selected = uiState.selectedAlertFilter == filter
                    val count = if (filter == AlertFilter.ALL) {
                        uiState.alerts.size
                    } else {
                        uiState.alerts.count { it.category == filter.key }
                    }
                    Surface(
                        onClick = { onSelectFilter(filter) },
                        shape = CircleShape,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                        shadowElevation = if (selected) 2.dp else 0.dp,
                        modifier = Modifier.testTag("alert_filter_${filter.key}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                color = if (selected) Color.White.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                                shape = CircleShape
                            ) {
                                Text(
                                    text = count.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Notification Feed
            if (filteredAlerts.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = TertiaryContainer, modifier = Modifier.size(28.dp))
                        Text("No active alerts in this category", style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = "Real-time alerts will appear here when $childName's session needs guardian review.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                filteredAlerts.forEach { alert ->
                    AlertCardItem(
                        alert = alert,
                        childName = childName,
                        studyTargetMinutes = uiState.studyFocusTargetMinutes,
                        onGrantExtension = { onGrantExtension(alert) },
                        onDismiss = { onDismissAlert(alert.id) },
                        onAdjustStudy = { showStudyTargetDialog = true },
                        onViewFullReport = { onNavigateTab(Routes.REPORTS) },
                        onInspectLogs = { showSafeSearchLogsDialog = true }
                    )
                }
            }

            // End of Stream Footer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("You are all caught up", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
                Text(
                    text = "Real-time alerts will chime when $childName's session requires guardian review.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    if (showStudyTargetDialog) {
        AlertDialog(
            onDismissRequest = { showStudyTargetDialog = false },
            title = { Text("Adjust Deep Focus Target") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Select the scheduled afternoon Study Sprint length for $childName:")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(30, 45, 60).forEach { mins ->
                            val active = uiState.studyFocusTargetMinutes == mins
                            Surface(
                                onClick = {
                                    onUpdateStudyTarget(mins)
                                    showStudyTargetDialog = false
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer
                            ) {
                                Text(
                                    text = "${mins}m",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showStudyTargetDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    if (showSafeSearchLogsDialog) {
        AlertDialog(
            onDismissRequest = { showSafeSearchLogsDialog = false },
            title = { Text("SafeSearch Filter Log") },
            text = {
                Text(
                    "Yesterday 4:18 PM • Chrome Kids\n" +
                        "Action: Query softly redirected to age-verified science encyclopedia.\n" +
                        "Shaming Prompt: None (zero-friction guardian mode).\n" +
                        "Privacy Status: Processed locally; raw text discarded."
                )
            },
            confirmButton = {
                TextButton(onClick = { showSafeSearchLogsDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
private fun AlertCardItem(
    alert: AlertNotificationEntity,
    childName: String,
    studyTargetMinutes: Int,
    onGrantExtension: () -> Unit,
    onDismiss: () -> Unit,
    onAdjustStudy: () -> Unit,
    onViewFullReport: () -> Unit,
    onInspectLogs: () -> Unit
) {
    val stripeColor = when (alert.actionType) {
        "extend" -> ErrorContainer
        "adjust_study" -> PrimaryContainer
        "view_report" -> TertiaryContainer
        "inspect_logs" -> MaterialTheme.colorScheme.outlineVariant
        else -> SecondaryContainer
    }

    val iconBg = when (alert.actionType) {
        "extend" -> ErrorContainer
        "adjust_study" -> MaterialTheme.colorScheme.surfaceContainer
        "view_report" -> TertiaryFixed
        "inspect_logs" -> MaterialTheme.colorScheme.surfaceContainer
        else -> SecondaryFixed
    }

    val iconTint = when (alert.actionType) {
        "extend" -> ErrorColor
        "adjust_study" -> MaterialTheme.colorScheme.primary
        "view_report" -> Tertiary
        "inspect_logs" -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.secondary
    }

    val iconVector = when (alert.actionType) {
        "extend" -> Icons.Filled.HourglassTop
        "adjust_study" -> Icons.Filled.School
        "view_report" -> Icons.Filled.EmojiEvents
        "inspect_logs" -> Icons.Filled.VerifiedUser
        else -> Icons.Filled.Bedtime
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = if (alert.isRead) 0.dp else 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (alert.isRead) 0.78f else 1f)
            .testTag("alert_card_${alert.id}")
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(stripeColor)
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(iconVector, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = iconBg,
                            shape = CircleShape
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (alert.actionType == "extend") {
                                    PulsingDot(color = ErrorColor, size = 6.dp)
                                } else if (alert.actionType == "adjust_study") {
                                    Icon(Icons.Filled.Timer, contentDescription = null, tint = iconTint, modifier = Modifier.size(12.dp))
                                } else if (alert.actionType == "view_report") {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = iconTint, modifier = Modifier.size(12.dp))
                                }
                                Text(
                                    text = alert.badgeText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (alert.actionType == "extend") MaterialTheme.colorScheme.onErrorContainer else iconTint
                                )
                            }
                        }
                        Text(
                            text = alert.timeAgo,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }

                    Text(
                        text = alert.title.replace("Leo", childName),
                        style = MaterialTheme.typography.headlineSmall.copy(fontSize = 17.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = alert.body.replace("Leo", childName),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (alert.hasRadialMeter) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(42.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val sweep = (alert.meterPercent / 100f).coerceIn(0f, 1f) * 360f
                                    val trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        drawArc(
                                            color = trackColor,
                                            startAngle = -90f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            style = Stroke(width = 8f, cap = StrokeCap.Round)
                                        )
                                        drawArc(
                                            color = ErrorColor,
                                            startAngle = -90f,
                                            sweepAngle = sweep,
                                            useCenter = false,
                                            style = Stroke(width = 8f, cap = StrokeCap.Round)
                                        )
                                    }
                                    Text(
                                        text = "${alert.meterPercent}%",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Column {
                                    Text(alert.meterTitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(alert.meterSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onGrantExtension,
                                enabled = !alert.isExtended,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (alert.isExtended) Tertiary else MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick_extend_btn")
                            ) {
                                Icon(
                                    imageVector = if (alert.isExtended) Icons.Filled.Check else Icons.Filled.MoreTime,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (alert.isExtended) "$childName +15m Granted" else "+15m Quick Extension",
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            }
                            Surface(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.testTag("dismiss_alert_btn_${alert.id}")
                            ) {
                                Text(
                                    text = "Dismiss",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                )
                            }
                        }
                    } else if (alert.actionType == "adjust_study") {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Filled.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "Target: $studyTargetMinutes min deep focus",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                TextButton(
                                    onClick = onAdjustStudy,
                                    modifier = Modifier.testTag("adjust_study_btn")
                                ) {
                                    Text("Adjust Time", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    } else if (alert.actionType == "view_report") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Entertainment", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.AutoMirrored.Filled.TrendingDown, contentDescription = null, tint = Tertiary, modifier = Modifier.size(16.dp))
                                        Text(alert.meterTitle, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Study Sprints", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Tertiary, modifier = Modifier.size(16.dp))
                                        Text(alert.meterSubtitle, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                        }
                        Button(
                            onClick = onViewFullReport,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Tertiary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("view_full_report_btn")
                        ) {
                            Text("View Full Report", style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    } else if (alert.actionType == "inspect_logs") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Filled.LockReset, contentDescription = null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(15.dp))
                                Text(alert.meterTitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                            }
                            TextButton(
                                onClick = onInspectLogs,
                                modifier = Modifier.testTag("inspect_logs_btn")
                            ) {
                                Text("Inspect logs", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Filled.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(15.dp))
                            Text(alert.meterTitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
