package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GuardianStackTopBar
import com.example.ui.components.PulsingDot
import com.example.ui.theme.PrimaryFixed
import com.example.ui.theme.Tertiary
import com.example.ui.theme.TertiaryContainer
import com.example.ui.theme.TertiaryFixed

@Composable
fun RoleSelectionScreen(
    initialRole: String,
    xpPoints: Int,
    onBackClick: () -> Unit,
    onContinueClick: (role: String) -> Unit,
    onPairSecondaryClick: () -> Unit
) {
    var selectedRole by rememberSaveable { mutableStateOf(initialRole) }
    val isParent = selectedRole == "parent"

    val ctaColor by animateColorAsState(
        targetValue = if (isParent) MaterialTheme.colorScheme.primary else TertiaryContainer,
        label = "ctaColor"
    )

    Scaffold(
        topBar = { GuardianStackTopBar(onBackClick = onBackClick) },
        containerColor = MaterialTheme.colorScheme.surface,
        contentWindowInsets = WindowInsets.navigationBars
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Multi-Profile Hub Header
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = CircleShape
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PulsingDot(color = MaterialTheme.colorScheme.primary, size = 6.dp)
                                Text(
                                    text = "MULTI-PROFILE HUB",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Devices,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Galaxy Tab (Home)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Who is using this device right now?",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Choose your role to load the tailored interface.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Parent / Guardian Card
                RoleSelectionCard(
                    selected = isParent,
                    accentColor = MaterialTheme.colorScheme.primary,
                    badgeBg = PrimaryFixed,
                    badgeTextColor = MaterialTheme.colorScheme.primary,
                    badgeIcon = Icons.Filled.VerifiedUser,
                    badgeLabel = "Full Control & Insights",
                    mainIcon = Icons.Filled.QueryStats,
                    subBadgeIcon = Icons.Filled.Shield,
                    subBadgeColor = MaterialTheme.colorScheme.primary,
                    title = "Parent / Guardian",
                    titleEndIcon = Icons.Filled.Verified,
                    description = "Manage screen time, set smart study schedules, approve apps, and review AI wellness reports.",
                    footerLeftIcon = Icons.Filled.Fingerprint,
                    footerLeftText = "PIN / Biometric Protected",
                    footerRightText = "Active Sync",
                    showPulseOnFooter = true,
                    onClick = { selectedRole = "parent" },
                    testTag = "role_parent_card"
                )

                // Child / Student Card
                RoleSelectionCard(
                    selected = !isParent,
                    accentColor = TertiaryContainer,
                    badgeBg = TertiaryFixed,
                    badgeTextColor = Color(0xFF002114),
                    badgeIcon = Icons.Filled.Stars,
                    badgeLabel = "Gamified & Friendly",
                    mainIcon = Icons.Filled.SmartToy,
                    subBadgeIcon = Icons.Filled.RocketLaunch,
                    subBadgeColor = MaterialTheme.colorScheme.secondary,
                    title = "Child / Student",
                    titleEndIcon = Icons.Filled.Celebration,
                    description = "Track remaining play time, unlock cool badges, chat with Nova AI study pal, and earn XP.",
                    footerLeftIcon = Icons.Filled.Mood,
                    footerLeftText = "Safe Kid Space",
                    footerRightText = "Level 4 Explorer • $xpPoints XP",
                    showPulseOnFooter = false,
                    onClick = { selectedRole = "child" },
                    testTag = "role_child_card"
                )

                // Info Box
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        }
                        Text(
                            text = "You can switch roles or pair additional family devices anytime from Account Settings.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Primary CTA
                Button(
                    onClick = { onContinueClick(selectedRole) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ctaColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("primary_cta_btn")
                ) {
                    Text(
                        text = if (isParent) "Continue as Parent" else "Continue as Child",
                        style = MaterialTheme.typography.headlineSmall.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
                }

                // Secondary Pairing Quick Action
                TextButton(
                    onClick = onPairSecondaryClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pair_secondary_button")
                ) {
                    Icon(Icons.Filled.AddLink, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Need to pair a secondary child tablet? Tap here",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun RoleSelectionCard(
    selected: Boolean,
    accentColor: Color,
    badgeBg: Color,
    badgeTextColor: Color,
    badgeIcon: androidx.compose.ui.graphics.vector.ImageVector,
    badgeLabel: String,
    mainIcon: androidx.compose.ui.graphics.vector.ImageVector,
    subBadgeIcon: androidx.compose.ui.graphics.vector.ImageVector,
    subBadgeColor: Color,
    title: String,
    titleEndIcon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    footerLeftIcon: androidx.compose.ui.graphics.vector.ImageVector,
    footerLeftText: String,
    footerRightText: String,
    showPulseOnFooter: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = if (selected) 6.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (selected) 1f else 0.88f)
            .then(
                if (selected) Modifier.border(2.dp, accentColor.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                else Modifier
            )
            .testTag(testTag)
    ) {
        Column {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(color = badgeBg, shape = CircleShape) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(badgeIcon, contentDescription = null, tint = badgeTextColor, modifier = Modifier.size(14.dp))
                            Text(
                                text = badgeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeTextColor
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(if (selected) accentColor else MaterialTheme.colorScheme.surfaceContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(Icons.Filled.Check, contentDescription = "$title selected", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(modifier = Modifier.size(56.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(mainIcon, contentDescription = null, tint = accentColor, modifier = Modifier.size(30.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .align(Alignment.BottomEnd)
                                .clip(CircleShape)
                                .background(subBadgeColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(subBadgeIcon, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Icon(titleEndIcon, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(footerLeftIcon, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
                    Text(
                        text = footerLeftText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = footerRightText,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (showPulseOnFooter) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                    )
                    if (showPulseOnFooter) {
                        PulsingDot(color = TertiaryContainer, size = 7.dp)
                    }
                }
            }
        }
    }
}
