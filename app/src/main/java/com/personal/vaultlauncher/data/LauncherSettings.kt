package com.personal.vaultlauncher.data

enum class ThemeMode(val label: String, val description: String) {
    WALLPAPER("System Wallpaper", "Uses your live phone wallpaper with subtle dark glass"),
    TITANIUM("Titanium Dark", "iPhone 15 Pro dark titanium mesh gradient"),
    OLED_BLACK("Pure OLED Black", "True #000000 background for maximum battery life"),
    MATERIAL_YOU("Material You", "Adapts accent colors to your device wallpaper (Android 12+)")
}

enum class IconShape(val label: String, val cornerPercent: Int) {
    SQUIRCLE("iOS Squircle", 23),
    ROUNDED("Soft Rounded", 16),
    CIRCLE("Circle", 50)
}

data class LauncherSettings(
    val themeMode: ThemeMode = ThemeMode.WALLPAPER,
    val iconShape: IconShape = IconShape.SQUIRCLE,
    val gridColumns: Int = 4,
    val showAppLabels: Boolean = true,
    val wallpaperDimAlpha: Float = 0.42f,
    val vaultEnabled: Boolean = true,
    val hasSeenOnboarding: Boolean = false
)
