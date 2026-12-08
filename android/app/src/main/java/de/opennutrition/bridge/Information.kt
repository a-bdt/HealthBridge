// SPDX-FileCopyrightText: 2026 Andreas Behrendt (abdt)
// SPDX-License-Identifier: AGPL-3.0-or-later

package de.opennutrition.bridge

internal const val instagramHandle = "@healthbridge.app"
internal const val instagramUrl = "https://www.instagram.com/healthbridge.app/"

internal fun legalText(german: Boolean): String {
    val status = if (german) "Interner Entwurf. Vollständiger Anbietername, Straße und Hausnummer werden vor einer Veröffentlichung ergänzt."
        else "Internal draft. Full provider name, street and house number will be added before publication."
    return """
        $status

        HealthBridge by abdt
        app.healthbridge@gmail.com
        +49 151 61440619
        84137 Vilsbiburg, Germany

        Instagram: $instagramHandle
    """.trimIndent()
}

internal fun privacyText(german: Boolean): String = if (german) """
    Interner Entwurf

    HealthBridge verarbeitet eingegebene und importierte Daten auf deinem Gerät. Nach deiner Bestätigung werden Mahlzeiten und Trinkmengen in Health Connect gespeichert. Die App führt lokal ein Importjournal für Duplikate und Speicherversuche.

    Bei einer von dir gestarteten Suche sendet die App den Produktnamen oder Barcode an Open Food Facts. Der Dienst erhält bei der Verbindung deine IP-Adresse. Mahlzeitendaten und Health-Connect-Einträge werden bei der Suche nicht übertragen.

    Wenn du einen Produktbeitrag ausdrücklich bestätigst, sendet die App den Barcode, die geprüften Produktangaben und die ausgewählten eigenen Verpackungsfotos an Open Food Facts. Der Beitrag wird öffentlich. Zugangsdaten werden nur für die Anfrage an Open Food Facts verwendet und in HealthBridge nicht gespeichert. Angaben zu deiner Mahlzeit werden dafür nicht übertragen.

    Der Barcode-Scanner verarbeitet Kamerabilder im Arbeitsspeicher auf deinem Gerät. Nach einem Scan wird der erkannte Barcode für die Produktsuche an Open Food Facts gesendet. Bei der KI-Erfassung teilt HealthBridge die Importanweisung und, wenn du ein Foto auswählst und die Weitergabe bestätigst, dieses Foto mit der gewählten App. Der KI-Anbieter kann das Foto außerhalb deines Geräts verarbeiten. HealthBridge bereitet das Foto vorübergehend lokal vor und schreibt deine Mahlzeit erst nach deiner Bestätigung in Health Connect.

    Datenschutzkontakt: app.healthbridge@gmail.com
""".trimIndent() else """
    Internal draft

    HealthBridge processes entered and imported data on your device. After you confirm, meals and drinks are saved to Health Connect. A local import journal tracks duplicates and save attempts.

    When you start a search, the app sends the product name or barcode to Open Food Facts. The service receives your IP address when you connect. Search does not transfer meal data or Health Connect records.

    If you explicitly confirm a contribution, the app sends the barcode, reviewed product information and selected package photos you took to Open Food Facts. The contribution will be public. Credentials are used only for the request to Open Food Facts and are not saved by HealthBridge. The request does not include information about your meal.

    The barcode scanner processes camera frames in memory on your device. After a scan, the detected barcode is sent to Open Food Facts for product lookup. HealthBridge shares the import instructions with the AI app you choose. If you select a photo and confirm sharing, it shares that photo too. The AI provider may process the photo off your device. HealthBridge prepares the photo locally for temporary use and saves the meal to Health Connect after you confirm.

    Privacy contact: app.healthbridge@gmail.com
""".trimIndent()

internal fun disclaimerText(german: Boolean): String = if (german) """
    HealthBridge dient der persönlichen Dokumentation und bietet keine medizinische Beratung.

    Nährwerte aus Open Food Facts oder von KI können unvollständig oder fehlerhaft sein. Prüfe Produkt, Menge, Einheit und Nährwerte vor dem Speichern. Verwende bei Allergien und Unverträglichkeiten die Angaben auf der Verpackung.
""".trimIndent() else """
    HealthBridge is for personal record keeping and does not provide medical advice.

    Data from Open Food Facts or AI may be incomplete or incorrect. Check the product, amount, unit and nutrition values before saving. For allergies and intolerances, refer to the packaging.
""".trimIndent()

internal fun faqText(german: Boolean): String = if (german) """
    Wie erfasse ich eine Mahlzeit?
    Über Open Food Facts, über eine KI-App oder mit „Manuell erfassen“.

    Wie nutze ich KI zur Erfassung?
    Wähle „Mahlzeit mit KI erfassen“ und ergänze deine Angaben in der KI-App.

    Wie importiere ich die Antwort?
    Kopiere die Antwort und kehre innerhalb von fünf Minuten zu HealthBridge zurück. In der aktiven KI-Sitzung kannst du die Antwort auch manuell übernehmen.

    Warum schlägt ein geteilter Link fehl?
    Ein Link enthält keine Nährwerte für den Import. Kopiere den Antworttext.

    Was mache ich mit einer Rückfrage der KI?
    Beantworte die Frage dort. Importiere anschließend die fertige Antwort.

    Kann ich importierte Werte korrigieren?
    Ja. Prüfe Angaben und Zeitpunkt im Formular, bevor du speicherst.

    Was bedeuten leere Nährwerte?
    Der Wert ist unbekannt. Trage Null nur ein, wenn der Nährstoff tatsächlich fehlt.

    Wann schreibt HealthBridge Daten?
    Wenn du „In Health Connect speichern“ antippst und die Berechtigung vorliegt.

    Was bedeutet die Duplikatwarnung?
    Ein gleicher Import wurde bereits erkannt. Bestätige eine neue Mahlzeit nur, wenn du tatsächlich eine weitere gegessen hast.

    Wo finde ich meine Einträge?
    Unter „Eigene Datensätze“. Dort kannst du zusammengehörige Einträge sehen und löschen.

    Kann ich nach einer Löschung erneut importieren?
    Ja. Nach vollständiger Löschung der zusammengehörigen Einträge kannst du sie erneut importieren.

    Wie finde ich ein Lebensmittel?
    Gib den Produktnamen oder Barcode ein und starte die Suche. Der Scanner übernimmt den Barcode ins Suchfeld und startet die Produktsuche.

    Wie übernehme ich Nährwerte aus Open Food Facts?
    Wähle ein Ergebnis, gib die verzehrte Menge ein und prüfe die berechneten Werte vor dem Speichern.

    Wie komme ich aus dem Formular zurück?
    Tippe auf „Open Food Facts“. Die App fragt vor dem Verwerfen eines Entwurfs nach.
""".trimIndent() else """
    How do I record a meal?
    Use Open Food Facts, share with an AI app or select manual entry.

    How do I record a meal with AI?
    Choose the AI option in the menu and add your details in the AI app.

    How do I import the response?
    Copy the response and return to HealthBridge within five minutes. During the active AI session, you can also import the answer manually.

    Why does a shared link fail?
    A link contains no nutrition values for import. Copy the response text instead.

    What if the AI asks a follow-up question?
    Answer it in the AI app, then import the completed response.

    Can I correct the imported values?
    Yes. Review the values and time in the form before saving.

    What do blank nutrition values mean?
    The value is unknown. Use zero only when the nutrient is absent.

    When does HealthBridge write data?
    When you tap “Save to Health Connect” and the permission is available.

    What does the duplicate warning mean?
    The same import was already detected. Confirm a new meal only if you ate another one.

    Where can I find my entries?
    Use “Own records” to view and delete related entries.

    Can I reimport after deletion?
    Yes. Once all related entries have been deleted, you can import them again.

    How do I find a food?
    Enter a name or barcode and start a search. The scanner can fill in the barcode.

    How do I use values from Open Food Facts?
    Pick a result, enter the amount consumed and review the calculated values before saving.

    How do I leave the form?
    Tap “Open Food Facts”. The app asks before discarding a draft.
""".trimIndent()

internal fun sourceLicenseText(german: Boolean): String = if (german) """
    Copyright 2026 Andreas Behrendt (abdt)
    Eigener Android-Quellcode: GNU Affero General Public License, Version 3 oder neuer.
    Frühere Versionen behalten ihre ursprüngliche Lizenz. Bibliotheken und Marken unterliegen ihren eigenen Bedingungen.
    Scanner: CameraX und ZXing Core (Apache License 2.0).
    Quellcode, Lizenztexte und weitere Hinweise: https://github.com/a-bdt/HealthBridge
""".trimIndent() else """
    Copyright 2026 Andreas Behrendt (abdt)
    Original Android source: GNU Affero General Public License, version 3 or later.
    Earlier versions retain their original license. Libraries and trademarks are subject to their own terms.
    Scanner: CameraX and ZXing Core (Apache License 2.0).
    Source, license texts and notices: https://github.com/a-bdt/HealthBridge
""".trimIndent()

internal fun privacySummary(german: Boolean): String = if (german) """
    HealthBridge braucht kein Konto und betreibt keine eigene Gesundheitscloud. Die App bereitet Einträge auf deinem Gerät vor. Erst nach deiner Bestätigung werden sie an Health Connect übergeben.

    Bei der Produktsuche erhält Open Food Facts deinen Suchbegriff oder den Barcode sowie technisch notwendige Verbindungsdaten. Der Scanner wertet Kamerabilder auf deinem Gerät aus.

    Die KI-Erfassung ist freiwillig. Du wählst die KI-App und bestätigst die Weitergabe der Importanweisung und eines eventuell ausgewählten Fotos. Bereits in Health Connect gespeicherte Daten werden dabei nicht automatisch übertragen.
""".trimIndent() else """
    HealthBridge requires no account and operates no health data cloud. The app prepares entries on your device. It sends them to Health Connect after you confirm.

    When you look up a product, Open Food Facts receives your search term or barcode and the connection data required for the request. The scanner processes camera images on your device.

    AI-assisted capture is optional. You choose the AI app and confirm sharing the import instructions and any selected photo. HealthBridge does not automatically share existing Health Connect records with the AI app.
""".trimIndent()
