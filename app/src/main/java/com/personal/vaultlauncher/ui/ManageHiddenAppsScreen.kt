package com.personal.vaultlauncher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personal.vaultlauncher.data.AppInfo
import com.personal.vaultlauncher.ui.theme.EmeraldAccent
import com.personal.vaultlauncher.ui.theme.EmeraldBorder
import com.personal.vaultlauncher.ui.theme.TextMuted
import com.personal.vaultlauncher.ui.theme.TextPrimary
import com.personal.vaultlauncher.ui.theme.TextSecondary
import com.personal.vaultlauncher.ui.theme.VaultBackground
import com.personal.vaultlauncher.ui.theme.VaultBorder
import com.personal.vaultlauncher.ui.theme.VaultSurface
import com.personal.vaultlauncher.ui.theme.VaultSurfaceElevated

@Composable
fun ManageHiddenAppsScreen(
    allApps: List<AppInfo>,
    hiddenPackages: Set<String>,
    onToggleAppHidden: (String, Boolean) -> Unit,
    onBackToVault: () -> Unit
) {
    BackHandler(enabled = true) {
        onBackToVault()
    }

    var searchQuery by remember { mutableStateOf("") }

    val filteredApps = remember(allApps, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            allApps
        } else {
            allApps.filter {
                it.name.contains(q, ignoreCase = true) ||
                    it.packageName.contains(q, ignoreCase = true)
            }
        }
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
            IconButton(onClick = onBackToVault) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to Vault",
                    tint = TextPrimary
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column {
                Text(
                    text = "Manage Apps",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp)
                )
                Text(
                    text = "Switch ON to hide inside Vault",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
            }
        }

        HorizontalDivider(color = VaultBorder)

        Spacer(modifier = Modifier.height(12.dp))

        // Search Bar
        LauncherSearchBar(
            query = searchQuery,
            placeholder = "Filter installed apps...",
            accentColor = EmeraldAccent,
            onQueryChange = { searchQuery = it },
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Scrollable list of ALL installed launchable apps
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(
                items = filteredApps,
                key = { it.packageName }
            ) { app ->
                val isHidden = hiddenPackages.contains(app.packageName)
                ManageAppRow(
                    app = app,
                    isHidden = isHidden,
                    onCheckedChange = { checked ->
                        onToggleAppHidden(app.packageName, checked)
                    }
                )
            }
        }

        // iOS Home Indicator Bar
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
private fun ManageAppRow(
    app: AppInfo,
    isHidden: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        onClick = { onCheckedChange(!isHidden) },
        shape = RoundedCornerShape(18.dp),
        color = VaultSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isHidden) EmeraldBorder else VaultBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIconSquircle(
                app = app,
                size = 44.dp,
                borderColor = if (isHidden) EmeraldBorder else VaultBorder
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.name,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (isHidden) EmeraldAccent else TextMuted
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Switch(
                checked = isHidden,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = EmeraldAccent,
                    checkedBorderColor = EmeraldAccent,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = VaultSurfaceElevated,
                    uncheckedBorderColor = VaultBorder
                )
            )
        }
    }
}
