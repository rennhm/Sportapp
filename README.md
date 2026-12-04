# Punktezähler – Android-App

WebView-Hülle um die Web-App (`app/src/main/assets/index.html`). Läuft komplett offline,
**ohne jede Berechtigung**; Spielstände, Spielerlisten und der Verlauf (max. 30 Spiele) bleiben lokal am Gerät.

## An Freunde weitergeben

In der App: **Menü → „App an Freunde weitergeben“** → Quick Share, WhatsApp, Bluetooth …
Der Empfänger tippt die Datei an und installiert („Unbekannte Quellen“ einmalig erlauben).
Damit spätere Updates ohne Deinstallation (und ohne Datenverlust) möglich sind,
das APK mit eigener Release-Signatur bauen (siehe unten).

## Variante A: APK über GitHub bauen (keine Installation am PC nötig)

1. Auf github.com ein neues **privates** Repository anlegen, z. B. `punktezaehler`.
2. Den Inhalt dieses Ordners hochladen (Web-Oberfläche: „Add file → Upload files“,
   Ordner `.github` mit hochladen – ggf. per GitHub Desktop oder `git push`).
3. Reiter **Actions** → Workflow „APK bauen“ läuft automatisch (oder „Run workflow“).
4. Nach ca. 3–5 Minuten im Lauf unter **Artifacts** `punktezaehler-apk` herunterladen
   (ZIP, darin die `.apk`).

Ohne Signatur-Secrets entsteht ein **Debug-APK**. Jeder Lauf nutzt einen neuen Debug-Schlüssel:
Ein Update erfordert dann vorher Deinstallieren (Daten gehen verloren). Für stabile Updates → Release-Signatur.

### Release-Signatur (empfohlen für Weitergabe im Team)

Einmalig am PC einen Schlüssel erzeugen (Java/JDK nötig, `keytool` ist dabei):

```
keytool -genkeypair -v -keystore punktezaehler.jks -alias pz -keyalg RSA -keysize 4096 -validity 10000
```

Datei als Base64 kodieren (PowerShell):

```
[Convert]::ToBase64String([IO.File]::ReadAllBytes("punktezaehler.jks")) | Set-Content ks.txt
```

Im Repository unter **Settings → Secrets and variables → Actions** anlegen:
`KEYSTORE_BASE64` (Inhalt von ks.txt), `KEYSTORE_PASS`, `KEY_ALIAS` (= pz), `KEY_PASS`.
Danach baut der Workflow ein signiertes Release-APK.

Die `.jks`-Datei und Passwörter sicher aufbewahren und **nie** ins Repository einchecken
(`.gitignore` schließt `*.jks` aus). Ohne diesen Schlüssel sind keine Updates mehr möglich.

## Variante B: lokal mit Android Studio

1. Android Studio installieren, diesen Ordner öffnen (Gradle-Sync abwarten).
2. **Build → Build App Bundle(s) / APK(s) → Build APK(s)**.
3. APK liegt unter `app/build/outputs/apk/debug/app-debug.apk`.

## Installation am Handy

APK aufs Handy (z. B. per USB, Google Drive, WhatsApp an sich selbst), antippen,
„Installation aus unbekannten Quellen“ für die jeweilige App einmalig erlauben.
Play Protect kann bei selbst gebauten Apps warnen → „Trotzdem installieren“.

## Web-App aktualisieren

Neue `index.html` nach `app/src/main/assets/` kopieren, in `app/build.gradle`
`versionCode` um 1 erhöhen, neu bauen.

## Sicherheit

- Nur eigene Assets werden im WebView geladen; externe Links (https, WhatsApp) öffnen extern,
  alle anderen Schemas (intent:, file:, content:) werden blockiert.
- Datei-/Content-Zugriff im WebView deaktiviert, kein Mixed Content, kein Debugging.
- JS-Brücke nur für Teilen (Text/Bild) und Kopieren; Größenlimits und PNG-Prüfung.
- Bilder werden über einen nicht exportierten FileProvider aus dem Cache geteilt.
- `allowBackup=false`, keine Berechtigungen (kein Internet, keine Vibration).
- Workflow prüft den Gradle-Wrapper (`wrapper-validation`) und läuft mit `contents: read`.
