# PyClone (Pydroid 3-style Python IDE)
1. Open this folder in Android Studio (Koala or newer), let Gradle sync (needs internet).
2. Run on a device/emulator (arm64 or x86_64).
3. Add pip libraries in app/build.gradle.kts -> chaquopy { pip { install("numpy") } }
Limits: no input() support, no multi-file project tree, no syntax highlighting yet.

## Build on GitHub
1. Create a GitHub repo and push this folder to the `main` branch.
2. Open the repo's **Actions** tab -> "Build APK" runs automatically (or click "Run workflow").
3. When it finishes, open the run and download the **PyClone-debug-apk** artifact, then install the APK.
