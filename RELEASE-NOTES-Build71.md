# HealthBridge v0.8.0 DEV1 · Build 71

New nutrition backups use a dated HB filename. Restore results distinguish restored entries from existing entries and flag incomplete or unverified results. You can dismiss the favorite suggestion without changing the saved meal. German and English AI dialogs now refer to the response file.

## Änderungen

- Neue Sicherungen heißen HB-Sicherungsdatei-JJJJ-MM-TT.json. Ältere Dateien lassen sich weiterhin unabhängig vom Namen lesen. Die Datei enthält unverschlüsselte Gesundheitsdaten und gehört an einen geschützten Speicherort. Termine, Favoriten, Entwürfe und Einstellungen sind ausgenommen.
- Das Ergebnis der Wiederherstellung unterscheidet wiederhergestellte und bereits vorhandene Einträge. Bei unvollständiger oder fehlender Prüfung weist die App auf die erneute Auswahl der Sicherung hin.
- Das × neben dem Favoritenangebot blendet nur den Vorschlag aus. Die gespeicherte Mahlzeit bleibt erhalten.
- In den KI-Dialogen heißt die Auswahl jetzt „Antwortdatei auswählen“.

## Interner Prüfstand

Der Debug-Build und 138 automatisierte Tests in 31 Testsuiten waren erfolgreich. Das interne Update auf dem Fold wurde durch Rücklesen der APK und Abgleich von SHA-256 und Versionsnummer bestätigt. Die Prüfung der geänderten Dialoge und des Favoritenangebots bei einem Displaywechsel steht aus. Die Datenschutzerklärung bleibt bei Version 1.10. Keine öffentliche App-Freigabe.
