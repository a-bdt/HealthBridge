# HealthBridge v0.8.0 DEV1 · Build 69

When you retry an interrupted nutrition save, HealthBridge checks its own Health Connect records first. It skips a second write when all expected records are present and stops if the result is ambiguous. A single meal card opens the food list. Saving returns you to the overview, and the favorites star sits on the right in both modules.

## Änderungen

- Vor dem Schreiben übernimmt das lokale Importjournal die bestätigten Werte. Beim Fortsetzen eines offenen Versuchs bleiben diese Werte gesperrt. HealthBridge prüft mit Leseberechtigung die eigenen Einträge zum ursprünglichen Zeitpunkt.
- Sind alle erwarteten Kennungen vorhanden, schließt HealthBridge den Versuch ohne erneutes Schreiben ab. Bei einem Teiltreffer oder einem unklaren Ergebnis bleibt der Versuch offen. Fehlen alle erwarteten Einträge und ist der Zeitraum einsehbar, kann die App dieselben Kennungen erneut verwenden.
- Auf der Ernährungsstartseite öffnet „Mahlzeit fortsetzen“ die Liste der hinzugefügten Lebensmittel. Anzahl, Restzeit und Papierkorb erscheinen auf einer Karte. Die Vorschau verwendet bei einem Lebensmittel den Singular.
- Nach „Speichern“ führt eine erfolgreiche Buchung direkt zur Übersicht. Eine kurze Meldung bestätigt den Erfolg. Wo „Als Favorit speichern“ bisher verfügbar war, erscheint die Option auf der Startseite.
- Der Favoritenstern sitzt in beiden Modulen rechts. In der Ernährung steht der Scanner links daneben.
- Die Datenschutzerklärung v1.9 erläutert das lokale Importjournal und den Abgleich auf Deutsch und Englisch.

## Prüfstand

Interne Entwicklungsfassung vom 23. Dezember 2026. Alle 125 automatisierten Tests in 29 Testsuiten bestanden. Das Update von Build 68 auf 69 wurde auf dem Fold installiert. Signaturzertifikat und Version wurden geprüft. Die SHA-256-Prüfsummen der erstellten und der vom Gerät zurückgelesenen APK stimmen überein.

Die Wiederaufnahme nach einer tatsächlichen Unterbrechung auf dem Gerät, die Bedienprüfung und die fachliche Abnahme stehen aus. Keine öffentliche App-Freigabe.
