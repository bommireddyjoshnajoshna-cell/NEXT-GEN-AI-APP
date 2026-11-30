package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.SendToMobile
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AiRecommendationEntity
import com.example.ui.GuardianUiState
import com.example.ui.RecommendationTab
import com.example.ui.Routes
import com.example.ui.components.AdaptiveTabScaffold
import com.example.ui.components.PulsingDot
import com.example.ui.components.RecommendationVisualArtwork
import com.example.ui.components.SampleAiNoticePill
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.TertiaryContainer
import com.example.ui.theme.TertiaryFixed

@Composable
fun AiRecommendationsScreen(
    uiState: GuardianUiState,
    onSelectChild: (Int) -> Unit,
    onSelectTab: (RecommendationTab) -> Unit,
    onToggleSelection: (AiRecommendationEntity) -> Unit,
    onQueueSingle: (AiRecommendationEntity) -> Unit,
    onQueueAllSelected: () -> Unit,
    onGenerateSample: (String) -> Unit,
    onNavigateTab: (String) -> Unit,
    onClearMessage: () -> Unit
) {
    val activeChild = uiState.activeChild
    val childName = activeChild?.nickname ?: "Leo"
    val ageLabel = activeChild?.dobLabel?.substringAfter("(", "")?.substringBefore(")", "Age 8") ?: "Age 8"

    val filteredRecommendations = remember(uiState.recommendations, uiState.selectedRecommendationTab) {
        when (uiState.selectedRecommendationTab) {
            RecommendationTab.CAREER -> uiState.recommendations.filter { it.tabGroup == "career" || it.category == "career" }
            RecommendationTab.FINANCIAL -> uiState.recommendations.filter { it.tabGroup == "financial" || it.category == "financial" }
            else -> uiState.recommendations
        }
    }

    var previewItem by remember { mutableStateOf<AiRecommendationEntity?>(null) }

    AdaptiveTabScaffold(
        currentRoute = Routes.AI_RECOMMENDATIONS,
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
            // Sub-Navigation Pill Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RecommendationTab.entries.forEach { tab ->
                    val isSelected = uiState.selectedRecommendationTab == tab
                    Surface(
                        onClick = {
                            if (tab == RecommendationTab.OVERVIEW) {
                                onNavigateTab(Routes.REPORTS)
                            } else {
                                onSelectTab(tab)
                            }
                        },
                        shape = CircleShape,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                        shadowElevation = if (isSelected) 2.dp else 0.dp,
                        modifier = Modifier.testTag("rec_tab_${tab.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Hero Insight Banner
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(PrimaryContainer, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                            )
                        )
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.2f),
                            shape = CircleShape
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PulsingDot(color = TertiaryFixed, size = 7.dp)
                                Text(
                                    text = "AI GROWTH ENGINE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TertiaryFixed
                                )
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.22f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = "$childName ($ageLabel)",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = uiState.aiInsight?.headline ?: "Nurturing Tomorrow's Engineer",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = uiState.aiInsight?.summary
                            ?: "Sample smart content adapted to $childName's cognitive growth and spatial curiosity.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                    )

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Psychology, contentDescription = null, tint = TertiaryFixed, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Tailored Interests: ${uiState.aiInsight?.tailoredInterests ?: "Science • Robotics • Creative Building"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }

                    SampleAiNoticePill()

                    Button(
                        onClick = {
                            val focus = when (uiState.selectedRecommendationTab) {
                                RecommendationTab.CAREER -> "career"
                                RecommendationTab.FINANCIAL -> "financial"
                                else -> "curated"
                            }
                            onGenerateSample(focus)
                        },
                        enabled = !uiState.isGeneratingSample,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(alpha = 0.2f),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("generate_sample_ai_pick_btn")
                    ) {
                        if (uiState.isGeneratingSample) {
                            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Preparing Sample Discovery...", style = MaterialTheme.typography.labelMedium)
                        } else {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Generate Sample AI Pick", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // Counter Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${filteredRecommendations.size} Fresh Discoveries",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(TertiaryContainer)
                    )
                }
                Text(
                    text = "Sample Curated Feed",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Grouped Sections
            val videoItems = filteredRecommendations.filter { it.category == "video" }
            val financialItems = filteredRecommendations.filter { it.category == "financial" }
            val careerItems = filteredRecommendations.filter { it.category == "career" }
            val mindsetItems = filteredRecommendations.filter { it.category == "mindset" }
            val socialItems = filteredRecommendations.filter { it.category == "social" }

            if (videoItems.isNotEmpty()) {
                SectionHeaderRow(
                    icon = Icons.Filled.SmartDisplay,
                    iconTint = MaterialTheme.colorScheme.primary,
                    title = "Age-Based Educational Videos",
                    trailingLabel = "LEVEL 3 SCANNED",
                    trailingColor = TertiaryContainer
                )
                videoItems.forEach { item ->
                    HeroVideoRecommendationCard(
                        item = item,
                        onToggleSelect = { onToggleSelection(item) },
                        onActionClick = {
                            onQueueSingle(item)
                        },
                        onPlayPreview = { previewItem = item }
                    )
                }
            }

            if (financialItems.isNotEmpty()) {
                SectionHeaderRow(
                    icon = Icons.Filled.Savings,
                    iconTint = TertiaryContainer,
                    title = "Financial Literacy for Kids",
                    trailingLabel = "GAMIFIED",
                    trailingColor = MaterialTheme.colorScheme.secondary
                )
                financialItems.forEach { item ->
                    CompactRecommendationCard(
                        item = item,
                        childName = childName,
                        showXpStrip = true,
                        onToggleSelect = { onToggleSelection(item) },
                        onActionClick = { previewItem = item }
                    )
                }
            }

            if (careerItems.isNotEmpty()) {
                SectionHeaderRow(
                    icon = Icons.Filled.RocketLaunch,
                    iconTint = MaterialTheme.colorScheme.primary,
                    title = "Career Guidance & Future Sparks"
                )
                careerItems.forEach { item ->
                    CompactRecommendationCard(
                        item = item,
                        childName = childName,
                        onToggleSelect = { onToggleSelection(item) },
                        onActionClick = { onQueueSingle(item) }
                    )
                }
            }

            if (mindsetItems.isNotEmpty()) {
                SectionHeaderRow(
                    icon = Icons.Filled.Psychology,
                    iconTint = MaterialTheme.colorScheme.secondary,
                    title = "Motivational & Mindset Boost"
                )
                mindsetItems.forEach { item ->
                    CompactRecommendationCard(
                        item = item,
                        childName = childName,
                        onToggleSelect = { onToggleSelection(item) },
                        onActionClick = { onQueueSingle(item) }
                    )
                }
            }

            if (socialItems.isNotEmpty()) {
                SectionHeaderRow(
                    icon = Icons.Filled.Forum,
                    iconTint = MaterialTheme.colorScheme.primary,
                    title = "Communication & Social Skills"
                )
                socialItems.forEach { item ->
                    CompactRecommendationCard(
                        item = item,
                        childName = childName,
                        isWarningBadge = true,
                        onToggleSelect = { onToggleSelection(item) },
                        onActionClick = { previewItem = item }
                    )
                }
            }

            // Primary Sticky/Bottom Action CTA
            Column(
                modifier = Modifier.padding(top = 6.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = onQueueAllSelected,
                    enabled = uiState.selectedRecommendationCount > 0,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("add_quest_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.PlaylistAddCheck, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Add Selected to $childName's Daily Quest",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(color = Color.White, shape = CircleShape) {
                        Text(
                            text = uiState.selectedRecommendationCount.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Synced with $childName's NextGen Child Companion Tablet",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    previewItem?.let { item ->
        val previewDetail = when (item.category) {
            "financial" -> "Sample Quiz Questions:\n1. If Leo earns 10 coins and saves 4 in his Seed Jar, how many grow with a +25% weekly bonus?\n2. Pick which item is a Need vs. a Want."
            "social" -> "Sample Safe Chat Script:\nInstead of yelling when a teammate misses a pass, say: 'Good try! Want to switch spots next round?'"
            else -> "${item.description}\n\nVerified safe educational media (${item.durationText}) from ${item.sourceName}."
        }
        AlertDialog(
            onDismissRequest = { previewItem = null },
            title = { Text(item.title) },
            text = { Text(previewDetail) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onQueueSingle(item)
                        previewItem = null
                    }
                ) {
                    Text("Queue for $childName")
                }
            },
            dismissButton = {
                TextButton(onClick = { previewItem = null }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun SectionHeaderRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    title: String,
    trailingLabel: String? = null,
    trailingColor: Color = MaterialTheme.colorScheme.primary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        if (trailingLabel != null) {
            Text(
                text = trailingLabel,
                style = MaterialTheme.typography.labelSmall,
                color = trailingColor
            )
        }
    }
}

@Composable
private fun HeroVideoRecommendationCard(
    item: AiRecommendationEntity,
    onToggleSelect: () -> Unit,
    onActionClick: () -> Unit,
    onPlayPreview: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                RecommendationVisualArtwork(
                    visualTheme = item.visualTheme,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, Color(0xBB131B2E)))
                        )
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.Verified, contentDescription = null, tint = TertiaryContainer, modifier = Modifier.size(14.dp))
                        Text(item.badgeText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                Surface(
                    color = Color(0xBF283044),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = item.durationText,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.sourceName,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Surface(
                        onClick = onPlayPreview,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Preview ${item.title}", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )
                Checkbox(
                    checked = item.isSelected,
                    onCheckedChange = { onToggleSelect() },
                    colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.testTag("rec_check_${item.id}")
                )
            }

            Text(
                text = item.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Filled.Insights, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                    Text(item.metricText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Surface(
                    onClick = onActionClick,
                    shape = CircleShape,
                    color = if (item.isQueued) TertiaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.testTag("rec_cta_${item.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (item.isQueued) Icons.Filled.CheckCircle else Icons.Filled.SendToMobile,
                            contentDescription = null,
                            tint = if (item.isQueued) Color.White else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (item.isQueued) "Queued" else item.ctaText,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (item.isQueued) Color.White else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactRecommendationCard(
    item: AiRecommendationEntity,
    childName: String,
    showXpStrip: Boolean = false,
    isWarningBadge: Boolean = false,
    onToggleSelect: () -> Unit,
    onActionClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    RecommendationVisualArtwork(visualTheme = item.visualTheme, modifier = Modifier.fillMaxSize())
                    if (item.category == "career") {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(4.dp)
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Explore, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = when {
                                isWarningBadge -> ErrorContainer
                                showXpStrip -> TertiaryFixed
                                else -> MaterialTheme.colorScheme.surfaceContainer
                            },
                            shape = CircleShape
                        ) {
                            Text(
                                text = item.badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = when {
                                    isWarningBadge -> MaterialTheme.colorScheme.error
                                    showXpStrip -> Color(0xFF002114)
                                    else -> MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Checkbox(
                            checked = item.isSelected,
                            onCheckedChange = { onToggleSelect() },
                            colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.testTag("rec_check_${item.id}")
                        )
                    }
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (showXpStrip) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(TertiaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.MilitaryTech, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                            Text("$childName's Reward Incentive", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Surface(color = MaterialTheme.colorScheme.surfaceContainerLowest, shape = CircleShape) {
                            Text(
                                text = item.metricText,
                                style = MaterialTheme.typography.labelSmall,
                                color = TertiaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (showXpStrip) "Age Appropriate" else item.metricText,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (showXpStrip) TertiaryContainer else MaterialTheme.colorScheme.secondary
                )
                Surface(
                    onClick = onActionClick,
                    shape = CircleShape,
                    color = if (item.isQueued) TertiaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.testTag("rec_cta_${item.id}")
                ) {
                    Text(
                        text = if (item.isQueued) "Queued" else item.ctaText,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (item.isQueued) Color.White else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }
}
