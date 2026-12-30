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
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import com.personal.vaultlauncher.ui.HiddenVaultScreen
import com.personal.vaultlauncher.ui.HomeScreen
import com.personal.vaultlauncher.ui.ManageHiddenAppsScreen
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
            VaultLauncherTheme {
                VaultLauncherApp(
                    activity = this,
                    hiddenAppsManager = hiddenAppsManager,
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
    homeIntentTrigger: Int
) {
    var currentScreen by remember { mutableStateOf(LauncherScreen.HOME) }
    var allApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var hiddenPackages by remember { mutableStateOf(hiddenAppsManager.getHiddenApps()) }
    var isDefaultHome by remember { mutableStateOf(isDefaultLauncher(activity)) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    fun refreshInstalledApps() {
        coroutineScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                AppRepository.loadInstalledApps(activity.applicationContext)
            }
            allApps = loaded
        }
    }

    LaunchedEffect(Unit) {
        refreshInstalledApps()
    }

    // Pressing the system Home button while inside Vault/Manage immediately locks and returns Home
    LaunchedEffect(homeIntentTrigger) {
        if (homeIntentTrigger > 0 && currentScreen != LauncherScreen.HOME) {
            currentScreen = LauncherScreen.HOME
        }
    }

    // Refresh app list on resume and auto-lock the Vault when leaving the launcher
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    refreshInstalledApps()
                    hiddenPackages = hiddenAppsManager.getHiddenApps()
                    isDefaultHome = isDefaultLauncher(activity)
                }
                Lifecycle.Event.ON_STOP -> {
                    if (currentScreen != LauncherScreen.HOME) {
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

    val visibleApps = remember(allApps, hiddenPackages) {
        allApps.filterNot { hiddenPackages.contains(it.packageName) }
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

    fun triggerVaultAuthentication() {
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

    Scaffold(
        containerColor = VaultBackground,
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
                    (fadeIn(animationSpec = tween(220)) + scaleIn(
                        initialScale = 0.97f,
                        animationSpec = tween(220)
                    )) togetherWith fadeOut(animationSpec = tween(180))
                },
                label = "LauncherScreenTransition"
            ) { screen ->
                when (screen) {
                    LauncherScreen.HOME -> {
                        HomeScreen(
                            visibleApps = visibleApps,
                            isDefaultLauncher = isDefaultHome,
                            onOpenDefaultHomeSettings = ::openDefaultHomeSettings,
                            onLaunchApp = ::launchApp,
                            onUninstallApp = ::uninstallApp,
                            onOpenAppInfo = ::openAppInfo,
                            onTriggerVault = ::triggerVaultAuthentication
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
