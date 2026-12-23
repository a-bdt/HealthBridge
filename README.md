<div align="center">

<img src="assets/healthbridge-logo.png" alt="HealthBridge Logo" width="180">

# HealthBridge

**Your health. Your data. Your control.**

*Software by ABDT – Lower Bavaria, Germany.*

</div>

---

## What you can do with HealthBridge

**Android · v0.8.0 DEV1 · Build 71 · 23 December 2026 · Internal testing**

Record a meal for Health Connect or turn a treatment plan into calendar events. Both modules let you review the details before saving. External AI is optional.

**Deutsch** · Mit HealthBridge kannst du Mahlzeiten für Health Connect erfassen und Behandlungstermine im Android-Kalender organisieren. Du prüfst die Vorschau und entscheidest, was gespeichert wird. [Was wir auf dem Fold getestet haben](RELEASE-NOTES-Build71.md)

[Development history](CHANGELOG.md) · [Privacy in English](PRIVACY-EN.md) · [Datenschutz](PRIVACY-DE.md)

Interested in testing? [Tell us which workflow you would try](mailto:app.healthbridge@gmail.com). Please use fictional examples and keep personal health information out of email and GitHub issues. There is no public APK yet.

## Project overview

[HealthBridge OnePager (English, PDF)](docs/HealthBridge_ORG-005_OnePager_v1.2.2_EN.pdf) — vision, mission and modular capture architecture.

## Our Vision

Health data is generated across a wide range of applications, systems and devices, particularly through wearables such as smartwatches, fitness trackers and other wearable health sensors.

Yet much of this valuable information remains underutilized because suitable interfaces are missing or existing applications do not fully address their users' needs.

HealthBridge aims to bridge these gaps.

Our goal is to make it as easy and accessible as possible for people to consciously collect, manage and use their personal health data. By doing so, we want to empower them to better understand their health and make informed lifestyle choices based on the insights they gain.

Their data should remain under the control of the people it belongs to.

## Our Name Reflects Our Mission

HealthBridge serves as a bridge between existing health applications, data sources and technologies.

We aim to complement existing systems, not replace them.

Rather than creating another isolated health platform, we build on existing interfaces and established standards.

## Our Guiding Principles

- Privacy by design.
- Local data processing wherever possible.
- No proprietary cloud infrastructure for health data.
- No mandatory registration.
- No user tracking.
- No subscriptions.
- Transparency regarding data sources and processing.
- Conscious and self-determined use of external data sources and AI services.
- Simple, practical usability in everyday life.

## A Modular Approach

HealthBridge is being developed as a modular mobile application, bringing different aspects of personal health together within a unified framework over time.

### Nutrition

Enter a meal manually, scan a barcode or review an optional AI import. Look up products with Open Food Facts, reuse favourites and save confirmed nutrition and hydration data to Health Connect.

### Health appointments

Take a physiotherapy plan with an initial assessment and three weekly sessions. Enter the visits manually or check a draft prepared using an external AI app. Review dates, times and duration together, then choose which parts to save to your Android calendar. The agenda helps you find the event, open directions or bring up the practice number in the dialer.

The Android calendar app handles changes to recurring events. A calendar provider may split a series or take time to sync. HealthBridge can flag a possible continuation for review. Handwritten appointment slips are still being evaluated.

### Future Perspectives

In the long term, we aim to explore additional areas:

- Laboratory results and medical records.
- Vaccinations and digital immunization records.
- Training data, including the capture, import and transfer of externally created workout plans.
- Additional standardized interfaces and data sources.

Future modules will be evaluated step by step for technical feasibility and practical value.

## Artificial Intelligence as an Optional Bridge

Artificial intelligence offers new opportunities to make previously unstructured information accessible to health applications.

HealthBridge follows a deliberately independent approach: externally generated information can be imported through standardized interfaces, reviewed and processed locally following explicit user confirmation.

Artificial intelligence should be an option, not a requirement.

External AI services are not covered by HealthBridge's local data processing and privacy commitments. Their own privacy policies and data processing practices apply.

## Responsibility and Scope

HealthBridge focuses on collecting, structuring, managing and making health information accessible.

The application does not provide medical diagnoses or treatment recommendations and is not a substitute for professional medical advice.

## Exchange and Collaboration

We welcome constructive dialogue, technical suggestions and collaboration with other developers.

Engaging with developers of existing health applications is particularly important to us.

We believe that collaboration, shared interfaces and established standards can create greater value for users than isolated solutions.

**HealthBridge is designed to complement existing solutions, not to compete with them.**

## Development Status

HealthBridge is currently under active development and internal real-world testing.

Development starts on Android, with a future expansion to iOS envisioned.

Public releases will be announced following appropriate testing and approval.

## Contact and Community

We welcome your interest, suggestions and constructive feedback.

- GitHub: [ABDT](https://github.com/a-bdt)
- Instagram: [@healthbridge.app](https://www.instagram.com/healthbridge.app/)
- Email: [app.healthbridge@gmail.com](mailto:app.healthbridge@gmail.com)
- [Impressum / Legal notice](IMPRESSUM.md)
- [Datenschutzerklärung (DE)](PRIVACY-DE.md) / [Privacy policy (EN)](PRIVACY-EN.md)

---

**HealthBridge – Software by ABDT**

*Your health. Your data. Your control.*

## Android source code

Build 71 is the current internal test build. The public source snapshot below is older and cannot reproduce Build 71.

The original [Android application source and build configuration](android/) for v0.7.2 DEV1, Build 21, are available under the [GNU Affero General Public License, version 3 or later](android/LICENSE). Earlier Apache releases retain their [original license](android/LICENSE-APACHE-2.0). See the [third-party and asset notices](android/THIRD_PARTY_NOTICES.md) for scope and attribution. See the [development changelog](CHANGELOG.md) for the history of the internal builds.
