Sportapp – Punktezähler für Volleyball & Padel

Android-App zum Mitzählen von Punkten und Sätzen in Volleyball- und Padel-Spielen, inklusive Spielerstatistik für Volleyball. Offline, ohne Konto, ohne Berechtigungen.

Funktionen
Volleyball
Modi: Best of 3, Best of 5, Beach (bis 21), 1 Satz – Punkte und Entscheidungssatz frei einstellbar
Satzgewinn mit 2 Punkten Vorsprung, deutliche Anzeige des Satzgewinners
Spielerstatistik (unabhängig vom Spielstand erfassbar):
Matrix Spieler × Kategorie (Angriff, Block, Service, Annahme, Sonstiges), je + / −
Gegner: Angriffspunkte, Eigenfehler
Auswertung je Spieler und Satz: Punkte, Fehler, Bilanz
Teilen als Text (WhatsApp), Bild oder CSV
Padel
Match: Best of 3, 1 Satz oder Pro-Set; 6 oder 4 Games; Vorteil, Golden Point oder Star Point; optional Super-Tiebreak
Americano: 4–24 Spieler, rotierende Partner, Spiele bis 16/21/24/32 Punkte, Tabelle
Mexicano: Paarung nach Tabellenstand
Allgemein
Rückgängig-Funktion
Verlauf: bis zu 30 Spiele speichern, ansehen, teilen, löschen
App direkt aus der App an Freunde weitergeben (Quick Share, WhatsApp, Bluetooth)
Hell- und Dunkelmodus
Installation
Android
Neueste APK unter Actions → letzter erfolgreicher Lauf → Artifacts herunterladen (oder von jemandem, der die App bereits hat, über „App an Freunde weitergeben“).
APK am Handy antippen, „Unbekannte Apps installieren“ einmalig erlauben.
Bei Warnung von Play Protect: Mehr Details → Trotzdem installieren.

Voraussetzung: Android 8.0 oder neuer.

iPhone

Die APK läuft nicht auf iOS. Die enthaltene Web-App (app/src/main/assets/index.html) kann über einen HTTPS-Webspace (z. B. GitHub Pages) bereitgestellt und in Safari über Teilen → Zum Home-Bildschirm installiert werden.

APK bauen

Der Build läuft automatisch über GitHub Actions bei jedem Push auf main oder manuell unter Actions → APK bauen → Run workflow. Ergebnis: Artifact punktezaehler-apk (ZIP mit der APK).

Lokal alternativ mit Android Studio: Projekt öffnen → Build → Build APK(s).

Signatur

Ohne Secrets wird ein Debug-APK erzeugt. Jeder Build hat dann einen anderen Schlüssel – Updates erfordern Deinstallieren (lokale Daten gehen verloren).

Für stabile Release-Builds einmalig einen Schlüssel erzeugen:

keytool -genkeypair -v -keystore sportapp.jks -alias pz -keyalg RSA -keysize 4096 -validity 10000

Base64 kodieren (PowerShell):

[Convert]::ToBase64String([IO.File]::ReadAllBytes("sportapp.jks")) | Set-Content ks.txt

Unter Settings → Secrets and variables → Actions anlegen:

Secret	Inhalt
KEYSTORE_BASE64	Inhalt von ks.txt
KEYSTORE_PASS	Keystore-Passwort
KEY_ALIAS	pz
KEY_PASS	Schlüssel-Passwort

Danach erzeugt der Workflow ein signiertes Release-APK. Keystore und Passwörter sicher aufbewahren und nie ins Repository hochladen – ohne diesen Schlüssel sind keine Updates mehr möglich.

Änderungen veröffentlichen
Geänderte index.html nach app/src/main/assets/ hochladen.
In app/build.gradle versionCode um 1 erhöhen (und ggf. versionName).
Commit → Build startet automatisch.
Projektstruktur
.github/workflows/build.yml   Build-Pipeline (GitHub Actions)
app/src/main/assets/          Web-App (HTML/CSS/JS, eine Datei)
app/src/main/java/...         MainActivity: WebView-Hülle + Teilen-Brücke
app/src/main/res/             Icon, Themes, FileProvider-Konfiguration
app/build.gradle              App-Konfiguration (Version, SDK, Signatur)
Sicherheit & Datenschutz
Keine Berechtigungen, kein Internetzugriff, keine Tracker, kein Konto
Alle Daten (Spiele, Spielerlisten, Verlauf) bleiben lokal am Gerät, kein Cloud-Backup
WebView lädt ausschließlich die eingebettete App; externe Links öffnen extern, andere Schemas (intent:, file:, content:) werden blockiert
Datei- und Content-Zugriff im WebView deaktiviert, kein Debugging
JavaScript-Brücke nur für Teilen und Kopieren, mit Größenlimits und PNG-Prüfung
Teilen von Dateien über nicht exportierten FileProvider (nur Cache-Ordner)
Build-Pipeline mit minimalen Rechten und Prüfung des Gradle-Wrappers
