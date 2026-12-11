# Carrom Aim Pro (Android starter project)

This is a Kotlin Android Studio starter project for a floating **practice aiming guide**.

## Current prototype
- Requests Android screen-capture consent.
- Starts a MediaProjection foreground service with a visible notification.
- Displays a draggable floating panel over other apps.
- Lets the user mark the striker center and a target point, then draws an aim line and angle.

## Important limitation
This first build is a manual calibration prototype. It does **not yet automatically detect or continuously track the striker**. Reliable live tracking requires board/coin detection, frame acquisition via `ImageReader` from the MediaProjection session, perspective calibration, and testing against the actual device's resolution, scaling, lighting, and board themes. Do not treat the current line as an automatically verified shot path.

## Build
1. Open this folder in Android Studio (Ladybug or newer recommended).
2. Let Gradle sync.
3. Build > Build Bundle(s) / APK(s) > Build APK(s).
4. Install the debug APK on Android 15/16.
5. Grant "Display over other apps" permission.
6. Tap Start Floating Aim Panel and approve Android's screen-capture prompt.

## Use
1. Open Carrom Pool yourself.
2. Return to Carrom Aim Pro and start the floating panel.
3. Tap SET STRIKER POINT and tap the striker center.
4. Tap SET TARGET POINT and tap the target point.
5. The overlay draws a straight practice guide. Drag the panel by its header area.

## Notes
- Android may stop screen capture when the user ends the capture session.
- Android 13+ notification permission may be requested by the OS depending on device settings.
- This prototype intentionally does not inject taps, control the game, read game memory, or modify game/server state.
