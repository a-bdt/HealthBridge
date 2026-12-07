# HealthBridge development changelog

**From a JSON-to-Health Connect prototype to three ways to record a meal.**

HealthBridge starts with a practical problem. Nutrition data can come from a food database, an AI assistant or a label you read yourself. It should still be possible to review it in one place and save it to Health Connect for use in compatible apps, including OpenVitals where the relevant data types and permissions are supported.

This is the history of the internal Android builds through **v0.7.1 DEV1 (Build 19)**. The entries describe development builds and selected device checks. Public Android downloads are not available at this stage.

<img src="assets/healthbridge-onboarding-en.png" alt="HealthBridge onboarding on Android, showing meals and drinks flowing through Health Connect to a compatible health app such as OpenVitals" width="460">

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
