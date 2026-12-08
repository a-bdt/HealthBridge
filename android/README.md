# HealthBridge for Android

Development source for v0.7.2 DEV1, Build 21. See the [development changelog](../CHANGELOG.md) for earlier builds.

## Build

Use the Gradle wrapper with JDK 17 or newer and Android SDK Platform 36.
Run `./gradlew :app:assembleDebug :app:lintDebug` (Windows: `gradlew.bat`).
Nutrition writes require Health Connect permissions. The barcode scanner uses
CameraX and ZXing Core for on-device recognition.

## License

The original HealthBridge Android source and build configuration are licensed
under the GNU Affero General Public License, version 3 or any later version.
See [LICENSE](LICENSE). Earlier versions retain their original license. See
[LICENSE-APACHE-2.0](LICENSE-APACHE-2.0) for the historical Apache license and
[third-party notices](THIRD_PARTY_NOTICES.md) for asset and dependency terms.
