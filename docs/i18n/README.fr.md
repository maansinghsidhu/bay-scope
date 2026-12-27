# BayScope (`bay-scope`)

Décodez les défauts OBD-II et inspectez bougies, courroies et fuites moteur côte à côte.

## Aperçu
BayScope est un tableau de bord de commande de diagnostic automobile avancé fonctionnant hors ligne, conçu pour les mécaniciens amateurs et les professionnels d'atelier. Il associe un décodeur hors ligne robuste de codes de défaut P/B/C/U SAE J2012 à des calculs de plausibilité d'arrêt sur image (freeze-frame) et un atlas interactif d'usure du compartiment moteur.

## Fonctionnalités Clés
- **Décodeur SAE J2012 Hors Ligne** : Recherche instantanée de codes de défaut P/B/C/U avec score de gravité et classement de probabilité de cause racine sans nécessiter de connexion Internet active.
- **Calculateur de Plausibilité d'Arrêt sur Image** : Évalue les corrections de carburant STFT/LTFT, les pentes de préchauffage du liquide de refroidissement et les tensions de charge pour repérer les fuites de vide cachées ou les thermostats défectueux.
- **Atlas Moteur Interactif** : Guide visuel comparatif pour les dépôts sur isolants de bougies, le craquelage des courroies trapézoïdales/stries et l'identification des fuites de fluides colorés.
- **Journalisation de Session et Remise** : Enregistrez des sessions de diagnostic et exportez des notes de remise propres au format texte ou CSV.
- **Triage Professionnel Gemini 2.5 Flash (Niveau Pro)** : Analyse multimodale par IA des photos du compartiment moteur corrélant les codes de défaut avec l'état des bougies et des fluides.
- **Synchronisation d'Atelier Multi-Appareil** : Sauvegarde sécurisée de la flotte de véhicules via Firebase Auth (Google Sign-In) et Cloud Firestore.
- **Rapports Pro pour Mécaniciens** : Générez des rapports PDF complets combinant la télémétrie OBD en direct et des photos annotées d'inspection du compartiment moteur.

## Architecture et Pile Technique
- **Interface** : Jetpack Compose, Material 3, typographie Barlow Condensed & JetBrains Mono, prise en charge edge-to-edge.
- **Architecture** : MVVM propre, Coroutines & Flow Kotlin, base de données locale Room, préférences DataStore.
- **Variantes Doubles** : `foss` (100 % open source, zéro traqueur/binaire propriétaire) et `play` (Google Play Billing v8, Firebase Auth, Gemini AI).

## Politique de Confidentialité
[Politique de Confidentialité BayScope](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bay-scope)

## Instructions de Compilation
```bash
# Compiler l'APK de débogage FOSS
./gradlew :app:assembleFossDebug

# Exécuter les tests unitaires et instrumentés
./gradlew :app:testFossDebugUnitTest
```

## Licence
Apache-2.0 © 2026 Northfield Software LTD.
