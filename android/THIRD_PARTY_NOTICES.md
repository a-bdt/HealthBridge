# Third-party notices

## Scope of the project license

Copyright 2026 abdt. The Apache License 2.0 in [LICENSE](LICENSE) applies to the project's original Android application source code and build configuration. Third-party components retain their own terms.

The HealthBridge name and logo, including the bridge-and-leaf launcher and header artwork, are outside the code license. The onboarding meal illustration is also outside its scope. The code license does not convey rights to third-party names or marks.

## Artwork provenance

The HealthBridge logo and the onboarding meal illustration were generated with ChatGPT specifically for HealthBridge, from prompts and specifications provided by the project owner. Both assets are outside the Apache-2.0 code license.

## Dependencies and bundled tools

- The AndroidX Activity, Lifecycle and Health Connect client libraries declare Apache License 2.0. The resolved Health Connect external Protocol Buffers component declares BSD-3-Clause.
- The resolved Kotlin standard library and Kotlin Coroutines artifacts declare Apache License 2.0. The Gradle Wrapper JAR ships with its upstream license in `META-INF/LICENSE`.
- Barcode scanning uses Google Play services and [Google Code Scanner](https://developers.google.com/ml-kit/vision/barcode-scanning/code-scanner). The scanner and related ML Kit libraries are governed by the [ML Kit Terms of Service](https://developers.google.com/ml-kit/terms). Other resolved Google Play services artifacts declare the [Android Software Development Kit License](https://developer.android.com/studio/terms).
- The build resolves further transitive dependencies through Gradle. Their upstream licenses and notices apply. This page is an overview. For binary redistribution, review the resolved artifact set and include its applicable notices.

## Open Food Facts

Product search and photographs are supplied by [Open Food Facts](https://world.openfoodfacts.org/). The database is offered under the Open Database License (ODbL), and product photos have separate Creative Commons Attribution-ShareAlike terms. Refer to the [Open Food Facts terms of use](https://world.openfoodfacts.org/terms-of-use) and the originating product image for applicable rights and attribution. These data and photos are retrieved at runtime and are outside the HealthBridge code license.
