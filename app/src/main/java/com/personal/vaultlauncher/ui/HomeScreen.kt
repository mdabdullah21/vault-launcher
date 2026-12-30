package com.personal.vaultlauncher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.personal.vaultlauncher.data.AppInfo
import com.personal.vaultlauncher.ui.theme.EmeraldAccent
import com.personal.vaultlauncher.ui.theme.EmeraldBorder
import com.personal.vaultlauncher.ui.theme.TextMuted
import com.personal.vaultlauncher.ui.theme.TextPrimary
import com.personal.vaultlauncher.ui.theme.TextSecondary
import com.personal.vaultlauncher.ui.theme.TitaniumBlue
import com.personal.vaultlauncher.ui.theme.TitaniumGlowMid
import com.personal.vaultlauncher.ui.theme.TitaniumGlowTop
import com.personal.vaultlauncher.ui.theme.VaultBackground
import com.personal.vaultlauncher.ui.theme.VaultBorder
import com.personal.vaultlauncher.ui.theme.VaultDockGlass
import com.personal.vaultlauncher.ui.theme.VaultSurface
import com.personal.vaultlauncher.ui.theme.VaultSurfaceElevated
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val SECRET_VAULT_CODE = "##00"
private const val HOME_PAGE_SIZE = 12 // 4 columns x 3 rows per iPhone Home page

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    homeApps: List<AppInfo>,
    dockApps: List<AppInfo>,
    allVisibleApps: List<AppInfo>,
    isDefaultLauncher: Boolean,
    onOpenDefaultHomeSettings: () -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    onAddToHome: (AppInfo) -> Unit,
    onRemoveFromHome: (AppInfo) -> Unit,
    onMoveHomeApp: (AppInfo, Int) -> Unit,
    onPinToDock: (AppInfo) -> Unit,
    onRemoveFromDock: (AppInfo) -> Unit,
    onUninstallApp: (AppInfo) -> Unit,
    onOpenAppInfo: (AppInfo) -> Unit,
    onTriggerVault: () -> Unit
) {
    var isAppDrawerOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedAppForMenu by remember { mutableStateOf<AppInfo?>(null) }
    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val haptics = LocalHapticFeedback.current

    // If App Drawer is open, Back closes it; otherwise Back is disabled like a real Home Screen.
    BackHandler(enabled = true) {
        if (isAppDrawerOpen) {
            isAppDrawerOpen = false
            searchQuery = ""
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            currentTimeMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val dateFormatter = remember { SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()) }
    val formattedTime = remember(currentTimeMillis) { timeFormatter.format(Date(currentTimeMillis)) }
    val formattedDate = remember(currentTimeMillis) { dateFormatter.format(Date(currentTimeMillis)) }

    val homePackageSet = remember(homeApps) {
        homeApps.map { it.packageName }.toSet()
    }

    val dockPackageSet = remember(dockApps) {
        dockApps.map { it.packageName }.toSet()
    }

    val pages = remember(homeApps) {
        if (homeApps.isEmpty()) listOf(emptyList())
        else homeApps.chunked(HOME_PAGE_SIZE)
    }

    val pagerState = rememberPagerState(pageCount = { pages.size })

    val filteredDrawerApps = remember(allVisibleApps, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) allVisibleApps
        else allVisibleApps.filter { it.name.contains(q, ignoreCase = true) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        TitaniumGlowTop.copy(alpha = 0.48f),
                        TitaniumGlowMid.copy(alpha = 0.36f),
                        VaultBackground
                    )
                )
            )
            // Smooth upward swipe anywhere on the Home Screen opens App Library
            .pointerInput(isAppDrawerOpen) {
                if (!isAppDrawerOpen) {
                    var totalVerticalDrag = 0f
                    detectVerticalDragGestures(
                        onDragStart = { totalVerticalDrag = 0f },
                        onVerticalDrag = { _, dragAmount ->
                            totalVerticalDrag += dragAmount
                            if (totalVerticalDrag < -45f) {
                                isAppDrawerOpen = true
                                totalVerticalDrag = 0f
                            }
                        }
                    )
                }
            }
    ) {
        // ==================== LAYER 1: STEALTH IPHONE HOME PAGES ====================
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Clean iOS Clock & Date (Stealth Vault Trigger on Long-Press — zero lock icon!)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp, bottom = 12.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .combinedClickable(
                        onClick = {},
                        onLongClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onTriggerVault()
                        }
                    )
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary.copy(alpha = 0.9f)
                    )
                )
                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.displayLarge
                )
            }

            if (!isDefaultLauncher) {
                Surface(
                    onClick = onOpenDefaultHomeSettings,
                    shape = RoundedCornerShape(18.dp),
                    color = VaultSurface,
                    border = BorderStroke(1.dp, EmeraldBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Set as Default Home App",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Text(
                                text = "Required so hidden apps stay hidden on Home press",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextMuted,
                                    fontSize = 10.sp
                                )
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Enable",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = EmeraldAccent,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            // Paged iPhone Home Screen Grid (Swipe Left / Right between pages)
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                val pageApps = pages.getOrElse(pageIndex) { emptyList() }
                if (pageApps.isEmpty() && homeApps.isEmpty()) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp)
                    ) {
                        Text(
                            text = "Swipe up to open App Library and add apps here",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp, vertical = 8.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val rows = pageApps.chunked(4)
                            rows.forEach { rowApps ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    rowApps.forEach { app ->
                                        Box(modifier = Modifier.weight(1f)) {
                                            AppGridItem(
                                                app = app,
                                                onClick = { onLaunchApp(app) },
                                                onLongClick = {
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    selectedAppForMenu = app
                                                }
                                            )
                                        }
                                    }
                                    repeat(4 - rowApps.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // iOS Page Indicator Dots
            if (pages.size > 1) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    repeat(pages.size) { index ->
                        val isSelected = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .size(if (isSelected) 7.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) Color.White
                                    else Color.White.copy(alpha = 0.3f)
                                )
                        )
                    }
                }
            }

            // iOS Search / Swipe-up Pill above the Dock
            Surface(
                onClick = { isAppDrawerOpen = true },
                shape = RoundedCornerShape(50),
                color = VaultDockGlass,
                border = BorderStroke(1.dp, VaultBorder),
                modifier = Modifier.padding(bottom = 10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search Apps",
                        tint = TextSecondary,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Search",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSecondary,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            // iPhone 15 Pro Frosted Glass Bottom Dock
            if (dockApps.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = VaultDockGlass,
                    border = BorderStroke(1.dp, VaultBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        dockApps.forEach { app ->
                            AppIconSquircle(
                                app = app,
                                size = 54.dp,
                                borderColor = Color(0x28FFFFFF),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(percent = 23))
                                    .combinedClickable(
                                        onClick = { onLaunchApp(app) },
                                        onLongClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            selectedAppForMenu = app
                                        }
                                    )
                            )
                        }
                    }
                }
            }

            // iOS Home Indicator Bar
            Box(
                modifier = Modifier
                    .padding(bottom = 6.dp, top = 2.dp)
                    .width(134.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.35f))
            )
        }

        // ==================== LAYER 2: SWIPE-UP APP DRAWER (APP LIBRARY) ====================
        AnimatedVisibility(
            visible = isAppDrawerOpen,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeIn(animationSpec = tween(180)),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(200)
            ) + fadeOut(animationSpec = tween(150))
        ) {
            AppDrawerOverlay(
                apps = filteredDrawerApps,
                searchQuery = searchQuery,
                onSearchQueryChange = { newValue ->
                    if (newValue.trim() == SECRET_VAULT_CODE) {
                        searchQuery = ""
                        isAppDrawerOpen = false
                        onTriggerVault()
                    } else {
                        searchQuery = newValue
                    }
                },
                onLaunchApp = { app ->
                    isAppDrawerOpen = false
                    searchQuery = ""
                    onLaunchApp(app)
                },
                onLongPressApp = { app ->
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    selectedAppForMenu = app
                },
                onClose = {
                    isAppDrawerOpen = false
                    searchQuery = ""
                }
            )
        }

        // ==================== LAYER 3: IPHONE APP QUICK ACTIONS MENU ====================
        selectedAppForMenu?.let { app ->
            val isOnHome = homePackageSet.contains(app.packageName)
            val isOnDock = dockPackageSet.contains(app.packageName)
            val homeIndex = homeApps.indexOfFirst { it.packageName == app.packageName }

            AppContextActionDialog(
                app = app,
                isOnHome = isOnHome,
                isOnDock = isOnDock,
                canMoveEarlier = isOnHome && homeIndex > 0,
                canMoveLater = isOnHome && homeIndex in 0 until homeApps.lastIndex,
                onDismiss = { selectedAppForMenu = null },
                onMoveEarlier = {
                    onMoveHomeApp(app, -1)
                    selectedAppForMenu = null
                },
                onMoveLater = {
                    onMoveHomeApp(app, 1)
                    selectedAppForMenu = null
                },
                onToggleHome = {
                    if (isOnHome) onRemoveFromHome(app) else onAddToHome(app)
                    selectedAppForMenu = null
                },
                onToggleDock = {
                    if (isOnDock) onRemoveFromDock(app) else onPinToDock(app)
                    selectedAppForMenu = null
                },
                onAppInfo = {
                    selectedAppForMenu = null
                    onOpenAppInfo(app)
                },
                onUninstall = {
                    selectedAppForMenu = null
                    onUninstallApp(app)
                }
            )
        }
    }
}

@Composable
private fun AppDrawerOverlay(
    apps: List<AppInfo>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    onLongPressApp: (AppInfo) -> Unit,
    onClose: () -> Unit
) {
    val gridState = rememberLazyGridState()
    var dragAccumulated by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF5090B10))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Drag Handle + Header (Swipe down to close)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragStart = { dragAccumulated = 0f },
                            onVerticalDrag = { _, dragAmount ->
                                dragAccumulated += dragAmount
                                if (dragAccumulated > 50f) {
                                    onClose()
                                }
                            }
                        )
                    }
                    .padding(top = 10.dp, bottom = 10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.28f))
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "App Library",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp)
                    )
                    Surface(
                        onClick = onClose,
                        shape = CircleShape,
                        color = VaultDockGlass,
                        border = BorderStroke(1.dp, VaultBorder)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close App Library",
                            tint = TextSecondary,
                            modifier = Modifier
                                .padding(6.dp)
                                .size(16.dp)
                        )
                    }
                }
            }

            // Spotlight Search Bar inside App Library (supports ##00 Vault trigger)
            LauncherSearchBar(
                query = searchQuery,
                placeholder = "Search apps...",
                accentColor = TitaniumBlue,
                onQueryChange = onSearchQueryChange,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (apps.isEmpty()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SearchOff,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "No matching apps found",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            } else {
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(4),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    items(
                        items = apps,
                        key = { it.packageName }
                    ) { app ->
                        AppGridItem(
                            app = app,
                            onClick = { onLaunchApp(app) },
                            onLongClick = { onLongPressApp(app) }
                        )
                    }
                }
            }

            // iOS Home Indicator Bar (tap to close)
            Box(
                modifier = Modifier
                    .padding(bottom = 6.dp, top = 4.dp)
                    .width(134.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.35f))
                    .clickable { onClose() }
            )
        }
    }
}

@Composable
internal fun DynamicIslandPill(
    isVaultUnlocked: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = Color.Black,
        border = BorderStroke(
            width = 1.dp,
            color = if (isVaultUnlocked) EmeraldBorder else Color(0x26FFFFFF)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (isVaultUnlocked) Icons.Rounded.Face else Icons.Rounded.Lock,
                contentDescription = "Vault Status",
                tint = if (isVaultUnlocked) EmeraldAccent else TextMuted,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isVaultUnlocked) "Vault Unlocked" else "Locked",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    color = if (isVaultUnlocked) EmeraldAccent else TextSecondary,
                    fontWeight = FontWeight.Medium
                )
            )
        }
    }
}

@Composable
internal fun LauncherSearchBar(
    query: String,
    placeholder: String,
    accentColor: Color,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = VaultDockGlass,
        border = BorderStroke(
            width = 1.dp,
            color = if (query.isNotEmpty()) accentColor.copy(alpha = 0.65f) else VaultBorder
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search",
                tint = TextSecondary,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    cursorBrush = SolidColor(accentColor),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (query.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear search",
                    tint = TextSecondary,
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .clickable { onQueryChange("") }
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun AppGridItem(
    app: AppInfo,
    isVaultItem: Boolean = false,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .then(
                if (onLongClick != null) {
                    Modifier.combinedClickable(
                        onClick = onClick,
                        onLongClick = onLongClick
                    )
                } else {
                    Modifier.clickable(onClick = onClick)
                }
            )
            .padding(vertical = 3.dp, horizontal = 2.dp)
    ) {
        AppIconSquircle(
            app = app,
            size = 58.dp,
            borderColor = if (isVaultItem) EmeraldBorder else Color(0x22FFFFFF)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = app.name,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.5.sp,
                color = TextPrimary.copy(alpha = 0.92f),
                fontWeight = FontWeight.Medium
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
internal fun AppIconSquircle(
    app: AppInfo,
    size: Dp,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(percent = 23),
        color = VaultSurfaceElevated,
        border = BorderStroke(0.75.dp, borderColor),
        modifier = modifier.size(size)
    ) {
        if (app.icon != null) {
            Image(
                bitmap = app.icon,
                contentDescription = app.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = app.name,
                    tint = EmeraldAccent,
                    modifier = Modifier.size(size * 0.5f)
                )
            }
        }
    }
}

@Composable
private fun AppContextActionDialog(
    app: AppInfo,
    isOnHome: Boolean,
    isOnDock: Boolean,
    canMoveEarlier: Boolean,
    canMoveLater: Boolean,
    onDismiss: () -> Unit,
    onMoveEarlier: () -> Unit,
    onMoveLater: () -> Unit,
    onToggleHome: () -> Unit,
    onToggleDock: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xF51C2029),
            border = BorderStroke(1.dp, VaultBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp)
                ) {
                    AppIconSquircle(
                        app = app,
                        size = 44.dp,
                        borderColor = VaultBorder
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = app.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = app.packageName,
                            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (canMoveEarlier || canMoveLater) {
                    HorizontalDivider(color = VaultBorder)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .clickable(enabled = canMoveEarlier, onClick = onMoveEarlier)
                                .padding(vertical = 14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Move Left",
                                tint = if (canMoveEarlier) TextPrimary else TextMuted.copy(alpha = 0.35f),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Move Left",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (canMoveEarlier) TextPrimary else TextMuted.copy(alpha = 0.35f),
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(24.dp)
                                .background(VaultBorder)
                        )

                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .clickable(enabled = canMoveLater, onClick = onMoveLater)
                                .padding(vertical = 14.dp)
                        ) {
                            Text(
                                text = "Move Right",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (canMoveLater) TextPrimary else TextMuted.copy(alpha = 0.35f),
                                    fontWeight = FontWeight.Medium
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Move Right",
                                tint = if (canMoveLater) TextPrimary else TextMuted.copy(alpha = 0.35f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = VaultBorder)

                ContextMenuRow(
                    label = if (isOnHome) "Remove from Home Screen" else "Add to Home Screen",
                    icon = if (isOnHome) Icons.Rounded.RemoveCircleOutline else Icons.Rounded.AddCircleOutline,
                    tint = TextPrimary,
                    onClick = onToggleHome
                )

                HorizontalDivider(color = VaultBorder)

                ContextMenuRow(
                    label = if (isOnDock) "Remove from Dock" else "Pin to Dock",
                    icon = Icons.Rounded.PushPin,
                    tint = TextPrimary,
                    onClick = onToggleDock
                )

                HorizontalDivider(color = VaultBorder)

                ContextMenuRow(
                    label = "App Info",
                    icon = Icons.Rounded.Info,
                    tint = TextSecondary,
                    onClick = onAppInfo
                )

                HorizontalDivider(color = VaultBorder)

                ContextMenuRow(
                    label = "Delete App",
                    icon = Icons.Rounded.DeleteOutline,
                    tint = Color(0xFFFB7185),
                    onClick = onUninstall
                )
            }
        }
    }
}

@Composable
private fun ContextMenuRow(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = tint,
                fontWeight = FontWeight.Medium
            )
        )
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}
