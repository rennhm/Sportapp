Padel

App für Padel: Punkte zählen, Turniere leiten, Taktik zeigen, Regeln nachschlagen. Eine HTML-Datei ohne Framework, ohne Konto, Daten nur lokal.

Funktionen
Match: Best of 3, 1 Satz oder Pro-Set; 6 oder 4 Games; Vorteil, Golden Point oder Star Point; optional Super-Tiebreak
Americano: 4–24 Spieler, rotierende Partner, Spiele bis 16/21/24/32 Punkte, Tabelle
Mexicano: Paarung nach Tabellenstand
Team Americano: feste Paare, jedes Team gegen jedes
Mixicano: Partner immer aus Gruppe A und B
Zusatzrunden nach Tabelle, seltenen Paarungen, Zufall oder als Wiederholung; eigene Platznummern
Taktikboard: 15 Situationen von Aufschlag bis Bajada, Laufwege zeichnen, eigene Situationen speichern
Regelkunde: Kurzfassung der FIP-Regeln 2026 und der APU-Wettspielordnung mit Suche
Termine: Kalender, Zu- und Absagen mit Warteliste, Anwesenheit und Teilnahmestatistik
Kassa: Saisonpreis je Spieler und Termin, offene Beträge, Zahlungen, Datensicherung
Teilen: Ergebnisse als Bild oder Texttabelle per WhatsApp, Turniertabelle auch als CSV
Rückgängig, Verlauf mit bis zu 30 Spielen, Hell- und Dunkelmodus

Installation
Android
Neueste APK unter Actions → letzter erfolgreicher Lauf → Artifacts herunterladen (oder von jemandem, der die App bereits hat, über „App an Freunde weitergeben“).
APK am Handy antippen, „Unbekannte Apps installieren“ einmalig erlauben.
Bei Warnung von Play Protect: Mehr Details → Trotzdem installieren.

Voraussetzung: Android 8.0 oder neuer.

iPhone

Die APK läuft nicht auf iOS. Dafür gibt es die Web-Version unter https://rennhm.github.io/Sportapp/. Sie läuft auch auf Android und offline und lässt sich in Safari über Teilen → Zum Home-Bildschirm installieren.

Veröffentlicht wird sie bei jedem Push auf main durch den Workflow „Web-Version veröffentlichen“ (Settings → Pages → Source: GitHub Actions). Daten bleiben im jeweiligen Browser.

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
