# HealthBridge – Privacy policy

Version 1.22 · 27 December 2026 · HealthBridge v0.8.0 DEV1 from Build 83

[For Build 32 R4 see version 1.3](https://github.com/a-bdt/HealthBridge/blob/d9daa46ca548e90a4b5dc6f72a0f537f713d9b94/PRIVACY-EN.md)

[For Build 31, see privacy policy v1.2](https://github.com/a-bdt/HealthBridge/blob/80e75a113be597bd92860a58e070ac54ea06c6f5/PRIVACY-EN.md)

## 1. Controller and purpose

Andreas Behrendt, HealthBridge by abdt, c/o Autorenglück #99546, Albert-Einstein-Straße 47, 02977 Hoyerswerda, Germany, app.healthbridge@gmail.com. HealthBridge supports decentralised capture and structured transfer of health information. It is not a medical advice or analytics platform. HealthBridge does not require its own user account or operate a dedicated health cloud. The app is intended exclusively for adults aged 18 or over. Age confirmation is stored locally, can be withdrawn and must be renewed when the version changes. It is not identity verification.

## 2. Data and Health Connect

The nutrition module processes meal names, timestamps, meal types, nutritional values and fluid intake, and where applicable text and photos. Health Connect enables permission-based reading and writing of nutrition and hydration records. When you open the nutrition home screen, HealthBridge uses granted permissions to read its own entries from Health Connect and show them by day. No additional permanent copy is made for this list. New records are saved after confirmation. Management of own records includes deletion. Permissions can be revoked in Android; this does not automatically delete existing records.

**Pending saves.** When you confirm a meal or drink for saving, the local import journal records the confirmed form values including name, time, meal type, nutrients and fluid intake, along with technical identifiers. If saving is interrupted, this information remains available beyond the 15-minute draft period. When you retry, HealthBridge uses your read permission to check its own Health Connect records around the original time. It compares identifiers to help prevent duplicate entries. If read access is missing, the app requests it. On successful completion the app removes the form values from the journal. Technical identifiers, timing information and save status remain for reconciliation. If the full history of the app’s records is available, journal reconciliation lets you discard pending attempts with no matching record.

If you place a HealthBridge widget on your home screen, it can display today's step count, energy intake (kcal), or recorded fluid intake (ml) from Health Connect if you grant the corresponding read permission. HealthBridge reads or calculates these daily totals on your device. The values are visible on the Android home screen. HealthBridge does not send them to a server to display the widgets. If your device supports background reading and you explicitly allow it, the widget can also refresh while the app is closed. You can revoke permissions in Health Connect or remove the widget from your home screen. Revoking access does not delete the original records stored in Health Connect. Values already displayed may remain visible until the widget refreshes.

Other apps you authorise may independently read, analyse, export or synchronise Health Connect data with cloud services. HealthBridge does not control these independent operations. The respective providers’ privacy policies apply. HealthBridge remains responsible for its own processing operations.

## 2a. Health appointments

While visible, the agenda responds to Android calendar change notifications by querying HealthBridge appointments again. During a display change the app may temporarily retain the selected calendar and open preview options in memory.

An appointment can reveal health information. Depending on your input, HealthBridge processes dates, times, duration, recurrence, specialty, practice, clinician, address, phone number and preparation notes. You can resume a locally saved draft for up to 15 minutes. Restarting your device ends this option.

**Calendar and agenda.** With your permission, HealthBridge reads available calendars and queries events and recurring instances for the agenda. This includes titles, times, locations and descriptions, for example to identify related events after an edit. Android calendar permission provides broader access than the entries shown in the HealthBridge agenda. If you ask HealthBridge to remember a calendar, it stores its ID, name and, where applicable, the Google account locally.

HealthBridge writes selected appointments only after you confirm. Review the details in the preview, especially the phone number and preparation notes. A technical identifier in the description and local references help locate events. People with calendar access may see these details depending on sharing settings. Choose an appropriate calendar for sensitive events.

**Sync.** Depending on account settings, the calendar provider may transfer entries to its servers and other devices. If you select the additional sync option for a Google calendar, HealthBridge asks Android to sync the calendar account after saving. This may include other changes in that account. Automatic sync can occur independently.

**Other apps.** Opening an event passes its reference to the calendar app. Navigation passes the address to the map app. Opening the dialer passes the number to the phone app. HealthBridge does not place a call. For optional AI capture, the request and an attached photo of an appointment slip may contain health information. Remove unnecessary details before sharing. See section 3 and the providers’ privacy notices.

**Storage and deletion.** You confirm practice favorites separately from appointments. The preview shows the storage location. When Medical Records is available and authorized, HealthBridge saves the clinician, practice and specialty to its own Health Connect source. The address and technical reference stay in private app storage. Without access, new favorites are saved locally, including when access is lost before writing and the preview disclosed this fallback. If a write is unconfirmed, the reference is kept for review without making a local replacement copy of the clinician details. Favorites exclude phone numbers, preparation notes and appointments. Existing favorites are never moved automatically. Remove a favorite under “Practice favorites”. Removing a Health Connect favorite requires access. The local address and reference are removed only after deletion of the associated records is confirmed. Drafts and calendars remain independent. Revoking calendar access stops further app access. Existing entries remain. Delete calendar entries in your calendar and Health Connect data separately in Health Connect. Clearing app data removes local settings and references. Copies held by calendar or AI providers may remain.

On request, internal FHIR diagnostics read HealthBridge’s own practice data again from Health Connect to show resource types and links. No diagnostic log is created or sent to third parties.

## 3. Optional AI

AI capture is optional. When preparing a request, HealthBridge checks on the device which directly supported apps can receive the required format. Choose a recipient in the AI app field. “View request” shows the instructions. “Apply” confirms the selection. Only the handoff button starts sharing. A preferred app can be remembered locally. Clear the checkbox and apply the selection to delete this preference.

**Other app …** At your request, HealthBridge asks Android which apps can receive PNG images, text or PDFs. The list shows app and package names and may include non-AI apps. HealthBridge does not save the list or send it to a server. Back returns to the preview without sharing. Tapping a recipient sends the request. Photo requests use PNG, corrections without photos use PDF and other requests use text. Check the recipient and its privacy notice first. It may process, store and share the content, including health data, under its own terms. This selection is not saved as a preferred app. A compatible response is not guaranteed.

For meals, corrections and health appointments with a photo, HealthBridge creates a PNG locally. The complete request including a random ID is visible above the photo. People or details in the background may be identifiable. Review the photo and instructions before sharing. Without a photo, the selected AI app receives a PDF or, for new entries depending on the recipient, text. The recipient gets temporary read access to shared files.

**AI capture for health appointments.** The request includes today's date and a random request ID. Cover personal details on the slip before taking the photo.

The response may include visits, marked weekdays, practice address and phone, and preparation details. During an active appointment request (up to five minutes), you can share JSON text or a file, choose a file or tap Paste AI response to read the clipboard. For appointment requests HealthBridge reads the clipboard only when you tap that control. Copied content may remain on the clipboard. HealthBridge checks the ID and format locally and opens a draft. Calendar approval is separate.

For an **AI correction**, the request can also include the existing meal description, known nutrition or hydration totals and your requested changes. You can include a photo here as well. Check the details before sharing. The provider may process and store this information off your device, including outside the EEA. Check its privacy information and deletion options.

Share the JSON response file with HealthBridge or select it yourself. HealthBridge checks the request ID, format and nutrition values locally. Review the preview. Data is written to Health Connect only after you confirm. For corrections, you can compare existing and proposed details.

Requests remain valid for up to 15 minutes. A detected device lock, process restart, cancellation or successful import into the preview may end a request earlier. HealthBridge attempts to delete its temporary photos, PNGs and PDFs and revoke read permissions. Interrupted work may leave files until the next cleanup. Failed cleanup attempts are recorded locally for retry. Original photos, your downloads, external copies and chats are unaffected. Manage them separately on your device and with the provider.

Photos and automatic clipboard import are separate optional features, initially disabled. Change them in settings. Photo acknowledgement is stored locally with its status, date and version. During an active capture, you can manually import a matching clipboard response. Automatic checks are limited to active text requests with the option enabled. For a correction you can also paste the response yourself.

HealthBridge does not operate its own AI service for this content. The selected external AI service’s privacy information applies to its processing. HealthBridge remains responsible for its own processing operations.

Statutory responsibility

Statutory data protection obligations and mandatory liability rules remain unaffected.

## 4. Open Food Facts

Product searches transmit search terms or barcodes to Open Food Facts (OFF); retrieving product images generates additional network requests. Searches do not transmit Health Connect records or consumed quantities. OFF is responsible for processing within its own services (21 Rue des Îles, 94100 Saint-Maur-des-Fossés, France). According to its privacy policy, IP addresses and visit logs are retained for three years for security, technical analysis and popularity measurement. This general provider retention period does not guarantee a specific retention period for API requests. Product searches do not require an account. Correcting product information or adding new products through HealthBridge requires your own Open Food Facts account. Voluntary product contributions may transmit barcodes, reviewed product information, packaging photos and required credentials. Contributions and their edit history are public; user identifiers may be public; according to OFF, database contributions remain traceable after account deletion through a replacement unique identifier. HealthBridge uses credentials for the contribution process and does not persist them in the contribution form. Avoid personal information in contributions and photos. Privacy contact: privacy@openfoodfacts.org. Legally binding French version: https://fr.openfoodfacts.org/privacy. Before contributing, you confirm the origin of the original packaging data, your rights to your own photos, public availability and the OFF terms of use.

## 5. Local storage and security

HealthBridge remembers the acknowledged privacy policy on this device using its version and a checksum of both language versions. This local setting lets the app show changes at startup. It grants no permissions and is removed when app data is cleared.

HealthBridge stores the last start time of a seasonal animation on this device. When you reopen the app, the animation can play again after at least three hours. Each new start replaces the previous timestamp.

HealthBridge stores settings (including the ID of the last selected module for the next launch), AI return-session information and an import journal locally. Temporary files may be created for photo and PDF sharing. Automatic Android app backup is disabled; this does not guarantee exclusion of every device-specific transfer mechanism. Network requests are designed to use encrypted connections. Device protection and the security of deliberately selected external services also matter.

If you save a portion as a favorite, HealthBridge stores its name, reference amount, known values, any barcode and usage statistics locally on your device. You can delete individual favorites or clear the entire list, including its usage statistics. This does not delete any existing Health Connect records.

HealthBridge stores the status and timestamps of the internal trial and, where applicable, the test unlock locally on your device. The APK includes the Google Play Billing library. No Play purchase product is configured for this preview. Google Play purchases and purchase restoration are inactive in this build.

In Data management you can open Health Connect to set up scheduled exports or import data. You select the schedule, account and folder in Health Connect. Your chosen provider’s terms apply. HealthBridge does not read your account list, backup destination or transfer result. Opening the settings does not send a backup file.

HealthBridge stores reminder preferences for transfer, setup and six-month checks locally, along with your confirmations, due dates, reminder stages and the last reminder date. It considers whether this is a new installation and whether the nutrition feature has been used. Optional Android notifications are scheduled on this device. You can turn off notifications and individual reminders in Data management. This does not change Health Connect settings or delete backups.

The encrypted HealthBridge file contains meal favorites with portion and nutrient details, available practice favorites and addresses, language, appearance and preferred AI app. Meals and drinks recorded by HealthBridge in Health Connect are included only if you opt in. Calendar events, permissions, purchase rights, drafts and login credentials are excluded. You choose the destination. A cloud provider receives the encrypted file and sees its name. Its privacy policy applies. HealthBridge runs no backup server. You need your password to restore encrypted files. Older unencrypted files are still readable and require special protection.

Optional automatic backup requires ongoing read and write access to a folder you choose. Select a private folder. HealthBridge stores the folder reference, schedule, scope, network preference and latest attempt status locally. It encrypts the backup password on this device using an Android Keystore key. Including nutrition history requires background read access. The Wi-Fi option governs when HealthBridge starts. Cloud apps may sync later over mobile data. Reading a file back does not verify cloud synchronization.

All files are kept by default. Only if you select five versions does HealthBridge track file references and checksums to remove older unchanged automatic backups from this setup after successfully reading back a new file. Disabling automatic backup stops the schedule and clears its local configuration. Backup files remain.

You see a preview before restoring. Existing favorites are kept. New practice favorites are stored locally. Replacing settings is optional. HealthBridge compares nutrition record IDs. Matching IDs are skipped even when values differ. Different IDs may result in duplicates.

The price preview in Build 56 displays locally stored amounts. It sends no payment data and cannot initiate purchases.

## 5a. Optional problem reports

Use “Contact” to preview a report locally for a bug or help request. The short report contains the app version, build, Android API level and a technical feature or error code. Optional details include device and display data, storage and RAM, dates, app and module status, Health Connect and permission status, storage destinations, technical errors, the status of the last meal save and available trial, purchase and unlock information. Reports exclude meal and appointment contents, device identifiers, order numbers and purchase tokens. Your topic and selected area determine which details appear. You can separately select purchase and access details and information about installation and first detection of modules.

HealthBridge stores the first observed date of each module locally until app data is cleared. The latest recorded error and save status remain in memory for the session. For attachments, the chosen email app receives read access to a temporary copy. HealthBridge removes cached copies at the next regular launch after 24 hours. You manage exported files. Your chosen storage location may be a cloud service.

You decide whether to send a message to app.healthbridge@gmail.com. Your email app receives the draft when opened and may sync it. The GitHub form is public. GitHub receives connection data when opened and uploads files as soon as you attach them. Use only the short report and fictional examples there. HealthBridge never sends reports automatically. Both contact methods work without a file.

## 6. Contact, deletion and rights

Information you submit when contacting us is used to handle your enquiry. GitHub and Instagram are external services. Public issue reports must not contain personal health data or credentials. Local app data can be cleared through Android; uninstalling does not automatically delete Health Connect records. External services have their own deletion procedures. Where the GDPR applies, subject to its conditions, rights include access, rectification, erasure, restriction, portability, objection, withdrawal of consent at any time without affecting the lawfulness of prior processing and complaints to a supervisory authority. Contact: app.healthbridge@gmail.com. For ordinary enquiries and technical feedback, we rely on our legitimate interest in support and troubleshooting (Article 6(1)(f) GDPR), unless another legal basis applies. Please do not send health data. We use Google Gmail and Drive for email and project communication; public contributions may be processed via GitHub. Providers may process data outside the EEA. Provider information: https://policies.google.com/privacy ; https://policies.google.com/privacy/frameworks ; https://docs.github.com/en/site-policy/privacy-policies/github-general-privacy-statement . Complaints may in particular be submitted to the Bavarian Data Protection Authority: https://www.lda.bayern.de/de/beschwerde.html .

## 7. Retention, recipients and legal bases

We handle ordinary support enquiries, public technical feedback and voluntary test coordination on the basis of our legitimate interests in troubleshooting, communication and quality assurance (Article 6(1)(f) GDPR). We delete support data no later than twelve months after closure and personal tester contact and device association data no later than six months after the test engagement ends. Public contributions are retained only as long as objectively necessary. Minimal necessary records of completed privacy rights requests are retained for no more than three years from the end of the year of closure for legal defence (Article 6(1)(f) GDPR); statutory rights requests are handled under Article 6(1)(c) GDPR. We delete data earlier when its purpose ceases and review holdings every six months. Statutory retention duties and specifically necessary legal defence may justify limited exceptions. Unlawfully received health data is deleted without undue delay where legally permissible.

For local capture, you determine the content and storage decisions. The app processes these data on your device; this does not give us access to your health records. Optional product searches serve product identification; for ordinary search and connection data, our integration relies on the legitimate interest in providing this function (Article 6(1)(f) GDPR). Do not use personal or health-related information as search terms. Manual entry is available. Voluntary public contributions follow your explicit selection and confirmation; the platform processes them under its own terms. The necessary data transmission serves our legitimate interest in enabling voluntary contributions to improve and complete the publicly accessible food database (Article 6(1)(f) GDPR). Participation is voluntary.

Google and Meta identify the EU-US Data Privacy Framework for covered US recipients; GitHub identifies this framework and standard contractual clauses. Information about applicable safeguards is available in the providers' notices, including https://privacycenter.instagram.com/policy/ and https://docs.github.com/en/site-policy/privacy-policies/github-general-privacy-statement . AI and storage providers you select have their own terms and transfer mechanisms. External copies, public edit histories and provider backups are subject to their respective deletion procedures.

If we use Google Drive for early testing, we may use your email address to give you access to the test folder. Google processes data about use of Drive as described in its own privacy information. For technical feedback, the device model, Android version, step tested and observed outcome are enough. Please do not send real health data, credentials or screenshots that identify anyone. Use made-up examples for test records. [Google Privacy Policy](https://policies.google.com/privacy?hl=en)

Contact and tester data are generally collected directly from you; for public feedback they originate from your platform contribution, including publicly visible profile details. Providing these data is voluntary and is not a statutory or contractual requirement; without necessary details we may be unable to handle an enquiry or test participation. We do not make automated decisions producing legal or similarly significant effects. You may object to processing based on legitimate interests on grounds relating to your particular situation.

## 8. Changes

Before further processing for a new purpose, we inform you of that purpose and the relevant additional information. This policy is reviewed when processing changes and updated where necessary. The applicable version will be published with its date.

**Section 5a.** New optional problem reports, local preview and contact options.
