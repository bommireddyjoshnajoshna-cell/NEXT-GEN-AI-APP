package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.filled.AlarmOn
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.NaturePeople
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.GuardianUiState
import com.example.ui.ReportPeriod
import com.example.ui.Routes
import com.example.ui.components.AdaptiveTabScaffold
import com.example.ui.components.PulsingDot
import com.example.ui.components.SampleAiNoticeSurfaceBanner
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.SecondaryContainer
import com.example.ui.theme.SecondaryFixed
import com.example.ui.theme.Tertiary
import com.example.ui.theme.TertiaryContainer
import com.example.ui.theme.TertiaryFixed
import com.example.ui.theme.TertiaryFixedDim
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class DailyBarStat(
    val shortLabel: String,
    val fullDay: String,
    val totalHeightFraction: Float,
    val eduRatio: Float,
    val gameRatio: Float,
    val socialRatio: Float,
    val summary: String,
    val highlightColor: Boolean = false
)

private data class PeriodReportMetrics(
    val totalHours: String,
    val totalMinutes: String,
    val deltaLabel: String,
    val avgDaily: String,
    val eduTime: String,
    val eduPercent: Int,
    val gameTime: String,
    val gamePercent: Int,
    val socialTime: String,
    val socialPercent: Int,
    val bars: List<DailyBarStat>
)

private fun metricsForPeriod(period: ReportPeriod): PeriodReportMetrics = when (period) {
    ReportPeriod.THIS_WEEK -> PeriodReportMetrics(
        totalHours = "18",
        totalMinutes = "45",
        deltaLabel = "-14% vs lw",
        avgDaily = "Avg 2h 41m / day",
        eduTime = "9h 15m",
        eduPercent = 49,
        gameTime = "6h 30m",
        gamePercent = 35,
        socialTime = "3h 00m",
        socialPercent = 16,
        bars = listOf(
            DailyBarStat("M", "Monday (2h 40m)", 0.68f, 0.52f, 0.30f, 0.18f, "Edu 1h 25m • Games 50m • Social 25m"),
            DailyBarStat("T", "Tuesday (3h 10m)", 0.80f, 0.48f, 0.36f, 0.16f, "Edu 1h 30m • Games 1h 05m • Social 35m"),
            DailyBarStat("W", "Wednesday (2h 15m)", 0.55f, 0.58f, 0.25f, 0.17f, "Edu 1h 20m • Games 35m • Social 20m"),
            DailyBarStat("T", "Thursday (2h 50m)", 0.72f, 0.45f, 0.40f, 0.15f, "Edu 1h 15m • Games 1h 05m • Social 30m"),
            DailyBarStat("F", "Friday (3h 25m)", 0.88f, 0.40f, 0.42f, 0.18f, "Edu 1h 20m • Games 1h 25m • Social 40m"),
            DailyBarStat("S", "Saturday (2h 35m)", 0.64f, 0.52f, 0.33f, 0.15f, "Edu 1h 20m • Games 50m • Social 25m"),
            DailyBarStat("Today", "Sunday (1h 50m)", 0.46f, 0.55f, 0.30f, 0.15f, "Edu 1h 00m • Games 35m • Social 15m", highlightColor = true)
        )
    )
    ReportPeriod.LAST_WEEK -> PeriodReportMetrics(
        totalHours = "21",
        totalMinutes = "48",
        deltaLabel = "+3% vs 2w ago",
        avgDaily = "Avg 3h 07m / day",
        eduTime = "9h 45m",
        eduPercent = 45,
        gameTime = "8h 25m",
        gamePercent = 38,
        socialTime = "3h 38m",
        socialPercent = 17,
        bars = listOf(
            DailyBarStat("M", "Monday (3h 05m)", 0.76f, 0.46f, 0.36f, 0.18f, "Edu 1h 25m • Games 1h 05m • Social 35m"),
            DailyBarStat("T", "Tuesday (3h 30m)", 0.85f, 0.42f, 0.40f, 0.18f, "Edu 1h 30m • Games 1h 22m • Social 38m"),
            DailyBarStat("W", "Wednesday (2h 45m)", 0.68f, 0.50f, 0.34f, 0.16f, "Edu 1h 22m • Games 55m • Social 28m"),
            DailyBarStat("T", "Thursday (3h 15m)", 0.80f, 0.44f, 0.40f, 0.16f, "Edu 1h 25m • Games 1h 18m • Social 32m"),
            DailyBarStat("F", "Friday (3h 48m)", 0.92f, 0.38f, 0.44f, 0.18f, "Edu 1h 28m • Games 1h 38m • Social 42m"),
            DailyBarStat("S", "Saturday (2h 55m)", 0.72f, 0.48f, 0.36f, 0.16f, "Edu 1h 24m • Games 1h 03m • Social 28m"),
            DailyBarStat("Sun", "Sunday (2h 30m)", 0.61f, 0.48f, 0.36f, 0.16f, "Edu 1h 11m • Games 1h 04m • Social 15m", highlightColor = true)
        )
    )
    ReportPeriod.MONTHLY -> PeriodReportMetrics(
        totalHours = "78",
        totalMinutes = "20",
        deltaLabel = "-9% vs prev mo",
        avgDaily = "Avg 2h 36m / day",
        eduTime = "39h 10m",
        eduPercent = 50,
        gameTime = "26h 40m",
        gamePercent = 34,
        socialTime = "12h 30m",
        socialPercent = 16,
        bars = listOf(
            DailyBarStat("W1", "Week 1 (21h 10m)", 0.82f, 0.45f, 0.37f, 0.18f, "Edu 9h 30m • Games 7h 50m • Social 3h 50m"),
            DailyBarStat("W2", "Week 2 (20h 05m)", 0.77f, 0.48f, 0.35f, 0.17f, "Edu 9h 38m • Games 7h 02m • Social 3h 25m"),
            DailyBarStat("W3", "Week 3 (18h 20m)", 0.71f, 0.52f, 0.33f, 0.15f, "Edu 9h 32m • Games 6h 03m • Social 2h 45m"),
            DailyBarStat("W4", "Current Week (18h 45m)", 0.73f, 0.49f, 0.35f, 0.16f, "Edu 9h 15m • Games 6h 30m • Social 3h 00m", highlightColor = true)
        )
    )
}

@Composable
fun ReportsScreen(
    uiState: GuardianUiState,
    onSelectChild: (Int) -> Unit,
    onSelectPeriod: (ReportPeriod) -> Unit,
    onNavigateTab: (String) -> Unit,
    onClearMessage: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val activeChild = uiState.activeChild
    val childName = activeChild?.nickname ?: "Leo"
    val metrics = remember(uiState.selectedReportPeriod) { metricsForPeriod(uiState.selectedReportPeriod) }
    var selectedBarIndex by rememberSaveable(uiState.selectedReportPeriod) { mutableIntStateOf(-1) }
    var isExportingPdf by remember { mutableStateOf(false) }
    var exportedPdfTitle by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    AdaptiveTabScaffold(
        currentRoute = Routes.REPORTS,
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (uiState.parentProfile.activeRole == "child") {
                Surface(
                    color = TertiaryFixed,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Stars, contentDescription = null, tint = Color(0xFF002114), modifier = Modifier.size(18.dp))
                            Text(
                                text = "$childName's Explorer Space • Level 4 • ${activeChild?.xpPoints ?: 450} XP",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF002114)
                            )
                        }
                        TextButton(onClick = { onNavigateTab(Routes.AI_RECOMMENDATIONS) }) {
                            Text("AI Quests", style = MaterialTheme.typography.labelMedium, color = Tertiary)
                        }
                    }
                }
            }

            // Header & Filter Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "TELEMETRY & INSIGHTS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Digital Wellness Reports",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Insights,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReportPeriod.entries.forEach { period ->
                    val selected = uiState.selectedReportPeriod == period
                    Surface(
                        onClick = { onSelectPeriod(period) },
                        shape = CircleShape,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                        shadowElevation = if (selected) 3.dp else 0.dp,
                        modifier = Modifier.testTag("filter_${period.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (selected && period == ReportPeriod.THIS_WEEK) {
                                PulsingDot(color = TertiaryFixed, size = 7.dp)
                            }
                            Text(
                                text = period.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (selected && period == ReportPeriod.THIS_WEEK) {
                                Surface(color = PrimaryContainer, shape = CircleShape) {
                                    Text(
                                        text = "Active",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            } else if (period == ReportPeriod.MONTHLY) {
                                Icon(
                                    imageVector = Icons.Filled.CalendarMonth,
                                    contentDescription = null,
                                    tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Cumulative Screen-Time Summary Card + Stacked Bar Chart
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text(
                                text = "Cumulative Screen Time",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = metrics.totalHours,
                                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 36.sp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "h ",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                                Text(
                                    text = metrics.totalMinutes,
                                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 36.sp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "m",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Surface(
                                color = TertiaryContainer,
                                shape = CircleShape
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.TrendingDown,
                                        contentDescription = null,
                                        tint = Color(0xFFBDFFDC),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = metrics.deltaLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFBDFFDC)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = metrics.avgDaily,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Activity Composition",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LegendItem(color = TertiaryContainer, label = "Edu")
                            LegendItem(color = SecondaryContainer, label = "Games")
                            LegendItem(color = MaterialTheme.colorScheme.primary, label = "Social")
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(144.dp)
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        metrics.bars.forEachIndexed { idx, bar ->
                            val isSelected = selectedBarIndex == idx
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable {
                                        selectedBarIndex = if (selectedBarIndex == idx) -1 else idx
                                    }
                                    .testTag("chart_bar_$idx"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .width(if (isSelected) 32.dp else 26.dp)
                                            .fillMaxHeight(bar.totalHeightFraction)
                                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(bar.socialRatio)
                                                .background(MaterialTheme.colorScheme.primary)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(bar.gameRatio)
                                                .background(SecondaryContainer)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(bar.eduRatio)
                                                .background(TertiaryContainer)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = bar.shortLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (bar.highlightColor || isSelected) FontWeight.Bold else FontWeight.SemiBold
                                    ),
                                    color = when {
                                        isSelected || bar.highlightColor -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = selectedBarIndex in metrics.bars.indices) {
                        val selectedBar = metrics.bars.getOrNull(selectedBarIndex)
                        if (selectedBar != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = selectedBar.fullDay,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = selectedBar.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Category Breakdown Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Category, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Text(
                                text = "Category Breakdown",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = if (uiState.selectedReportPeriod == ReportPeriod.MONTHLY) "Monthly Quota" else "Weekly Quota",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    CategoryBreakdownTile(
                        icon = Icons.Filled.School,
                        tint = TertiaryContainer,
                        title = "Educational",
                        apps = "Duolingo, Khan Academy, Scratch",
                        duration = metrics.eduTime,
                        percent = metrics.eduPercent,
                        statusIcon = Icons.Filled.MilitaryTech,
                        statusLabel = "Target Achieved! +1h bonus earned",
                        goalLabel = "Goal: >=8h"
                    )
                    CategoryBreakdownTile(
                        icon = Icons.Filled.SportsEsports,
                        tint = MaterialTheme.colorScheme.secondary,
                        title = "Gaming & Play",
                        apps = "Minecraft, Roblox",
                        duration = metrics.gameTime,
                        percent = metrics.gamePercent,
                        statusIcon = Icons.Filled.CheckCircle,
                        statusLabel = "Within 7h weekly limit",
                        goalLabel = "${activeChild?.bonusMinutesToday ?: 0}m bonus active"
                    )
                    CategoryBreakdownTile(
                        icon = Icons.Filled.Forum,
                        tint = MaterialTheme.colorScheme.primary,
                        title = "Social & Messaging",
                        apps = "Family Messages, Kids Messenger",
                        duration = metrics.socialTime,
                        percent = metrics.socialPercent,
                        statusIcon = Icons.Filled.VerifiedUser,
                        statusLabel = "Safe contacts only • Controlled",
                        goalLabel = "Cap: 45m/day"
                    )
                }
            }

            // Study & Focus Discipline Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SecondaryFixed),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = "Study & Focus Discipline",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(
                            color = TertiaryContainer.copy(alpha = 0.14f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = "Peak Zone",
                                style = MaterialTheme.typography.labelSmall,
                                color = TertiaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.AlarmOn, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(15.dp))
                                    Text("Study Mode Trigger", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("92%", style = MaterialTheme.typography.displayMedium.copy(fontSize = 30.sp), color = MaterialTheme.colorScheme.onSurface)
                                Text("Adherence to 4:00 PM routine", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                                    Text("Focus Blocks", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text("14 ", style = MaterialTheme.typography.displayMedium.copy(fontSize = 30.sp), color = MaterialTheme.colorScheme.onSurface)
                                    Text("sprints", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 4.dp))
                                }
                                Text("350 mins Math & Reading", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Bolt, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Deep focus sprint target",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "${uiState.studyFocusTargetMinutes} minutes",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }

            // Sleep & Night Wind-down Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Bedtime, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = "Sleep & Night Wind-down",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(color = TertiaryContainer, shape = CircleShape) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = Color(0xFFBDFFDC), modifier = Modifier.size(13.dp))
                                Text("Flawless Week", style = MaterialTheme.typography.labelSmall, color = Color(0xFFBDFFDC))
                            }
                        }
                    }

                    SleepMetricRow(
                        icon = Icons.Filled.LockClock,
                        iconTint = TertiaryContainer,
                        title = "Bedtime Lock Success",
                        subtitle = "All 7 nights locked on time",
                        value = "7 / 7",
                        valueColor = TertiaryContainer
                    )
                    SleepMetricRow(
                        icon = Icons.Filled.PowerSettingsNew,
                        iconTint = MaterialTheme.colorScheme.primary,
                        title = "Average Device Dock Time",
                        subtitle = "Target is 9:00 PM",
                        value = "8:54 PM",
                        secondaryValue = "+6m early",
                        valueColor = MaterialTheme.colorScheme.onSurface
                    )
                    SleepMetricRow(
                        icon = Icons.Filled.Nightlight,
                        iconTint = MaterialTheme.colorScheme.secondary,
                        title = "Circadian Blue Light Shield",
                        subtitle = "Warm hue applied post 7:30 PM",
                        value = "100% Active",
                        valueColor = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            // Habit Milestones Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(TertiaryFixedDim.copy(alpha = 0.35f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = TertiaryContainer, modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = "Habit Milestones",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text("+3 Unlocked", style = MaterialTheme.typography.labelSmall, color = TertiaryContainer)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MilestoneBadgeTile(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Filled.NaturePeople,
                            gradientColors = listOf(TertiaryContainer, TertiaryFixedDim),
                            title = "Weekend Outdoor Hero",
                            subtitle = "4h Active Play",
                            subtitleColor = TertiaryContainer
                        )
                        MilestoneBadgeTile(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Filled.Calculate,
                            gradientColors = listOf(SecondaryContainer, MaterialTheme.colorScheme.secondary),
                            title = "Math Sprint Master",
                            subtitle = "10 Modules Done",
                            subtitleColor = MaterialTheme.colorScheme.secondary
                        )
                        MilestoneBadgeTile(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Filled.NightsStay,
                            gradientColors = listOf(MaterialTheme.colorScheme.primary, PrimaryContainer),
                            title = "Zero Bedtime Overages",
                            subtitle = "7-Day Streak",
                            subtitleColor = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // AI Pediatric Assessment & Export Banner
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.surfaceContainerHigh,
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                )
                            )
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SampleAiNoticeSurfaceBanner()

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.SmartToy, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "AI PEDIATRIC ASSESSMENT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = uiState.aiInsight?.wellnessScore ?: "9.4 Wellness Score",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TertiaryContainer
                                )
                            }
                            Text(
                                text = uiState.aiInsight?.pediatricAssessment
                                    ?: "$childName maintained an exceptional 49% educational ratio this cycle. Cognitive load remained balanced with steady evening wind-down.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Child Learning Context Media Banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(116.dp)
                            .clip(RoundedCornerShape(14.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_welcome_hero),
                            contentDescription = "Child healthy digital learning context",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color(0xCC131B2E))
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.Verified, contentDescription = null, tint = TertiaryFixed, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "Healthy Learning Profile Verified",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                            Text(
                                text = activeChild?.ageTier?.replaceFirstChar { it.uppercase() } ?: "Junior",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }

                    // Quick link to AI Recommendations
                    Surface(
                        onClick = { onNavigateTab(Routes.AI_RECOMMENDATIONS) },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reports_explore_ai_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Explore ${uiState.recommendations.size} AI Picks for $childName",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "Open Feed",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // Export Action Button
                    Button(
                        onClick = {
                            if (!isExportingPdf) {
                                isExportingPdf = true
                                scope.launch {
                                    delay(800L)
                                    isExportingPdf = false
                                    exportedPdfTitle = "${childName}_Clinical_Report.pdf"
                                    onShowMessage("Generated ${childName}_Clinical_Report.pdf")
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("export_pdf_report_btn")
                    ) {
                        if (isExportingPdf) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generating Clinical PDF...", style = MaterialTheme.typography.labelLarge)
                        } else {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Export PDF Report for Pediatrician / School", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Includes clinical screen-wellness rubric & COPPA certification",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (exportedPdfTitle != null) {
        AlertDialog(
            onDismissRequest = { exportedPdfTitle = null },
            title = { Text("Clinical Summary Ready") },
            text = {
                Text(
                    "Prepared ${exportedPdfTitle} for ${activeChild?.fullName ?: "Leo Jenkins"} covering ${uiState.selectedReportPeriod.label} (${metrics.totalHours}h ${metrics.totalMinutes}m total, ${metrics.eduPercent}% educational ratio, 7/7 bedtime adherence)."
                )
            },
            confirmButton = {
                TextButton(onClick = { exportedPdfTitle = null }) {
                    Text("Done")
                }
            }
        )
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun CategoryBreakdownTile(
    icon: ImageVector,
    tint: Color,
    title: String,
    apps: String,
    duration: String,
    percent: Int,
    statusIcon: ImageVector,
    statusLabel: String,
    goalLabel: String
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(tint.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
                    }
                    Column {
                        Text(text = title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                        Text(text = apps, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = duration, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                    Text(text = "$percent%", style = MaterialTheme.typography.labelSmall, color = tint)
                }
            }

            LinearProgressIndicator(
                progress = { (percent / 100f).coerceIn(0f, 1f) },
                color = tint,
                trackColor = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(statusIcon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
                    Text(text = statusLabel, style = MaterialTheme.typography.labelSmall, color = tint)
                }
                Text(text = goalLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SleepMetricRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    value: String,
    secondaryValue: String? = null,
    valueColor: Color
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
                Column {
                    Text(text = title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(text = value, style = MaterialTheme.typography.headlineSmall.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = valueColor)
                if (secondaryValue != null) {
                    Text(text = secondaryValue, style = MaterialTheme.typography.labelSmall, color = TertiaryContainer)
                }
            }
        }
    }
}

@Composable
private fun MilestoneBadgeTile(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    gradientColors: List<Color>,
    title: String,
    subtitle: String,
    subtitleColor: Color
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(gradientColors)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = subtitleColor,
                textAlign = TextAlign.Center
            )
        }
    }
}
