# Third-party notices

[Deutsch](THIRD_PARTY_NOTICES-DE.md) · Internal Android builds from 57. The public Build 21 source snapshot predates the billing integration.

Copyright 2026 Andreas Behrendt (abdt). The [project license](LICENSE) applies
to original Android application source and build configuration. The HealthBridge
name, logo, bridge-and-leaf launcher and header artwork, onboarding meal
illustration, other branding assets, and project documentation are outside
that grant. The logo and onboarding meal illustration were generated with
ChatGPT from the project owner's specifications. Third-party components and
marks retain their own terms.

## Declared dependencies and tools

- CameraX and ZXing Core declare Apache License 2.0. CameraX Core 1.6.2 also includes
  [libyuv (BSD-3-Clause)](licenses/libyuv.txt) in its native image processing component.
- AndroidX Activity, Lifecycle and Health Connect declare Apache License 2.0.
- The resolved Health Connect external Protocol Buffers component declares BSD-3-Clause.
- The resolved Checker Framework qualifiers include the [MIT license](licenses/checker-qual.txt).
- Google Play Billing Library 8.3.0 declares the [Android Software Development Kit
  License](https://developer.android.com/studio/terms). This SDK is tracked separately
  from the project source license. Review distribution terms and the resolved
  dependency inventory before publishing an APK with this SDK.
- The Kotlin standard library and Kotlin Coroutines declare Apache License 2.0.
- The Gradle Wrapper JAR ships its upstream license in `META-INF/LICENSE`.

The project records the resolved Android runtime inventory separately. Final
redistribution and build-tool notice verification for this development snapshot is pending. The Apache license text is included in [LICENSE-APACHE-2.0](LICENSE-APACHE-2.0).

## Open Food Facts

Product search and photographs are supplied by [Open Food Facts](https://world.openfoodfacts.org/).
The database is licensed under [ODbL 1.0](https://opendatacommons.org/licenses/odbl/1-0/),
individual database contents under [DbCL 1.0](https://opendatacommons.org/licenses/dbcl/1-0/),
and product photographs under [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).
See the [terms of use](https://world.openfoodfacts.org/terms-of-use) and originating product
page for attribution. These data and photos are retrieved at runtime.
