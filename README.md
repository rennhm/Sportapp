Padel

App für Padel: Punkte zählen, Turniere leiten, Taktik zeigen, Regeln nachschlagen. Eine HTML-Datei ohne Framework, ohne Konto, Daten nur lokal.

Funktionen
Match: Best of 3, 1 Satz oder Pro-Set; 6 oder 4 Games; Vorteil, Golden Point oder Star Point; optional Super-Tiebreak
Americano: 4–24 Spieler, rotierende Partner, Spiele bis 16/21/24/32 Punkte, Tabelle
Mexicano: Paarung nach Tabellenstand
Team Americano: feste Paare, jedes Team gegen jedes
Mixicano: Partner immer aus Gruppe A und B
Turnieransicht: laufende, kommende und gespielte Matches während des Turniers
Zusatzrunden nach Tabelle, seltenen Paarungen, Zufall oder als Wiederholung; eigene Platznummern
Taktikboard: 15 Situationen mit 39 Varianten von Aufschlag bis Bajada, je mit Aufgabe und Netzabstand für beide Spieler, Laufwege zeichnen, eigene Situationen speichern
Info und Anleitung am Startbildschirm. Bei jeder neuen Version `VERSION`, `HELP` und `HELP_NEW` in `index.html` anpassen
Regelkunde: Kurzfassung der FIP-Regeln 2026 und der APU-Wettspielordnung mit Suche
Termine: Kalender, Antworten Ja, Reserve oder Nein mit Warteliste, Anmeldeschluss, Erinnerung und Verlauf mit Zeitstempel, Anwesenheit und Teilnahmestatistik
Kassa: Anzahl Courts × Courtpreis je Saison, gleichmäßig auf alle Spieler und Gäste aufgeteilt, offene Beträge, Zahlungen
Spieltag abschließen: Turnierspieler als „hat gespielt“ in den Termin übernehmen, dann abrechnen
Kader: Spielerliste einmal anlegen, für Match, Turnier und Termin nur noch auswählen
Datensicherung: alle Daten als JSON-Datei sichern und auf einem anderen Gerät einspielen, mit Prüfung und Bestätigung
Daten mehrerer Geräte zusammenführen: Abgleich je Person, Termin und Buchung, mit Vorschau, Rückfragen und Rückgängig
Teilen: Ergebnisse als Bild oder Texttabelle per WhatsApp, Turniertabelle auch als CSV
Rückgängig, Verlauf mit bis zu 30 Spielen, Hell- und Dunkelmodus

Installation

App im Browser öffnen: https://rennhm.github.io/Sportapp/

Android (Chrome): Menü → Zum Startbildschirm hinzufügen
iPhone (Safari): Teilen → Zum Home-Bildschirm

Danach läuft sie auch offline.

Änderungen veröffentlichen

GitHub Pages liefert den Branch main direkt aus (Settings → Pages → Deploy from a branch, main, / (root)). Geänderte index.html auf main hochladen, nach ein bis zwei Minuten ist sie online. Nach Änderungen an Icons oder Manifest in sw.js die Nummer bei CACHE erhöhen.

Dateien
index.html             App (HTML/CSS/JS in einer Datei)
manifest.webmanifest   Name, Farben und Icons für die Installation
sw.js                  Offline-Betrieb
*.png                  Icons

Datenschutz
Kein Konto, keine Tracker; Schriften kommen von Google Fonts
Alle Daten (Spiele, Termine, Kassa) bleiben im jeweiligen Browser. Vereinsdaten deshalb regelmäßig unter Datensicherung → Sicherung erstellen sichern

Schriften: Inter und Outfit sind als Untermenge in `index.html` eingebettet, Lizenz siehe `OFL.txt`.
