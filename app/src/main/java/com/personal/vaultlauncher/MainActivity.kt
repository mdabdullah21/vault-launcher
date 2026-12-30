package com.personal.vaultlauncher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.personal.vaultlauncher.data.AppInfo
import com.personal.vaultlauncher.data.AppRepository
import com.personal.vaultlauncher.data.HiddenAppsManager
import com.personal.vaultlauncher.data.LauncherSettings
import com.personal.vaultlauncher.data.ThemeMode
import com.personal.vaultlauncher.ui.HiddenVaultScreen
import com.personal.vaultlauncher.ui.HomeScreen
import com.personal.vaultlauncher.ui.ManageHiddenAppsScreen
import com.personal.vaultlauncher.ui.SettingsScreen
import com.personal.vaultlauncher.ui.theme.TextPrimary
import com.personal.vaultlauncher.ui.theme.VaultBackground
import com.personal.vaultlauncher.ui.theme.VaultLauncherTheme
import com.personal.vaultlauncher.ui.theme.VaultSurfaceElevated
import com.personal.vaultlauncher.utils.BiometricHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class LauncherScreen {
    HOME,
    SETTINGS,
    VAULT,
    MANAGE_APPS
}

class MainActivity : FragmentActivity() {

    private lateinit var hiddenAppsManager: HiddenAppsManager
    private var homeIntentTrigger by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        hiddenAppsManager = HiddenAppsManager(applicationContext)

        setContent {
            var settings by remember { mutableStateOf(hiddenAppsManager.getSettings()) }
            VaultLauncherTheme(themeMode = settings.themeMode) {
                VaultLauncherApp(
                    activity = this,
                    hiddenAppsManager = hiddenAppsManager,
                    settings = settings,
                    onUpdateSettings = { updated ->
                        settings = hiddenAppsManager.saveSettings(updated)
                    },
                    homeIntentTrigger = homeIntentTrigger
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME)) {
            homeIntentTrigger++
        }
    }
}

@Composable
private fun VaultLauncherApp(
    activity: FragmentActivity,
    hiddenAppsManager: HiddenAppsManager,
    settings: LauncherSettings,
    onUpdateSettings: (LauncherSettings) -> Unit,
    homeIntentTrigger: Int
) {
    var currentScreen by remember { mutableStateOf(LauncherScreen.HOME) }
    var allApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var hiddenPackages by remember { mutableStateOf(hiddenAppsManager.getHiddenApps()) }
    var homePackageOrder by remember { mutableStateOf(hiddenAppsManager.getHomePackages()) }
    var dockPackageOrder by remember { mutableStateOf(hiddenAppsManager.getDockPackages()) }
    var isDefaultHome by remember { mutableStateOf(isDefaultLauncher(activity)) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val success = withContext(Dispatchers.IO) {
                    try {
                        activity.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(hiddenAppsManager.exportBackupJson().toByteArray(Charsets.UTF_8))
                        }
                        true
                    } catch (_: Throwable) {
                        false
                    }
                }
                snackbarHostState.showSnackbar(
                    if (success) "Backup exported successfully" else "Failed to export backup"
                )
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val success = withContext(Dispatchers.IO) {
                    try {
                        val content = activity.contentResolver.openInputStream(uri)
                            ?.bufferedReader(Charsets.UTF_8)
                            ?.use { it.readText() }
                        content != null && hiddenAppsManager.importBackupJson(content)
                    } catch (_: Throwable) {
                        false
                    }
                }
                if (success) {
                    hiddenPackages = hiddenAppsManager.getHiddenApps()
                    homePackageOrder = hiddenAppsManager.getHomePackages()
                    dockPackageOrder = hiddenAppsManager.getDockPackages()
                    onUpdateSettings(hiddenAppsManager.getSettings())
                    snackbarHostState.showSnackbar("Backup restored successfully")
                } else {
                    snackbarHostState.showSnackbar("Invalid backup file")
                }
            }
        }
    }

    fun refreshInstalledApps() {
        coroutineScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                AppRepository.loadInstalledApps(activity.applicationContext)
            }
            allApps = loaded

            if (loaded.isNotEmpty()) {
                if (dockPackageOrder == null) {
                    val defaultDock = selectDefaultDockPackages(loaded)
                    dockPackageOrder = hiddenAppsManager.saveDockPackages(defaultDock)
                }
                if (homePackageOrder == null) {
                    val dockSet = (dockPackageOrder ?: emptyList()).toSet()
                    val defaultHome = loaded
                        .filterNot { dockSet.contains(it.packageName) }
                        .take(12)
                        .map { it.packageName }
                    homePackageOrder = hiddenAppsManager.saveHomePackages(defaultHome)
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        refreshInstalledApps()
    }

    LaunchedEffect(homeIntentTrigger) {
        if (homeIntentTrigger > 0 && currentScreen != LauncherScreen.HOME) {
            currentScreen = LauncherScreen.HOME
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    refreshInstalledApps()
                    hiddenPackages = hiddenAppsManager.getHiddenApps()
                    isDefaultHome = isDefaultLauncher(activity)
                }
                Lifecycle.Event.ON_STOP -> {
                    if (currentScreen == LauncherScreen.VAULT || currentScreen == LauncherScreen.MANAGE_APPS) {
                        currentScreen = LauncherScreen.HOME
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val effectiveHidden = remember(hiddenPackages, settings.vaultEnabled) {
        if (settings.vaultEnabled) hiddenPackages else emptySet()
    }

    val visibleApps = remember(allApps, effectiveHidden) {
        allApps.filterNot { effectiveHidden.contains(it.packageName) }
    }

    val visibleByPackage = remember(visibleApps) {
        visibleApps.associateBy { it.packageName }
    }

    val dockApps = remember(visibleByPackage, dockPackageOrder) {
        (dockPackageOrder ?: emptyList()).mapNotNull { visibleByPackage[it] }
    }

    val homeApps = remember(visibleByPackage, homePackageOrder) {
        (homePackageOrder ?: emptyList()).mapNotNull { visibleByPackage[it] }
    }

    val hiddenApps = remember(allApps, hiddenPackages) {
        allApps.filter { hiddenPackages.contains(it.packageName) }
    }

    fun launchApp(app: AppInfo) {
        val intent = app.launchIntent
        if (intent == null) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Unable to launch ${app.name}")
            }
            return
        }
        try {
            activity.startActivity(intent)
        } catch (_: Throwable) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Failed to open ${app.name}")
            }
        }
    }

    fun openDefaultHomeSettings() {
        try {
            activity.startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
        } catch (_: Throwable) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Open Settings > Apps > Default apps > Home app")
            }
        }
    }

    fun uninstallApp(app: AppInfo) {
        try {
            val uninstallIntent = Intent(
                Intent.ACTION_DELETE,
                Uri.parse("package:${app.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            activity.startActivity(uninstallIntent)
        } catch (_: Throwable) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Cannot uninstall ${app.name}")
            }
        }
    }

    fun openAppInfo(app: AppInfo) {
        try {
            val infoIntent = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${app.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            activity.startActivity(infoIntent)
        } catch (_: Throwable) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Cannot open App Info for ${app.name}")
            }
        }
    }

    fun addToHome(app: AppInfo) {
        val current = homePackageOrder ?: emptyList()
        if (!current.contains(app.packageName)) {
            homePackageOrder = hiddenAppsManager.saveHomePackages(current + app.packageName)
        }
    }

    fun removeFromHome(app: AppInfo) {
        val current = homePackageOrder ?: emptyList()
        homePackageOrder = hiddenAppsManager.saveHomePackages(current.filterNot { it == app.packageName })
    }

    fun moveHomeApp(app: AppInfo, delta: Int) {
        val current = (homePackageOrder ?: emptyList()).toMutableList()
        val index = current.indexOf(app.packageName)
        if (index == -1) return
        val targetIndex = (index + delta).coerceIn(0, current.lastIndex)
        if (index != targetIndex) {
            current.removeAt(index)
            current.add(targetIndex, app.packageName)
            homePackageOrder = hiddenAppsManager.saveHomePackages(current)
        }
    }

    fun reorderHomeApps(fromPackage: String, toPackage: String) {
        val current = (homePackageOrder ?: emptyList()).toMutableList()
        val fromIndex = current.indexOf(fromPackage)
        val toIndex = current.indexOf(toPackage)
        if (fromIndex == -1 || toIndex == -1 || fromIndex == toIndex) return
        val item = current.removeAt(fromIndex)
        current.add(toIndex, item)
        homePackageOrder = hiddenAppsManager.saveHomePackages(current)
    }

    fun pinToDock(app: AppInfo) {
        val current = (dockPackageOrder ?: emptyList()).toMutableList()
        if (current.contains(app.packageName)) return
        if (current.size >= HiddenAppsManager.MAX_DOCK_APPS) {
            current.removeAt(current.lastIndex)
        }
        current.add(app.packageName)
        dockPackageOrder = hiddenAppsManager.saveDockPackages(current)
    }

    fun removeFromDock(app: AppInfo) {
        val current = dockPackageOrder ?: emptyList()
        dockPackageOrder = hiddenAppsManager.saveDockPackages(current.filterNot { it == app.packageName })
    }

    fun triggerVaultAuthentication() {
        if (!settings.vaultEnabled) return
        BiometricHelper.authenticate(
            activity = activity,
            onSuccess = {
                currentScreen = LauncherScreen.VAULT
            },
            onError = { errorMessage ->
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(errorMessage)
                }
            }
        )
    }

    val scaffoldColor = when (settings.themeMode) {
        ThemeMode.WALLPAPER, ThemeMode.MATERIAL_YOU -> androidx.compose.ui.graphics.Color.Transparent
        ThemeMode.OLED_BLACK -> androidx.compose.ui.graphics.Color.Black
        ThemeMode.TITANIUM -> VaultBackground
    }

    Scaffold(
        containerColor = scaffoldColor,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp)
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = VaultSurfaceElevated,
                    contentColor = TextPrimary
                )
            }
        }
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(200)) + scaleIn(
                        initialScale = 0.98f,
                        animationSpec = tween(200)
                    )) togetherWith fadeOut(animationSpec = tween(160))
                },
                label = "LauncherScreenTransition"
            ) { screen ->
                when (screen) {
                    LauncherScreen.HOME -> {
                        HomeScreen(
                            homeApps = homeApps,
                            dockApps = dockApps,
                            allVisibleApps = visibleApps,
                            settings = settings,
                            isDefaultLauncher = isDefaultHome,
                            onOpenDefaultHomeSettings = ::openDefaultHomeSettings,
                            onOpenSettings = { currentScreen = LauncherScreen.SETTINGS },
                            onDismissOnboarding = {
                                onUpdateSettings(settings.copy(hasSeenOnboarding = true))
                            },
                            onLaunchApp = ::launchApp,
                            onAddToHome = ::addToHome,
                            onRemoveFromHome = ::removeFromHome,
                            onMoveHomeApp = ::moveHomeApp,
                            onReorderHomeApps = ::reorderHomeApps,
                            onPinToDock = ::pinToDock,
                            onRemoveFromDock = ::removeFromDock,
                            onUninstallApp = ::uninstallApp,
                            onOpenAppInfo = ::openAppInfo,
                            onTriggerVault = ::triggerVaultAuthentication
                        )
                    }
                    LauncherScreen.SETTINGS -> {
                        SettingsScreen(
                            settings = settings,
                            isDefaultLauncher = isDefaultHome,
                            onUpdateSettings = onUpdateSettings,
                            onOpenDefaultHomeSettings = ::openDefaultHomeSettings,
                            onExportBackup = {
                                exportBackupLauncher.launch("vault_launcher_backup.json")
                            },
                            onImportBackup = {
                                importBackupLauncher.launch(arrayOf("application/json", "text/plain"))
                            },
                            onBack = { currentScreen = LauncherScreen.HOME }
                        )
                    }
                    LauncherScreen.VAULT -> {
                        HiddenVaultScreen(
                            hiddenApps = hiddenApps,
                            onLaunchApp = ::launchApp,
                            onManageApps = { currentScreen = LauncherScreen.MANAGE_APPS },
                            onLockVault = { currentScreen = LauncherScreen.HOME }
                        )
                    }
                    LauncherScreen.MANAGE_APPS -> {
                        ManageHiddenAppsScreen(
                            allApps = allApps,
                            hiddenPackages = hiddenPackages,
                            onToggleAppHidden = { packageName, isHidden ->
                                hiddenPackages = hiddenAppsManager.setAppHidden(packageName, isHidden)
                            },
                            onBackToVault = { currentScreen = LauncherScreen.VAULT }
                        )
                    }
                }
            }
        }
    }
}

private fun selectDefaultDockPackages(apps: List<AppInfo>): List<String> {
    if (apps.isEmpty()) return emptyList()

    val categoryBuckets = listOf(
        listOf("dialer", "phone"),
        listOf("messaging", "messages", "mms"),
        listOf("chrome", "browser"),
        listOf("camera")
    )

    val picked = ArrayList<String>(4)
    val used = HashSet<String>()

    for (keywords in categoryBuckets) {
        val match = apps.firstOrNull { app ->
            !used.contains(app.packageName) &&
                keywords.any { kw ->
                    app.packageName.contains(kw, ignoreCase = true) ||
                        app.name.contains(kw, ignoreCase = true)
                }
        }
        if (match != null && used.add(match.packageName)) {
            picked.add(match.packageName)
        }
    }

    for (app in apps) {
        if (picked.size >= 4) break
        if (used.add(app.packageName)) {
            picked.add(app.packageName)
        }
    }

    return picked
}

private fun isDefaultLauncher(context: Context): Boolean {
    val intent = Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_HOME)
    }
    val resolveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        context.packageManager.resolveActivity(
            intent,
            PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
        )
    } else {
        @Suppress("DEPRECATION")
        context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
    }
    return resolveInfo?.activityInfo?.packageName == context.packageName
}
