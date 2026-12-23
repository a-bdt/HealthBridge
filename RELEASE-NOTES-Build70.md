# HealthBridge v0.8.0 DEV1 · Build 70

The agenda listens for calendar changes while visible. An open appointment preview can resume after a display change if the selected calendar and plan are still valid. Nutrition backups are read back after export. Restore previews show missing meals and drinks, skip existing identifiers and check the result after writing.

## Änderungen

- Die Agenda reagiert auf lokale Kalenderänderungen und prüft beim Öffnen, ob der Termin noch vorhanden ist. Die Synchronisierung eines externen Kalenders kann weiterhin Zeit benötigen.
- Nach einem Displaywechsel im laufenden Prozess prüft die App Kalender und Terminplan erneut, bevor sie die offene Vorschau mit den gewählten Optionen anzeigt. Die Tastatur wird bei der Kalenderwahl ausgeblendet. Identische Kalender- und Kontonamen erscheinen nur einmal.
- Die Sicherung umfasst eigene Mahlzeiten und Trinkmengen. Vor der Dateiauswahl zeigt HealthBridge den Umfang und weist auf die unverschlüsselte JSON-Datei hin. Die App liest die Datei nach dem Schreiben zum Vergleich zurück.
- Die Wiederherstellung prüft die Struktur und zeigt fehlende sowie bereits vorhandene Datensätze. Ändert sich die Menge der fehlenden Kennungen vor der Bestätigung, ist eine neue Prüfung nötig. Vorhandene Kennungen werden übersprungen. Zusammengehörige fehlende Mahlzeiten und Getränke bleiben beim Schreiben im selben Paket.
- Nach einer Unterbrechung kann dieselbe Datei erneut geprüft werden. Die App gleicht die Kennungen der geschriebenen Einträge mit Health Connect ab. Die Datenschutztexte wurden in beiden Sprachen auf v1.10 aktualisiert.

## Prüfstand

Interne Entwicklungsfassung vom 23. Dezember 2026. Alle 132 automatisierten Tests in 30 Testsuiten bestanden. Das Update von Build 69 auf 70 wurde auf dem Fold installiert. Signaturzertifikat und Version wurden geprüft. Die SHA-256-Prüfsummen der erstellten und der vom Gerät zurückgelesenen APK stimmen überein. Beide Datenschutztexte der installierten APK entsprechen Version 1.10.

Die praktischen Prüfungen der Kalenderänderungen und der Sicherung und Wiederherstellung sowie die fachliche Abnahme stehen aus. Keine öffentliche App-Freigabe.
