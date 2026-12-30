package com.personal.vaultlauncher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    visibleApps: List<AppInfo>,
    isDefaultLauncher: Boolean,
    onOpenDefaultHomeSettings: () -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    onTriggerVault: () -> Unit
) {
    // Disable hardware/gesture back button on the Home Screen so it acts like a real launcher.
    BackHandler(enabled = true) {}

    var searchQuery by remember { mutableStateOf("") }
    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val haptics = LocalHapticFeedback.current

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

    val filteredApps = remember(visibleApps, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) visibleApps
        else visibleApps.filter { it.name.contains(q, ignoreCase = true) }
    }

    val dockApps = remember(visibleApps) {
        selectDockApps(visibleApps)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        TitaniumGlowTop.copy(alpha = 0.45f),
                        TitaniumGlowMid.copy(alpha = 0.35f),
                        VaultBackground
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // iPhone 15 Pro Dynamic Island Pill (Tap or Long-press to unlock Vault)
            DynamicIslandPill(
                isVaultUnlocked = false,
                onClick = onTriggerVault
            )

            // iOS Lock/Home Clock Header (Long-press triggers Hidden Vault)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp, bottom = 12.dp)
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
                        .padding(bottom = 10.dp)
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

            // iOS Spotlight Search Pill (Type ##00 to unlock Hidden Vault)
            LauncherSearchBar(
                query = searchQuery,
                placeholder = "Search",
                accentColor = TitaniumBlue,
                onQueryChange = { newValue ->
                    if (newValue.trim() == SECRET_VAULT_CODE) {
                        searchQuery = ""
                        onTriggerVault()
                    } else {
                        searchQuery = newValue
                    }
                },
                modifier = Modifier.padding(horizontal = 22.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 4-Column iOS App Icon Grid
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (filteredApps.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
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
                            text = if (searchQuery.isBlank()) "No apps available" else "No Results",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = filteredApps,
                            key = { it.packageName }
                        ) { app ->
                            AppGridItem(
                                app = app,
                                onClick = { onLaunchApp(app) }
                            )
                        }
                    }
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
                        .padding(top = 6.dp, bottom = 8.dp)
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
                                    .clickable { onLaunchApp(app) }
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
                text = if (isVaultUnlocked) "Vault Unlocked" else "iPhone 15 Pro",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    color = if (isVaultUnlocked) EmeraldAccent else TextSecondary,
                    fontWeight = FontWeight.Medium
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            // Subtle front-camera lens dot inside Dynamic Island
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF121826))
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

@Composable
internal fun AppGridItem(
    app: AppInfo,
    isVaultItem: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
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

private fun selectDockApps(visibleApps: List<AppInfo>): List<AppInfo> {
    if (visibleApps.isEmpty()) return emptyList()

    val preferredKeywords = listOf("dialer", "phone", "messaging", "messages", "chrome", "browser", "camera")
    val picked = ArrayList<AppInfo>(4)
    val usedPackages = HashSet<String>()

    for (keyword in preferredKeywords) {
        if (picked.size >= 4) break
        val match = visibleApps.firstOrNull { app ->
            !usedPackages.contains(app.packageName) &&
                (app.packageName.contains(keyword, ignoreCase = true) ||
                    app.name.contains(keyword, ignoreCase = true))
        }
        if (match != null) {
            picked.add(match)
            usedPackages.add(match.packageName)
        }
    }

    for (app in visibleApps) {
        if (picked.size >= 4) break
        if (usedPackages.add(app.packageName)) {
            picked.add(app)
        }
    }

    return picked
}
