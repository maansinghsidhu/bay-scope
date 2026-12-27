# BayScope Datenschutzrichtlinie

**Gültig ab:** Dezember 2026  
**Entwickler:** Northfield Software LTD (Maani Singh)  
**Adresse:** 89 Queens Head Road, Birmingham, Vereinigtes Königreich  
**Kontakt:** maanindersinghsidhu@gmail.com  
**Paket-ID:** `com.northfield.bayscope`

## 1. Offline-First-Design &amp; Lokale Datenspeicherung
BayScope arbeitet standardmäßig offline. Die SAE-J2012-Fehlercode-Decodierung, Freeze-Frame-Plausibilitätsberechnungen und der visuelle Motorraum-Verschleißatlas laufen vollständig auf Ihrem Gerät, ohne Diagnosedaten an Server zu übertragen. Fahrzeugprofile, Diagnosesitzungen und visuelle Motorinspektionen werden lokal auf Ihrem Gerät mithilfe von Android Room und Jetpack DataStore gespeichert.

## 2. Optionale KI-Motorraum-Triage (Pro-Stufe)
Wenn Sie sich ausdrücklich dafür entscheiden, ein Motorraumbild aufzunehmen oder auszuwählen und auf **KI-Triage ausführen** tippen, werden das ausgewählte Foto, der eingegebene OBD-II-Code, die Freeze-Frame-Zusammenfassung und optionale Beobachtungsnotizen per TLS an Firebase AI Logic (`gemini-2.5-flash`) gesendet, ausschließlich um Diagnoseinspektionsempfehlungen zu generieren. Kamera- und Fotoberechtigungen werden nur angefordert, wenn Sie auf Kamera oder Galerie tippen, und Bilder werden weder verkauft noch von BayScope für Werbung verwendet.

## 3. Optionale Multi-Device-Garagensynchronisierung (Pro-Stufe)
Die Anmeldung mit Google (über den Android Credential Manager) und die Aktivierung der Cloud Firestore-Garagensynchronisierung sind streng optional. Wenn Sie sich dafür entscheiden, sich beim Mandanten `bay-scope-22qfd` anzumelden und die Cloud-Synchronisierung zu starten, werden Ihre E-Mail-Adresse, Benutzer-UID, Fahrzeugprofile und gespeicherten Diagnosesitzungen in einer mandantenisolierten Cloud Firestore-Datenbank (`bay-scope`) unter Ihrem authentifizierten Konto gespeichert, damit Sie von verschiedenen Geräten aus auf Ihr Werkstattprotokoll zugreifen können. Sie können sich jederzeit abmelden und BayScope weiterhin offline nutzen.

## 4. Google Play Billing &amp; Abonnements
Pro-Abonnements und lebenslange Upgrades (`bayscope_pro_monthly`, `bayscope_pro_yearly`, `bayscope_pro_lifetime`) werden ausschließlich über Google Play Billing abgewickelt. Northfield Software LTD erfasst oder speichert niemals Ihre Zahlungskartendaten oder Bankverbindungen.

## 5. Exporte, Backups &amp; Datenlöschung
Klartext-Mechanikernotizen, CSV-Protokolle, Mechaniker-Handbuch-PDF-Berichte und JSON-Garagen-Backups werden nur dann auf dem Gerät erstellt, wenn Sie einen Export veranlassen. Sie können gespeicherte Sitzungen, Inspektionen oder lokale App-Daten jederzeit in der App oder über die Android-Systemeinstellungen löschen oder die Löschung in der Cloud synchronisierter Datensätze per E-Mail an maanindersinghsidhu@gmail.com anfordern.

## 6. Datenschutz für Kinder &amp; Richtlinienaktualisierungen
BayScope ist ein Kfz-Werkzeug, das sich nicht an Kinder unter 13 Jahren richtet. Aktualisierungen dieser Richtlinie werden unter `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bay-scope` veröffentlicht.
