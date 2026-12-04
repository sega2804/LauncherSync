# Implementation Plan - Use Custom Provided Icons and Splash Screen Assets

Replace programmatic/XML-generated launcher icons and splash screen placeholders with the exact provided source images (square rounded icon for standard app icon, circular icon for round app icon, and appropriate icon for the splash screen), without using XML lookalikes.

## User Review Required

> [!IMPORTANT]
> The user provided two exact image assets:
> 1. Square icon with rounded corners (for standard launcher icon and splash screen).
> 2. Circular icon (for round launcher icon).
> These will be downloaded and placed directly into mipmap and drawable resources.

## Proposed Changes

### App Icons and Mipmaps
- Download and convert/save the provided square icon (Image 1) into app launcher mipmap densities (`hdpi`, `mdpi`, `xhdpi`, `xxhdpi`, `xxxhdpi`) for `ic_launcher`.
- Download and convert/save the provided circular icon (Image 2) into app round launcher mipmap densities (`hdpi`, `mdpi`, `xhdpi`, `xxhdpi`, `xxxhdpi`) for `ic_launcher_round`.
- Update mipmap xml wrappers (`ic_launcher.xml`, `ic_launcher_round.xml`) or reference the raster assets directly to ensure exact rendering without XML vector approximations.

### Splash Screen
- Save the icon asset to `res/drawable/app_icon_splash.png` (or equivalent).
- Update [SplashActivity.kt](file:///C:/Users/EDEHO LAPTOP/AndroidStudioProjects/Sync2appLauncher/app/src/main/java/com/crypticsamsara/cloudapplauncher/SplashActivity.kt) to display the image asset instead of the emoji `☁️`.

## Verification Plan

### Automated Tests
- Run `app:assembleDebug` via Gradle to ensure successful compilation and packaging.

### Manual Verification
- Deploy to emulator / device and verify:
  1. Splash screen displays the correct icon image.
  2. App launcher icons (square/rounded and round) render the exact provided images.
