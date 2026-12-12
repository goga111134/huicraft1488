# BlockLauncher Mobile — starter project

Android Studio project, Kotlin + Jetpack Compose.

## Included in this first prototype
- Custom dark/emerald launcher UI.
- Java / Bedrock edition selector.
- Live Java version catalog from Mojang's public version manifest (includes release, snapshot, old_beta and old_alpha entries when present in the manifest).
- Bedrock button opens the installed official Minecraft app; if it is not installed, it opens its Google Play listing.

## Not implemented yet
This is an initial UI/catalog prototype, **not yet a fully working Minecraft launcher**.
- Java installation, libraries/assets download, runtime management and game process launch are not wired up.
- Microsoft account authentication is not implemented.
- Forge/Fabric and mod management are not implemented.
- Bedrock version selection/install is not exposed by the public Java manifest. Bedrock is launched through the official app; this app does not download or modify paid game files.

## Build
1. Install Android Studio (current stable) and Android SDK 35.
2. Open this folder in Android Studio.
3. Let Gradle sync.
4. Run the `app` configuration on an Android 8.0+ device or emulator.

The first Gradle sync needs internet access. Use a Java 17 JDK for Android Gradle Plugin 8.7.x.

## Next engineering milestones
1. Add Microsoft OAuth using the supported Xbox/Minecraft account flow.
2. Integrate an Android-compatible Java runtime and game launcher engine (review the relevant project's license and integration requirements).
3. Implement safe version installation from Mojang metadata, including assets/libraries and checksums.
4. Add explicit Bedrock hand-off and installed-app detection.
5. Add storage management, logs, crash reporting and device-specific graphics/input settings.

Respect Minecraft's EULA, Microsoft account requirements, platform terms and all third-party licenses.


## Build an APK automatically with GitHub Actions
1. Upload this project folder to a new GitHub repository.
2. Open the repository's **Actions** tab.
3. Run **Build Android APK** (or push to `main`).
4. Open the completed workflow run and download the `BlockLauncherMobile-debug` artifact.
5. Extract the artifact and install `app-debug.apk` on your Android phone. You may need to allow installs from your file manager/browser.

This produces a debug APK for testing, not a Play Store release-signed APK.


## UI refresh v0.2.0
The home screen now follows the custom dark/emerald BlockLauncher concept with Java/Bedrock selection, prominent Play action, popular version shortcuts, version catalog and settings navigation. It remains a UI/catalog prototype; Java game execution and Microsoft sign-in are not implemented.
