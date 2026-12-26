# HealthBridge v0.8.0 DEV1 · Build 79

Manual HealthBridge backups now use password-based encryption and the Android file picker. Earlier unencrypted JSON backups remain readable. Updated Health Connect guidance, FAQs and learning topics explain scheduled exports. Privacy policy 1.18 describes the new file handling.

## Sicherung und Wiederherstellung

Neue HealthBridge-Sicherungen für eigene Ernährungs- und Flüssigkeitseinträge werden vor dem Speichern verschlüsselt. Wähle ein Passwort mit mindestens zwölf Zeichen und bewahre es getrennt von der Datei auf. Ohne Passwort ist die Wiederherstellung einer verschlüsselten Datei nicht möglich. Ältere unverschlüsselte JSON-Dateien können weiterhin geöffnet werden.

Der geplante Export in Health Connect wird separat eingerichtet. Beide Sicherungen können im selben privaten Ordner liegen, wenn beide Dateidialoge ihn anbieten.

## Interner Prüfstand

167 automatisierte Tests bestanden. Das Update von Build 78 auf 79 wurde auf einem Testgerät bestätigt. Die installierte APK stimmt mit dem geprüften Paket überein. Tests der Dateiauswahl, der Wiederherstellung auf einem zweiten Gerät und der Benutzerführung stehen noch aus. Keine öffentliche App-Freigabe.
