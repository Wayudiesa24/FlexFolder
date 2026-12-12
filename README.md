# FlexFolder

A local-first native Android home-screen folder widget inspired by ColorOS and OxygenOS. No launcher replacement, root, network permission, advertising, or account. Java, Android SDK, no third-party runtime dependencies.

## v0.1.0 — source prototype

Independent resizable folders, direct app launching, five styles, optional labels, conventional icon pack support, and local settings. Add widgets from your launcher's widget picker or from the app when pinning is supported.

## Build

GitHub Actions builds the debug APK using Java 17, Android SDK 35 and Gradle 8.9. Open Actions → Build FlexFolder APK, then download the FlexFolder-APK artifact after a successful run. Extract and install app-debug.apk. Minimum Android 8.0 (API 26).

## Limitations

Widgets are not native launcher folders; resizing and padding depend on the launcher. Glass is simulated transparency, not wallpaper blur. Mixed-size icons, drag reordering, smart folders and backup are future work. Real-device compatibility remains to be tested.
