# MyWidget2 — Android timetable app

Android app and home-screen widget for a weekly school timetable.

## Features
- Original dark interface with pink accents and live lesson progress widget.
- Seven-day timetable with an in-app editor.
- Add, edit, delete, and reorder lessons by changing their order in the editor.
- Edit subject, start time, and room.
- Changes are saved locally and the home-screen widget refreshes automatically.
- The same weekly schedule can be changed at any time; no separate week profiles.

The widget layout displays up to 8 lessons per day.

## Build without Android Studio
The repository includes `.github/workflows/build-apk.yml`. Upload the project contents to a GitHub repository, open **Actions**, and run **Build Android APK**. Download the `MyWidget2-debug-apk` artifact after the workflow completes.

## Build locally
Run `gradle assembleDebug` with JDK 17 and Android SDK (API 35).
