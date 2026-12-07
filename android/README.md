# HealthBridge for Android

Source snapshot of HealthBridge v0.7.1 DEV1 (Build 19), including the text-only Instagram profile link.

## Build locally

Open this directory in Android Studio, or build from a shell with JDK 17 or newer and Android SDK Platform 36 installed. Use the Gradle wrapper:

```sh
./gradlew :app:assembleDebug
```

On Windows use `gradlew.bat :app:assembleDebug`. Android Studio can configure the local SDK path, or set `ANDROID_HOME` to the Android SDK directory. The minimum Android SDK is 28. Nutrition writes require Health Connect and the corresponding permissions. The barcode scanner uses Google Play services.

The original Android source and build configuration are licensed under [Apache License 2.0](LICENSE). See [third-party notices](THIRD_PARTY_NOTICES.md) for assets and dependencies. See the [development changelog](../CHANGELOG.md) for the history of the internal builds.
