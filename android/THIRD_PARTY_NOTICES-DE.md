# Lizenzen und Datenquellen

[English](THIRD_PARTY_NOTICES.md) · Interne Android-Builds ab 57. Der öffentliche Quellstand von Build 21 entstand vor der Integration der Abrechnungsbibliothek.

Copyright 2026 Andreas Behrendt (abdt). Die [Projektlizenz](LICENSE) gilt für den ursprünglichen Android-Quellcode und die Build-Konfiguration. Der Name HealthBridge, das Logo, das Brücken- und Blattmotiv im App-Symbol und in der Kopfzeile, die Mahlzeitenillustration der Einführung, weitere Markenelemente und die Projektdokumentation sind ausgenommen. Logo und Mahlzeitenillustration entstanden mit ChatGPT nach Vorgaben des Projektinhabers. Für Komponenten und Marken Dritter gelten deren eigene Bedingungen.

## Bibliotheken und Werkzeuge

- CameraX und ZXing Core nennen die Apache-Lizenz 2.0. CameraX Core 1.6.2 enthält in der nativen Bildverarbeitung auch [libyuv (BSD-3-Clause)](licenses/libyuv.txt).
- AndroidX Activity, Lifecycle und Health Connect nennen die Apache-Lizenz 2.0.
- Die verwendete externe Protocol-Buffers-Komponente für Health Connect nennt BSD-3-Clause.
- Die verwendeten Checker-Framework-Annotationen enthalten die [MIT-Lizenz](licenses/checker-qual.txt).
- Die Kotlin-Standardbibliothek und Kotlin Coroutines nennen die Apache-Lizenz 2.0.
- Die Google Play Billing Library 8.3.0 verweist auf die [Lizenz des Android Software Development Kit](https://developer.android.com/studio/terms). Das SDK wird getrennt von der Projektlizenz erfasst. Vor Veröffentlichung einer APK mit diesem SDK sind die Vertriebsbedingungen und die tatsächlich eingebundenen Komponenten zu prüfen.
- Das Gradle-Wrapper-JAR enthält die Originallizenz unter `META-INF/LICENSE`.

Das Projekt führt die Android-Laufzeitkomponenten gesondert auf. Die abschließende Prüfung der Weitergabe und der Hinweise zu den Build-Werkzeugen steht noch aus. Der Text der Apache-Lizenz steht in [LICENSE-APACHE-2.0](LICENSE-APACHE-2.0).

## Open Food Facts

Produktsuche und Produktfotos stammen von [Open Food Facts](https://world.openfoodfacts.org/). Für die Datenbank gilt [ODbL 1.0](https://opendatacommons.org/licenses/odbl/1-0/), für einzelne Datenbankinhalte [DbCL 1.0](https://opendatacommons.org/licenses/dbcl/1-0/) und für Produktfotos [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/). Die [Nutzungsbedingungen](https://world.openfoodfacts.org/terms-of-use) und die jeweilige Produktseite nennen die Quellen. Die App ruft diese Daten und Fotos zur Laufzeit ab.
