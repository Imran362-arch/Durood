# Durood – درود شریف (Android WebView + native audio)

This project packages your supplied MP3 as an Android APK and includes:
- Local WebView settings and play/stop buttons
- Phone-unlock playback preference
- Optional app-switch playback through Android Accessibility Service
- Foreground media playback notification with Stop action
- GitHub Actions workflow to build a debug APK

## Build using GitHub Actions
1. Create a new GitHub repository and upload/push the contents of this folder to its `main` branch.
2. Open **Actions** → **Build Durood APK** → **Run workflow** (or push a commit).
3. Open the completed workflow run → **Artifacts** → download `Durood-debug-apk`.
4. Extract the APK and install it on your Android phone.

## First-time setup on phone
- Open Durood and allow notifications if Android asks.
- In the app, tap **Enable app detection** and enable Durood in Android Accessibility settings.
- Keep the automatic options enabled as desired.

## Notes
- App-switch listening is optional and uses Android Accessibility events; the service is configured not to retrieve window content.
- Android/OEM battery restrictions can delay or prevent background starts. Allow background activity/autostart for Durood if your phone offers those settings.
- A 25-second cooldown prevents the recording restarting continuously as you rapidly switch apps.
- This is a debug APK build, not a Play Store release-signed APK.
