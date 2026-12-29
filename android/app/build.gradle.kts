import groovy.json.JsonSlurper

plugins { id("com.android.application") }

// The app carries the game's version (package.json): 5.21.0 is versionCode 5021000. Google Play refuses a code it has
// seen, so an app-only rebuild of the same version passes a higher one: -PversionCode=5021001.
val game = (JsonSlurper().parse(rootProject.file("../package.json")) as Map<*, *>)["version"] as String
val (major, minor, patch) = game.split("-", "+")[0].split(".").map { it.toInt() }
val code = (findProperty("versionCode") as String?)?.toInt() ?: (major * 1_000_000 + minor * 1_000 + patch)

// The upload key comes from the environment (see README.md), never from the repository.
val keystore: String? = System.getenv("ANDROID_KEYSTORE")

android {
    namespace = "es.seriesoftub.game"
    compileSdk = 36
    defaultConfig {
        applicationId = "es.seriesoftub.game" // also in site/.well-known/assetlinks.json; permanent once on Google Play
        minSdk = 24
        targetSdk = 36
        versionCode = code
        versionName = game
    }
    if (keystore != null) signingConfigs.create("upload") {
        storeFile = file(keystore)
        storePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
        keyAlias = System.getenv("ANDROID_KEY_ALIAS")
        keyPassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
    }
    buildTypes.getByName("release") { signingConfig = signingConfigs.findByName("upload") }
}

dependencies { implementation("com.google.androidbrowserhelper:androidbrowserhelper:2.8.0") }
