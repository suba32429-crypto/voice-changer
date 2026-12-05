# Voice Changer

Android voice effects app + Windows UDP receiver.

- Android captures microphone audio, applies realtime effects and sends mono 48 kHz PCM over local Wi-Fi.
- Windows receiver plays the stream to a selected output. For use as a microphone in Discord/Zoom, install a trusted signed virtual audio cable such as VB-CABLE and select its **CABLE Input** as receiver output; select **CABLE Output** as the app microphone.
- Android cannot create a universal system microphone for other Android apps without privileged/system-level support. The phone-to-Windows route is supported by this project.

## Build APK
GitHub → Actions → Build VoiceChanger APK → Run workflow. Download the `VoiceChanger-debug-apk` artifact from the completed run and extract `app-debug.apk`.

## Android
Open `android/` in Android Studio or build with Gradle 8.9 + JDK 17 + Android SDK 35. Grant microphone permission. Enter the PC's LAN IP and UDP port 50005.

## Windows receiver
Install Python 3.10+, then in `windows` run:
`py -m pip install -r requirements.txt`
`py receiver.py`
Choose the playback output device. Keep both devices on the same Wi-Fi network.

This is an early prototype. Pitch currently uses a simple approximation and changes timbre/tempo; it is not studio-grade independent pitch shifting. Do not use extreme gain; the signal is peak-limited.
