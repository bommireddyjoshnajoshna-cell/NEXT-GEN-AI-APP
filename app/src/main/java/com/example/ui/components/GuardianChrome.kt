package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ChildProfileEntity
import com.example.ui.Routes
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.PrimaryFixed
import com.example.ui.theme.SecondaryContainer
import com.example.ui.theme.SecondaryFixed
import com.example.ui.theme.TertiaryContainer
import com.example.ui.theme.TertiaryFixed
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PulsingDot(
    color: Color = TertiaryContainer,
    size: Dp = 8.dp
) {
    val transition = rememberInfiniteTransition(label = "pulse")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color.copy(alpha = alpha))
    )
}

@Composable
fun GuardianStackTopBar(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.statusBars)
                .height(64.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("go_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBackIos,
                    contentDescription = "Go back",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AdminPanelSettings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        text = "NEXT GEN AI",
                        style = MaterialTheme.typography.headlineSmall.copy(fontSize = 16.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "DIGITAL GUARDIAN",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = "Guardian account",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun GuardianTabTopBar(
    children: List<ChildProfileEntity>,
    activeChildIndex: Int,
    unreadAlertsCount: Int,
    onSelectChild: (Int) -> Unit,
    onBellClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeChild = children.getOrNull(activeChildIndex) ?: children.firstOrNull()
    var dropdownExpanded by remember { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.statusBars)
                .height(64.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        text = "NEXT GEN",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "AI Parent",
                        style = MaterialTheme.typography.headlineSmall.copy(fontSize = 16.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .width(1.dp)
                        .height(20.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )

                Box {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = CircleShape,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { dropdownExpanded = true }
                            .testTag("child_selector_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PulsingDot(color = TertiaryContainer, size = 8.dp)
                            Text(
                                text = activeChild?.nickname ?: "Leo",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = "Switch child profile",
                                tint = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        children.forEachIndexed { idx, child ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "${child.nickname} (${child.ageTier.replaceFirstChar { it.uppercase() }})",
                                        fontWeight = if (idx == activeChildIndex) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                leadingIcon = {
                                    if (idx == activeChildIndex) {
                                        Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    }
                                },
                                onClick = {
                                    onSelectChild(idx)
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onBellClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("top_bell_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadAlertsCount > 0) {
                                Badge(containerColor = PrimaryContainer)
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = "Notifications and alerts",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable { onProfileClick() }
                        .testTag("top_profile_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = "Guardian settings",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

data class NavTabItem(
    val route: String,
    val label: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val testTag: String
)

val guardianNavTabs = listOf(
    NavTabItem(Routes.REPORTS, "Reports", Icons.Filled.Insights, Icons.Outlined.Insights, "nav_reports"),
    NavTabItem(Routes.AI_RECOMMENDATIONS, "AI Picks", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_ai_picks"),
    NavTabItem(Routes.NOTIFICATIONS, "Alerts", Icons.Filled.Notifications, Icons.Outlined.Notifications, "nav_notifications"),
    NavTabItem(Routes.SETTINGS, "Settings", Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings")
)

@Composable
fun GuardianBottomNavBar(
    currentRoute: String?,
    unreadAlertsCount: Int,
    onNavigateTab: (String) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        tonalElevation = 4.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        guardianNavTabs.forEach { tab ->
            val selected = currentRoute == tab.route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigateTab(tab.route) },
                modifier = Modifier.testTag(tab.testTag),
                icon = {
                    if (tab.route == Routes.NOTIFICATIONS && unreadAlertsCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge {
                                    Text(unreadAlertsCount.toString())
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label
                            )
                        }
                    } else {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label
                        )
                    }
                },
                label = {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = PrimaryFixed,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
fun GuardianNavRail(
    currentRoute: String?,
    unreadAlertsCount: Int,
    onNavigateTab: (String) -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        guardianNavTabs.forEach { tab ->
            val selected = currentRoute == tab.route
            NavigationRailItem(
                selected = selected,
                onClick = { onNavigateTab(tab.route) },
                modifier = Modifier.testTag(tab.testTag),
                icon = {
                    if (tab.route == Routes.NOTIFICATIONS && unreadAlertsCount > 0) {
                        BadgedBox(badge = { Badge { Text(unreadAlertsCount.toString()) } }) {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label
                            )
                        }
                    } else {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label
                        )
                    }
                },
                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = PrimaryFixed
                )
            )
        }
    }
}

@Composable
fun ChildAvatarArtwork(
    avatarKey: String,
    modifier: Modifier = Modifier
) {
    when (avatarKey) {
        "explorer" -> {
            Image(
                painter = painterResource(id = R.drawable.img_child_avatar_leo),
                contentDescription = "Explorer companion avatar",
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }
        "adventurer" -> {
            Box(
                modifier = modifier.background(
                    Brush.linearGradient(listOf(Color(0xFF007D57), Color(0xFF2563EB)))
                ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Explore,
                    contentDescription = "Adventurer companion avatar",
                    tint = Color.White,
                    modifier = Modifier.fillMaxSize(0.55f)
                )
            }
        }
        "robot" -> {
            Box(
                modifier = modifier.background(
                    Brush.linearGradient(listOf(Color(0xFF2563EB), Color(0xFF6063EE)))
                ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.SmartToy,
                    contentDescription = "Robot Pal companion avatar",
                    tint = Color(0xFFBDFFDC),
                    modifier = Modifier.fillMaxSize(0.55f)
                )
            }
        }
        else -> {
            Box(
                modifier = modifier.background(
                    Brush.linearGradient(listOf(Color(0xFFEA580C), Color(0xFFF59E0B)))
                ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Pets,
                    contentDescription = "Fox Scout companion avatar",
                    tint = Color.White,
                    modifier = Modifier.fillMaxSize(0.55f)
                )
            }
        }
    }
}

@Composable
fun RecommendationVisualArtwork(
    visualTheme: String,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        when (visualTheme) {
            "space" -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.linearGradient(
                            listOf(Color(0xFF0A122A), Color(0xFF1E3A8A), Color(0xFF4C1D95))
                        )
                    )
                    // Nebulae glow
                    drawCircle(
                        color = Color(0xFFF59E0B).copy(alpha = 0.24f),
                        radius = size.minDimension * 0.48f,
                        center = Offset(size.width * 0.68f, size.height * 0.42f)
                    )
                    drawCircle(
                        color = Color(0xFF38BDF8).copy(alpha = 0.28f),
                        radius = size.minDimension * 0.36f,
                        center = Offset(size.width * 0.35f, size.height * 0.6f)
                    )
                    // Hexagonal mirror cluster
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.48f
                    val r = size.minDimension * 0.17f
                    val hexPath = Path().apply {
                        for (i in 0..5) {
                            val angle = Math.toRadians((60 * i - 30).toDouble())
                            val px = cx + (r * cos(angle)).toFloat()
                            val py = cy + (r * sin(angle)).toFloat()
                            if (i == 0) moveTo(px, py) else lineTo(px, py)
                        }
                        close()
                    }
                    drawPath(hexPath, color = Color(0xFFFBBF24).copy(alpha = 0.85f))
                    drawPath(hexPath, color = Color.White.copy(alpha = 0.7f), style = Stroke(width = 3f))
                    // Twinkling stars
                    listOf(
                        Offset(0.15f, 0.22f), Offset(0.28f, 0.75f),
                        Offset(0.82f, 0.20f), Offset(0.88f, 0.72f), Offset(0.55f, 0.15f)
                    ).forEach { pt ->
                        drawCircle(
                            color = Color.White.copy(alpha = 0.85f),
                            radius = 3.5f,
                            center = Offset(size.width * pt.x, size.height * pt.y)
                        )
                    }
                }
            }
            "crane" -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.linearGradient(
                            listOf(Color(0xFF0F766E), Color(0xFF0284C7), Color(0xFF1D4ED8))
                        )
                    )
                    drawCircle(
                        color = Color(0xFF85F8C4).copy(alpha = 0.22f),
                        radius = size.minDimension * 0.42f,
                        center = Offset(size.width * 0.72f, size.height * 0.3f)
                    )
                    // Hydraulic crane beam silhouette
                    drawLine(
                        color = Color(0xFFFBBF24),
                        start = Offset(size.width * 0.25f, size.height * 0.85f),
                        end = Offset(size.width * 0.52f, size.height * 0.28f),
                        strokeWidth = 14f
                    )
                    drawLine(
                        color = Color(0xFF93C5FD),
                        start = Offset(size.width * 0.52f, size.height * 0.28f),
                        end = Offset(size.width * 0.78f, size.height * 0.52f),
                        strokeWidth = 10f
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.9f),
                        radius = 12f,
                        center = Offset(size.width * 0.52f, size.height * 0.28f)
                    )
                }
                Icon(
                    imageVector = Icons.Filled.Construction,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.28f),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(64.dp)
                )
            }
            "robotics" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(listOf(Color(0xFF1E3A8A), Color(0xFF0284C7)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.PrecisionManufacturing,
                        contentDescription = null,
                        tint = TertiaryFixed,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }
            "mindset" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(listOf(Color(0xFF4338CA), Color(0xFF6366F1)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Psychology,
                        contentDescription = null,
                        tint = Color(0xFFFEF08A),
                        modifier = Modifier.size(38.dp)
                    )
                }
            }
            "social" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(listOf(Color(0xFF0F766E), Color(0xFF10B981)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(SecondaryFixed),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalanceWallet,
                        contentDescription = null,
                        tint = TertiaryContainer,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SampleAiNoticePill(modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.22f),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.RocketLaunch,
                contentDescription = null,
                tint = TertiaryFixed,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "Sample AI Preview • Connect Firebase AI Logic for live Gemini curation",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@Composable
fun SampleAiNoticeSurfaceBanner(modifier: Modifier = Modifier) {
    Surface(
        color = PrimaryFixed.copy(alpha = 0.65f),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "Sample AI insight shown — Gemini features require Firebase AI Logic.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun AdaptiveTabScaffold(
    currentRoute: String,
    children: List<ChildProfileEntity>,
    activeChildIndex: Int,
    unreadAlertsCount: Int,
    statusMessage: String?,
    onClearMessage: () -> Unit,
    onSelectChild: (Int) -> Unit,
    onNavigateTab: (String) -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        if (!statusMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusMessage)
            onClearMessage()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            topBar = {
                GuardianTabTopBar(
                    children = children,
                    activeChildIndex = activeChildIndex,
                    unreadAlertsCount = unreadAlertsCount,
                    onSelectChild = onSelectChild,
                    onBellClick = { onNavigateTab(Routes.NOTIFICATIONS) },
                    onProfileClick = { onNavigateTab(Routes.SETTINGS) }
                )
            },
            bottomBar = {
                if (!useRail) {
                    GuardianBottomNavBar(
                        currentRoute = currentRoute,
                        unreadAlertsCount = unreadAlertsCount,
                        onNavigateTab = onNavigateTab
                    )
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.surface,
            contentWindowInsets = WindowInsets.navigationBars
        ) { innerPadding ->
            if (useRail) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    GuardianNavRail(
                        currentRoute = currentRoute,
                        unreadAlertsCount = unreadAlertsCount,
                        onNavigateTab = onNavigateTab
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 760.dp)
                        ) {
                            content(PaddingValues(0.dp))
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    content(PaddingValues(0.dp))
                }
            }
        }
    }
}

