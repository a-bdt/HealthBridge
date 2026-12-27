# HealthBridge development changelog

**Nutrition for Health Connect and health appointments for the Android calendar.**

HealthBridge starts with a practical problem. Nutrition data can come from a food database, an AI assistant or a label you read yourself. It should still be possible to review it in one place and save it to Health Connect for use in compatible apps, including OpenVitals where the relevant data types and permissions are supported.

This is the history of the internal Android builds through **v0.8.0 DEV1 (Build 83)**. The entries describe development builds and selected device checks. Public Android downloads are not available at this stage.

<a href="assets/healthbridge-onboarding-steps-en.webp"><img src="assets/healthbridge-onboarding-steps-en.webp" alt="Four HealthBridge introduction screens in order: nutrition, activity and sleep; meals for Health Connect; three ways to log a meal; review and save." width="780"></a>

## v0.8.0 DEV1 · Build 83 · Internal testing

[Release notes in German](RELEASE-NOTES-Build83.md)

Internal test build. HealthBridge combines the visible instructions and photo in a single PNG for meals, meal corrections and health appointments. Requests ask AI apps to group open questions, offer choices when possible and clarify actual drink volume or ambiguous appointment dates.

## v0.8.0 DEV1 · Build 81 · Internal testing

[Release notes in German](RELEASE-NOTES-Build81.md)

Internal test build. Photo requests for meals, meal corrections and health appointments use a single PDF with instructions on page one and the photo on page two. Appointment capture adds weekday checks, practice phone support and an option to paste a JSON reply for a pending request.

## v0.8.0 DEV1 · Build 80 · Internal testing

[Release notes in German](RELEASE-NOTES-Build80.md)

HealthBridge now separates its encrypted profile backup from Health Connect exports. Meal and drink history is optional and off by default. Scheduled backups require a compatible folder provider. Updated reminders, recovery guidance, FAQs and learning topics explain both paths. Privacy policy 1.19 describes background processing and storage.

## v0.8.0 DEV1 · Build 79 · Internal testing

[Release notes in German](RELEASE-NOTES-Build79.md)

Manual HealthBridge backups now use password-based encryption and the Android file picker. Earlier unencrypted JSON backups remain readable. Updated Health Connect guidance, FAQs and learning topics explain scheduled exports. Privacy policy 1.18 describes the new file handling.

## v0.8.0 DEV1 · Build 78 · Internal testing

[Release notes in German](RELEASE-NOTES-Build78.md)

Seasonal artwork now draws over the header without adding space to the title. Data management includes Health Connect backup and import guidance, optional local reminders and a six-month check. Privacy policy 1.17 covers reminder settings and scheduling.

## v0.8.0 DEV1 · Build 77 · Internal testing

[Release notes in German](RELEASE-NOTES-Build77.md)

Christmas, Easter and New Year animations can replay when the app returns to the foreground at least three hours after the last animation started. The interval continues across midnight. Privacy policy 1.16 describes the single timestamp stored locally.

## v0.8.0 DEV1 · Build 76 · Internal testing

[Release notes in German](RELEASE-NOTES-Build76.md)

Seasonal animations wait for the app window to have focus before playing. The hat settles over the last two letters of HealthBridge, the bunny hops twice and blinks, and two waves of fireworks fade away. Privacy policy 1.15 explains how the device remembers the animation version and date.

## v0.8.0 DEV1 · Build 75 · Internal testing

[Release notes in German](RELEASE-NOTES-Build75.md)

The app header now uses the seasonal logo. From 23 to 26 December, a tilted hat sits over the final letters of HealthBridge. From Good Friday through Easter Monday, the bunny hops twice and stays visible. The fireworks play twice on New Year's Eve and New Year's Day. Each daily sequence of two hops or two fireworks displays lasts 3.4 seconds. Contact labels and privacy notices were reviewed in German and English. Privacy policy 1.14 describes local storage of the last seasonal display date.

## v0.8.0 DEV1 · Build 74 · Internal testing

[Release notes in German](RELEASE-NOTES-Build74.md)

Contact now combines support and feedback. The main menu no longer has a separate Home entry. Back navigation stays within the current module and sends the app to the background at the top level when possible. Privacy policy 1.13 explains the locally remembered module selection.

## v0.8.0 DEV1 · Build 73 · Internal testing

[Release notes in German](RELEASE-NOTES-Build73.md)

Support reports now reflect the selected topic and area. Purchase and installation details can be selected separately. Backup and diagnostic exports use timestamped filenames. Privacy policy 1.12 describes these choices.

## v0.8.0 DEV1 · Build 72 · Internal testing

[Release notes in German](RELEASE-NOTES-Build72.md)

Report a problem from Help or selected error dialogs. Review a short report, optionally include device and module details, save a text file or prepare an email. The GitHub workflow uses a separate short report. Privacy policy 1.11 describes these options.

## v0.8.0 DEV1 · Build 71 · Internal testing

[Release notes in German](RELEASE-NOTES-Build71.md)

New nutrition backups use a dated HB filename. Restore results distinguish restored entries from existing entries and flag incomplete or unverified results. You can dismiss the favorite suggestion without changing the saved meal. German and English AI dialogs now refer to the response file.

## v0.8.0 DEV1 · Build 70 · Internal testing

[Release notes in German](RELEASE-NOTES-Build70.md)

The agenda listens for calendar changes while visible. An open appointment preview can resume after a display change if the selected calendar and plan are still valid. Nutrition backups are read back after export. Restore previews show missing meals and drinks, skip existing identifiers and check the result after writing.

## v0.8.0 DEV1 · Build 69 · Internal testing

[Release notes in German](RELEASE-NOTES-Build69.md)

When you retry an interrupted nutrition save, HealthBridge checks its own Health Connect records first. It skips a second write when all expected records are present and stops if the result is ambiguous. A single meal card opens the food list. Saving returns you to the overview, and the favorites star sits on the right in both modules.

## v0.8.0 DEV1 · Build 68 · Internal testing

[Release notes in German](RELEASE-NOTES-Build68.md)

Draft cards show the time left and offer a separate discard action with confirmation. The appointment form can reopen after a display change. Portion corrections show the percentage before meal names that contain numbers, keeping the original quantities visible for reference.

## v0.8.0 DEV1 · Build 67 · Internal testing

[Release notes in German](RELEASE-NOTES-Build67.md)

Both modules now use two capture cards. The star opens favorites. Nutrition adds a barcode shortcut and moves product search into manual entry. Lists use bold day headings and regular entry text. Nutrition details align amounts by unit and use local decimal separators.

## v0.8.0 DEV1 · Build 66 · Internal testing

[Release notes in German](RELEASE-NOTES-Build66.md)

Nutrition and appointments now start directly from capture cards. Both lists have an expand control and matching arrows. Nutrition entries open in a detail view with separate edit and delete actions. Favorite portions, practice favorites and follow-up visits can be edited with a pencil. Existing entries stay accessible after the module trial expires.

## v0.8.0 DEV1 · Build 65 · Internal testing

[Release notes in German](RELEASE-NOTES-Build65.md)

Nutrition now shows your HealthBridge entries by day in a scrollable list with an expanded editing view, following the appointment agenda. Nutrition backups, restores and import journal reconciliation are under Settings → Data management in both modules. FAQ filters have larger, separate touch targets. German and English texts use the full HealthBridge name. Privacy policy v1.8 explains when the home screen reads your entries.

## v0.8.0 DEV1 · Build 64 · Internal testing

[Release notes in German](RELEASE-NOTES-Build64.md)

The internal build previews compatible Android recipients before sharing, highlights active requests and makes learning guides easier to find. It adds a versioned privacy notice and internal checks for HealthBridge’s own practice records.

## v0.8.0 DEV1 · Build 63 · Internal testing

[Release notes in German](RELEASE-NOTES-Build63.md)

The internal build simplifies AI handoff for meals, corrections and appointments. Android sharing offers other recipients without assuming AI compatibility. The introduction links to learning guides. New practice favorites offer Health Connect access on supported devices.

## v0.8.0 DEV1 · Build 62 · Internal testing

[Release notes in German](RELEASE-NOTES-Build62.md)

The internal build adds Physical therapy to the specialty list. Explicit specialty labels such as Physiotherapy and Physio are recognized in appointment drafts and saved practice details.

## v0.8.0 DEV1 · Build 61 · Internal testing

[Release notes in German](RELEASE-NOTES-Build61.md)

Build 61 adds a separate preview for practice favorites. It shows where details will be saved before confirmation. Saving a favorite does not create an appointment. The Fold update was verified. On-device checks of local storage and Health Connect Medical Records are pending.

## v0.8.0 DEV1 · Build 60 · Internal testing

[Release notes in German](RELEASE-NOTES-Build60.md)

A separator between Instagram and YouTube follows the layout of the footer.

## v0.8.0 DEV1 · Build 59 · Internal testing

[Release notes in German](RELEASE-NOTES-Build59.md)

The footer shows the YouTube handle alongside its icon and stacks the links when space is limited.

## v0.8.0 DEV1 · Build 58 · Internal testing

[Release notes in German](RELEASE-NOTES-Build58.md)

A dedicated YouTube button joins Instagram in the footer. The license and data source link follows the app language.

## v0.8.0 DEV1 · Build 57 · Internal testing

[Release notes in German](RELEASE-NOTES-Build57.md)

The app now includes the German and English privacy policy v1.4 and a calendar privacy summary.

## v0.8.0 DEV1 · Build 56 · Internal testing

[Release notes and device checks in German](RELEASE-NOTES-Build56.md) · [Privacy v1.4](PRIVACY-EN.md)

- **56** Added a local one-time price preview for both modules and the bundle. Purchasing and restoration are inactive.
- **55** Added illustrations, a clearer Help menu and a choice of where to continue after a learning guide.
- **54** Revised follow-up forms, date formats and guidance on recurring events. Added an optional Google calendar sync request after saving.
- **53** Added review of possible series continuations after changes in the calendar app.
- **52** Added review of multi-visit AI imports and conflict checks within a plan. Testing with handwritten notes remains open.
- **51** Combined individual follow-ups and recurring sections in one selectable preview.
- **50** Added native daily, weekly and monthly recurring events and a preview of the dates.
- **48–49** Expanded onboarding to five illustrated pages and improved navigation back from the expanded agenda.
- **46–47** Added address review, map handoff and a separately scrollable agenda.
- **44–45** Corrected shifts between module screens and checked front and inner displays with enlarged text.

### Development between Build 32 R4 and Build 43

The work leading to Build 43 added the health appointments module, calendar preview and agenda, optional preparation details and switching between modules. This is a summary of the milestone. Individual intermediate build numbers are omitted where the evidence is incomplete.

## v0.7.7 · Build 32 · Internal testing

[Release notes for Build 32 R4 (German)](RELEASE-NOTES-Build32-R4.md)

- **R4.** Choose a provider once. The app selects the handoff format. Provider buttons sit side by side where space permits. Open “View request” to inspect the full instructions.
- **R3.** Prefer PDF and allow text for a new entry without a photo when the provider cannot receive PDF.
- **R2.** Improved spacing in AI dialogs and introduction navigation.
- **Initial build.** Added a local PDF request with an optional photo, request-bound JSON file import by sharing or selection, review before saving, cleanup of temporary files and revised bilingual help. A synthetic ChatGPT request without a photo reached the review screen. Full device and provider verification is pending.

## v0.7.6 · Builds 30–31

- **Build 31.** Added bilingual widget FAQs and consistent submenu spacing.
- **Build 30.** Consolidated navigation, revised AI meal correction and added daily widgets.

## v0.7.5 · Builds 26–29

- **Build 29.** Hid the empty status area to make room for the home screen footer.
- **Build 28.** Reduced spacing on the home screen and in the footer.
- **Build 27.** Refined meal actions, branding, spacing, attribution and the pricing dialog.
- **Build 26.** Separated new meals from editing. Added manual and portion-based changes, barcode and favorite additions and text-based AI correction.

## v0.7.4 · Builds 23–25

- **Build 25 · DEV1.** Refined submenu layout after the Build 24 device check. The Appearance dialog aligns the Color scheme and Appearance mode sections with the common dialog margins and separates the two groups. Dialog titles and section headings are bold. Permissions and AI and About HealthBridge use the same margins. The build and JVM tests passed. Installation and a visual check on the Galaxy Fold are pending.
- **Build 24 · DEV1.** Settings adopted the layout of the main menu. Added German and English links to the published privacy policy, with a local summary when a browser or internet connection is unavailable. The Open Food Facts contribution dialog explains that search works without an account and that adding or correcting products requires an account of your own. The confirmation after adding food to a meal draft is easier to spot, and the header bridge graphic was refined. Installation was confirmed on a Galaxy Fold. That check identified the remaining alignment issue in the Appearance dialog.
- **Build 23 · DEV1.** AI photo sharing and automatic clipboard import became separate, off-by-default settings. During an active session, users can still import the AI response manually. A preview and a notice about external processing appear before sharing a photo. Appearance settings offer three color schemes and system, light and dark modes. Open Food Facts results display valid Nutri-Score and Green-Score values when available. The search field can be cleared without starting a search. Entry management gained ways to resume a pending save and reconcile the local import journal with the app's own Health Connect records.

## v0.7.3 · Build 22

- **Build 22 · DEV1.** Refined back navigation and draft handling. Open Food Facts lookup gained request limits, a message for temporary unavailability and source links in search details. Added safeguards around public contributions and cleanup of the password field. An AI session ends when the app process stops, with temporary photo cleanup and access revocation retried on restart. The scanner guards against opening the camera twice. Updated the in-app legal notice and privacy information.

## v0.7.2 · Builds 20–21

- **Build 21 · DEV1.** Refined the navigation menu with petrol-colored icons, aligned labels, rounded edges and a divider between groups.
- **Build 20 · DEV1.** Introduced on-device barcode scanning with CameraX and ZXing, local confirmation that the user is 18 or older, privacy and medical information, and a grouped menu with settings and contact information. Limited the return of AI responses to a five-minute session and added cleanup of the app's temporary photo copy and its access grant. Open Food Facts contributions require explicit confirmation before public submission. Added backup and restore for the app's own nutrition and hydration records when the required Health Connect access is available.

## v0.7.1 · Build 19

- **Build 19 · DEV1.** Tap an Open Food Facts search result to see a larger packaging photo in the product dialog, above the brand, pack size and barcode. The photo loads independently of nutrition data. An update from Build 18 and the larger photo were verified in everyday use on a Galaxy Fold.

## v0.7.0 · Build 18

- **Build 18 · DEV1.** Roboto Condensed throughout the app, with the logo and wordmark retaining their existing type. The contrast between bold headings and regular text makes screens easier to scan. An update from Build 17 and the new type were positively checked on a Galaxy Fold.

## v0.6.1 · Builds 11–17

| Build | What changed |
| --- | --- |
| **17 · RC7** | Refined the bridge graphic in the app header and introduction. Gave the bridge more room in the launcher icon. Header and taskbar icon checked on a Galaxy Fold after an update from Build 16. |
| **16** | Confirmed as the installed predecessor in the Build 17 update test. A separate change list is unavailable. |
| **15** | No standalone build record or verified change list is available. |
| **14** | No standalone build record or verified change list is available. |
| **13 · RC3** | Shared conversation links now receive the full import error in English when English is selected. The German and English messages were tested on a Galaxy Fold. |
| **12 · RC2** | A redesigned home screen gives AI, manual entry and product search or scanning equal prominence. An existing meal draft can be resumed. A four-screen introduction explains the data flow, entry options and review before saving. A second artifact kept the same build number and added the Instagram link and a larger illustration icon in the introduction. |
| **11 · RC1** | Meal type became a required selection. Open Food Facts search and selection gained better support for brands, store brands and retailer names. Brand and pack size accompany the product into the meal draft. The header bridge icon was enlarged. |

## v0.6 · Build 10

- **Build 10 · RC1.** Combine several food items into a meal draft. Review or remove items before saving, with incomplete nutrient totals identified. For a missing barcode, a separate Open Food Facts contribution flow lets users enter packaging data and add photos before deciding whether to submit it publicly. App version, release candidate and build number became visible under Important information.

## v0.5 · Builds 8–9

- **Build 9 · RC2.** Product-name search gained a list of up to twelve results with available pack sizes and thumbnails. A selected result shows its barcode for comparison against the packaging. German-language search prioritizes relevant products listed in Germany.
- **Build 8.** First connected Open Food Facts flow. Search by name or barcode, scan a code, enter the amount consumed and review the resulting nutrients. Added German and English language settings.

## v0.4.1 · Builds 5–7

- **Build 7 · RC3.** Grouped recording and import actions in the top-right menu. Added a preview field for the upcoming product search. Carried forward the meal-and-drink card and the corrected re-import behavior.
- **Build 6 · RC2.** Clearly linked meals and drinks appear on one card, while each entry remains individually selectable. Entries without a reliable match remain separate. This presentation and the deletion/re-import workflow were checked on a Galaxy Fold.
- **Build 5.** After all entries belonging to an import have been deleted, the same source text can be imported again. The duplicate warning stays active when matching data remains. Added the top-right menu and import help.

## v0.4 · Build 4

- The nutrition screen brought AI entry, clipboard import, manual entry and access to own records together. HealthBridge can share a versioned nutrition prompt with an AI app. Users can return structured text through Android sharing, selected text or the clipboard, then review it before saving. Related nutrition and hydration records are grouped when they can be reliably matched.

## v0.3 · Build 3

- **HealthBridge** became the app name and NutriBridge its first module. Added standalone manual entry, own-record viewing and deletion, clearer hydration labels and visible and audible save feedback. The input layout adapts to the available space.

## v0.2 · Build 2

- **NutriBridge** gained streamlined clipboard import, support for tabular input, save confirmation and duplicate protection. This build also refined Android navigation spacing and introduced the NutriBridge name and logo.

## v0.1 · Build 1

- **OpenNutrition Bridge** proved the first end-to-end path: import structured JSON and write nutrition and hydration records to Health Connect.

---

HealthBridge complements existing health apps. Recording and review happen on the device. Open Food Facts lookups and optional use of an external AI app are initiated by the user.
