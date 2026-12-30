package com.personal.vaultlauncher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personal.vaultlauncher.data.IconShape
import com.personal.vaultlauncher.data.LauncherSettings
import com.personal.vaultlauncher.data.ThemeMode
import com.personal.vaultlauncher.ui.theme.EmeraldAccent
import com.personal.vaultlauncher.ui.theme.EmeraldBorder
import com.personal.vaultlauncher.ui.theme.TextMuted
import com.personal.vaultlauncher.ui.theme.TextPrimary
import com.personal.vaultlauncher.ui.theme.TextSecondary
import com.personal.vaultlauncher.ui.theme.TitaniumBlue
import com.personal.vaultlauncher.ui.theme.VaultBackground
import com.personal.vaultlauncher.ui.theme.VaultBorder
import com.personal.vaultlauncher.ui.theme.VaultSurface
import com.personal.vaultlauncher.ui.theme.VaultSurfaceElevated

@Composable
fun SettingsScreen(
    settings: LauncherSettings,
    isDefaultLauncher: Boolean,
    onUpdateSettings: (LauncherSettings) -> Unit,
    onOpenDefaultHomeSettings: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(enabled = true) {
        onBack()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VaultBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column {
                Text(
                    text = "Launcher Settings",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp)
                )
                Text(
                    text = "Customize appearance, layout, and privacy",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
            }
        }

        HorizontalDivider(color = VaultBorder)

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            // 1. Appearance / Theme Mode
            item {
                SectionHeader("Appearance & Wallpaper")
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = VaultSurface,
                    border = BorderStroke(1.dp, VaultBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        ThemeMode.entries.forEachIndexed { index, mode ->
                            val selected = settings.themeMode == mode
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onUpdateSettings(settings.copy(themeMode = mode))
                                    }
                                    .padding(horizontal = 16.dp, vertical = 13.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Medium,
                                            color = if (selected) TitaniumBlue else TextPrimary
                                        )
                                    )
                                    Text(
                                        text = mode.description,
                                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = TitaniumBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            if (index < ThemeMode.entries.lastIndex) {
                                HorizontalDivider(color = VaultBorder)
                            }
                        }

                        if (settings.themeMode == ThemeMode.WALLPAPER || settings.themeMode == ThemeMode.MATERIAL_YOU) {
                            HorizontalDivider(color = VaultBorder)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Wallpaper Dimming",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Medium
                                        )
                                    )
                                    Text(
                                        text = "${(settings.wallpaperDimAlpha * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelSmall.copy(color = TitaniumBlue)
                                    )
                                }
                                Slider(
                                    value = settings.wallpaperDimAlpha,
                                    onValueChange = {
                                        onUpdateSettings(settings.copy(wallpaperDimAlpha = it))
                                    },
                                    valueRange = 0.1f..0.85f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = TitaniumBlue,
                                        activeTrackColor = TitaniumBlue
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // 2. Grid & Icon Shape
            item {
                SectionHeader("Home Grid & Icons")
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = VaultSurface,
                    border = BorderStroke(1.dp, VaultBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        // Grid Columns Selector
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Grid Columns",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(4, 5).forEach { cols ->
                                    val selected = settings.gridColumns == cols
                                    Surface(
                                        onClick = { onUpdateSettings(settings.copy(gridColumns = cols)) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) TitaniumBlue else VaultSurfaceElevated,
                                        border = BorderStroke(1.dp, if (selected) TitaniumBlue else VaultBorder)
                                    ) {
                                        Text(
                                            text = "${cols}×3",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (selected) Color.White else TextSecondary,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = VaultBorder)

                        // Icon Shape Selector
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Text(
                                text = "Icon Shape",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                IconShape.entries.forEach { shape ->
                                    val selected = settings.iconShape == shape
                                    Surface(
                                        onClick = { onUpdateSettings(settings.copy(iconShape = shape)) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) TitaniumBlue else VaultSurfaceElevated,
                                        border = BorderStroke(1.dp, if (selected) TitaniumBlue else VaultBorder),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = shape.label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (selected) Color.White else TextSecondary,
                                                fontWeight = FontWeight.Medium
                                            ),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp)
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = VaultBorder)

                        // Show App Labels Toggle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onUpdateSettings(settings.copy(showAppLabels = !settings.showAppLabels))
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Show App Labels",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                                )
                                Text(
                                    text = "Hide labels on Home Screen for a minimalist look",
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                                )
                            }
                            Switch(
                                checked = settings.showAppLabels,
                                onCheckedChange = {
                                    onUpdateSettings(settings.copy(showAppLabels = it))
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = TitaniumBlue
                                )
                            )
                        }
                    }
                }
            }

            // 3. Hidden Vault Privacy Toggle
            item {
                SectionHeader("Privacy & Hidden Vault")
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = VaultSurface,
                    border = BorderStroke(1.dp, if (settings.vaultEnabled) EmeraldBorder else VaultBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onUpdateSettings(settings.copy(vaultEnabled = !settings.vaultEnabled))
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = if (settings.vaultEnabled) EmeraldAccent else TextMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Enable Hidden Vault",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                                    )
                                    Text(
                                        text = if (settings.vaultEnabled) {
                                            "Long-press Clock or type ##00 in Search to unlock"
                                        } else {
                                            "Disabled — works purely as a clean daily launcher"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                                    )
                                }
                            }
                            Switch(
                                checked = settings.vaultEnabled,
                                onCheckedChange = {
                                    onUpdateSettings(settings.copy(vaultEnabled = it))
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = EmeraldAccent
                                )
                            )
                        }
                    }
                }
            }

            // 4. System & Backup
            item {
                SectionHeader("System & Backup")
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = VaultSurface,
                    border = BorderStroke(1.dp, VaultBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        SettingsActionRow(
                            title = if (isDefaultLauncher) "Default Home App (Active)" else "Set as Default Home App",
                            subtitle = if (isDefaultLauncher) "Vault Launcher is your active Home Screen" else "Tap to select Vault Launcher as Default Home",
                            icon = Icons.Rounded.Home,
                            iconTint = if (isDefaultLauncher) EmeraldAccent else TitaniumBlue,
                            onClick = onOpenDefaultHomeSettings
                        )
                        HorizontalDivider(color = VaultBorder)
                        SettingsActionRow(
                            title = "Export Backup (JSON)",
                            subtitle = "Save your Home layout, Dock, and settings to a file",
                            icon = Icons.Rounded.Upload,
                            iconTint = TextSecondary,
                            onClick = onExportBackup
                        )
                        HorizontalDivider(color = VaultBorder)
                        SettingsActionRow(
                            title = "Restore Backup (JSON)",
                            subtitle = "Load a previously saved layout & settings file",
                            icon = Icons.Rounded.Download,
                            iconTint = TextSecondary,
                            onClick = onImportBackup
                        )
                    }
                }
            }

            // 5. Play Store Privacy & About
            item {
                SectionHeader("About & Privacy")
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = VaultSurface,
                    border = BorderStroke(1.dp, VaultBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = EmeraldAccent,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "100% Offline & Private",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = "No internet permission, no ads, no analytics. All preferences and hidden lists stay strictly on your device.",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                            )
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(bottom = 6.dp, top = 4.dp)
                .width(134.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.35f))
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall.copy(
            color = TextSecondary,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.5.sp
        ),
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingsActionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = iconTint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
            )
        }
    }
}
