# AI Movie Maker — Android starter source

This is the first buildable MVP foundation for AI Movie Maker.

## Included in this ZIP
- Native Android app using Kotlin and Jetpack Compose
- Home screen and project creation screen
- Bangla/English language selection option
- Cartoon 3D / Realistic 3D style selection option
- Target movie duration field
- Local starter scene-plan generator
- Project list and project detail screens
- GitHub Actions workflow to build a debug APK

## Important current limitations
This starter version is **not yet a full AI movie generator**. It does not render 3D characters, generate realistic speech, create a video file, or upload to social platforms. Those are later development milestones. The current scene planner uses simple on-device templates and does not call a cloud AI service.

Projects are currently held in app memory and are not yet persisted after the app closes. Persistent storage is a planned next step.

## Build APK on GitHub
1. Create a GitHub repository (for example `ai-movie-maker-android`).
2. Upload the contents of this ZIP to the repository root. Do not upload the ZIP as a single file.
   **Important:** the `.github` folder is hidden on many systems. Make sure `.github/workflows/build-apk.yml` really appears in your repository, otherwise no build will start. If it is missing, use *Add file > Create new file* on GitHub and type the path `.github/workflows/build-apk.yml`, then paste the file contents.
3. Commit the files to the `main` branch.
4. Open the repository's **Actions** tab.
5. Select **Build Android APK** and press **Run workflow** if it has not started automatically.
6. Wait for the workflow to finish successfully.
7. Open the completed workflow run and download the artifact named `AI-Movie-Maker-debug-apk`.
8. Extract the downloaded artifact ZIP. It contains `app-debug.apk`.
9. Transfer/install the APK on your Android phone. Android may ask you to allow installation from that browser or file manager.

## Technical details
- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21
- Java 17
- compileSdk 35 / minSdk 23
- No backend or cloud rendering
- GitHub Actions is used only as a temporary APK build runner

If the GitHub build fails, open the failed workflow run and share the first red error section. Do not share passwords, signing keys, OAuth secrets, or private tokens.
