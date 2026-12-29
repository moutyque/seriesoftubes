# Series of Tubes for Android

A Trusted Web Activity: a small app that opens https://seriesoftub.es full screen in the phone's browser. There is no
game code here, so a web release reaches app players at once, and in Chrome they share their saves with the website
([ADR 0008](../docs/adr/0008-the-android-app-opens-the-website.md)). The first start needs a connection; after that
the website's service worker makes the game work offline.

## Build

The "Android" workflow lints and builds the app when a push or pull request touches `android/`. Its run page has
`series-of-tubes-debug-apk`: unzip it and open the APK on a phone. Each run signs with a new debug key, so uninstall the
previous one first (saves stay in the browser).

On your own machine, with JDK 17 or newer and the Android SDK: `./gradlew lintDebug assembleDebug`.

## Full screen needs the signing key's fingerprint

The browser hides its address bar only when the website names the app's signing key, in
`site/.well-known/assetlinks.json`. The fingerprint there is the upload key's, which signs the testers' APK. It takes
effect with the next web release; until then the game opens with an address bar. Google Play signs with its own key: once
the app is in the Play Console, **add** the SHA-256 of the **app signing key** from its app integrity / app signing page
as a second entry in that list.

To try full screen before that, on a phone with USB debugging, turn on `chrome://flags/#enable-command-line-on-non-rooted-devices`,
run this, and restart Chrome:

    adb shell "echo '_ --disable-digital-asset-link-verification-for-url=\"https://seriesoftub.es\"' > /data/local/tmp/chrome-command-line"

## Signing key

1. Make an upload key, back it up, and keep it out of the repository:
   `keytool -genkeypair -v -keystore upload.jks -alias upload -keyalg RSA -keysize 4096 -validity 10000`
   (one password for the store and the key).
2. Add the repository secrets `ANDROID_KEYSTORE_BASE64` (`base64 -w0 upload.jks`), `ANDROID_KEYSTORE_PASSWORD` and
   `ANDROID_KEY_ALIAS`.

## Testers: Firebase App Distribution

1. In the Firebase console, add an Android app with the ID `es.seriesoftub.game`, open App Distribution, and make a tester
   group with the alias `testers`.
2. In that Google Cloud project, make a service account with only the role Firebase App Distribution Admin, and a JSON key.
3. Add the secrets `FIREBASE_APP_ID` (`1:…:android:…`, in the project settings) and `FIREBASE_SERVICE_ACCOUNT` (the JSON).
4. Run the "Android" workflow by hand with "Send the signed APK to the testers" ticked. GitHub offers that button only
   once the workflow is on the default branch.

Only the APK goes to Firebase; the game stays on GitHub Pages.

## Google Play

Run the "Android" workflow by hand and upload the `.aab` from `series-of-tubes-signed` in the Play Console. The workflow
never publishes there itself.

The version is the game's (`package.json`). The app only needs a new build when something in `android/` changes, or when
Google Play asks for a newer `targetSdk`. The application ID, `es.seriesoftub.game`, cannot change once it is on Play.
