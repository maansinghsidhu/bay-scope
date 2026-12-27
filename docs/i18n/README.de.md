# BayScope (`bay-scope`)

Decodieren Sie OBD-II-Fehler und inspizieren Sie Zündkerzen, Riemen und Motorlecks Seite an Seite.

## Überblick
BayScope ist ein fortschrittliches, offline funktionierendes Befehlskehlchen für Kfz-Diagnosen, entwickelt für Heimwerker-Mechaniker und Werkstattprofis. Es verbindet einen robusten Offline-SAE-J2012-P/B/C/U-Fehlercode-Decodierer mit Freeze-Frame-Plausibilitätsberechnungen und einem interaktiven Motorraum-Verschleißatlas.

## Hauptmerkmale
- **Offline SAE J2012 Decodierer**: Sofortige P/B/C/U-Fehlercodesuche mit Schweregradbewertung und Wahrscheinlichkeitsranking der Ursache ohne aktive Internetverbindung.
- **Freeze-Frame-Plausibilitätsrechner**: Bewertet STFT/LTFT-Kraftstofftrims, Kühlmittelaufwärmsteigungen und Ladespannungen, um versteckte Vakuumlecks oder defekte Thermostate zu erkennen.
- **Interaktiver Motoratlas**: Visueller Vergleichsleitfaden für Zündkerzenisolatorablagerungen, Keilriemenrissbildung und farbige Flüssigkeitsleckidentifikation.
- **Sitzungsprotokollierung &amp; Übergabe**: Zeichnen Sie Diagnosesitzungen auf und exportieren Sie saubere Klartext- oder CSV-Mechaniker-Übergabenotizen.
- **Pro Gemini 2.5 Flash Triage (Pro-Stufe)**: Multimodale KI-Motorraumfotoanalyse, die Fehlercodes mit dem Zustand von Zündkerzen und Flüssigkeiten korreliert.
- **Multi-Device-Garagensynchronisierung**: Sicheres Fahrzeugflotten-Backup über Firebase Auth (Google Sign-In) und Cloud Firestore.
- **Gepflegte Mechaniker-Berichte**: Generieren Sie umfassende PDF-Berichte, die Live-OBD-Telemetrie mit kommentierten Motorraum-Inspektionsfotos kombinieren.

## Architektur &amp; Tech-Stack
- **UI**: Jetpack Compose, Material 3, Barlow Condensed &amp; JetBrains Mono Typografie, Edge-to-Edge-Unterstützung.
- **Architektur**: Sauberes MVVM, Kotlin Coroutines &amp; Flow, lokale Room-Datenbank, DataStore-Einstellungen.
- **Zwei Varianten**: `foss` (100 % Open Source, keine Tracker/proprietäre Binärdateien) und `play` (Google Play Billing v8, Firebase Auth, Gemini KI).

## Datenschutzrichtlinie
[BayScope Datenschutzrichtlinie](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bay-scope)

## Build-Anleitung
```bash
# FOSS Debug-APK assemblieren
./gradlew :app:assembleFossDebug

# Unit- und instrumentierte Tests ausführen
./gradlew :app:testFossDebugUnitTest
```

## Lizenz
Apache-2.0 © 2026 Northfield Software LTD.
