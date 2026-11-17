# Onn Site Onn Call Trailer Repair Forms (Android)
Native offline Android WebView app. The complete 21-template forms application, branding, PDF generator, customer records, Unfinished Forms, To Email queue, and Sent Forms archive are bundled into `app/src/main/assets/index.html`. User records stay in device-local IndexedDB.

The app serves its own bundled HTML through a secure in-app HTTPS origin, **without making network requests for the form UI**. Android-native PDF download stores files in Downloads/Onn Site Forms (Android 10+) and the share button opens the Android share chooser with the PDF attached. **Sharing does not confirm delivery**. To Email and Unfinished Forms work offline.

For an APK, open GitHub Actions → **Build Private Android APK** → latest successful run → Artifacts → Onn-Site-Onn-Call-Forms-APK, then unzip and install the included `app-debug.apk`. This is a developer-signed debug build; Android may warn about installing apps from outside the Play Store.

Actual Gmail API sending may require extra setup; in the Android app use the Email PDF / Share button and press Send in your installed mail app. An opened share chooser is not a verified delivery confirmation. Back up forms regularly via Backup & Restore.

This repo is configured with Gradle Android plugin 8.7.3 and Android SDK 35. An earlier duplicated Kotlin gradle configuration is not used by the Groovy build.