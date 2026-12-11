# Build APK without Android Studio

1. Download and extract this ZIP on your computer.
2. Sign in at https://github.com and create a repository named `MyWidget2`.
3. Choose **Add file → Upload files** and upload the contents of this folder (not the ZIP itself).
4. Commit the files to the `main` branch.
5. Open the repository's **Actions** tab. The workflow **Build Android APK** starts after the push. If needed, choose it and click **Run workflow**.
6. Wait for the run to finish successfully, open the run, scroll to **Artifacts**, and download `MyWidget2-debug-apk`.
7. Extract the downloaded artifact ZIP. Install `app-debug.apk` on your Android phone. If Android asks, allow installation from the browser or file manager you used.

The workflow builds the APK in GitHub's cloud; Android Studio is not required on your computer.
