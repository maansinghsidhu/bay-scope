# Politique de Confidentialité de BayScope

**Date d'entrée en vigueur :** Décembre 2026  
**Développeur :** Northfield Software LTD (Maani Singh)  
**Adresse :** 89 Queens Head Road, Birmingham, Royaume-Uni  
**Contact :** maanindersinghsidhu@gmail.com  
**ID de Package :** `com.northfield.bayscope`

## 1. Conception Hors Ligne et Stockage Local des Données
BayScope fonctionne hors ligne par défaut. Le décodage des codes de défaut SAE J2012, les calculs de plausibilité d'arrêt sur image et l'atlas visuel d'usure du moteur s'exécutent entièrement sur votre appareil sans transmettre de données de diagnostic à un serveur. Les profils de véhicules, sessions de diagnostic et inspections visuelles sont stockés localement sur votre appareil à l'aide d'Android Room et Jetpack DataStore.

## 2. Triage Moteur par IA Optionnel (Niveau Pro)
Lorsque vous choisissez explicitement de capturer ou de sélectionner une image du compartiment moteur et appuyez sur **Exécuter le Triage IA**, la photo sélectionnée, le code OBD-II saisi, le résumé d'arrêt sur image et les notes d'observation optionnelles sont envoyés via TLS à Firebase AI Logic (`gemini-2.5-flash`) uniquement pour générer des recommandations d'inspection de diagnostic. Les autorisations de caméra et de sélection de photos ne sont demandées que lorsque vous touchez Caméra ou Galerie, et les images ne sont ni vendues ni utilisées par BayScope à des fins publicitaires.

## 3. Synchronisation d'Atelier Multi-Appareil Optionnelle (Niveau Pro)
Se connecter avec Google (via Android Credential Manager) et activer la synchronisation Cloud Firestore est strictement optionnel. Si vous choisissez de vous connecter au locataire `bay-scope-22qfd` et de déclencher la synchronisation cloud, votre adresse e-mail, votre UID utilisateur, vos profils de véhicules et vos sessions de diagnostic enregistrées sont stockés dans une base de données Cloud Firestore isolée par locataire (`bay-scope`) sous le chemin de votre compte authentifié afin que vous puissiez accéder au journal de votre atelier sur plusieurs appareils. Vous pouvez vous déconnecter à tout moment et continuer à utiliser BayScope hors ligne.

## 4. Google Play Billing et Abonnements
Les abonnements Pro et les mises à niveau à vie (`bayscope_pro_monthly`, `bayscope_pro_yearly`, `bayscope_pro_lifetime`) sont traités exclusivement par Google Play Billing. Northfield Software LTD ne collecte ni ne stocke jamais les détails de votre carte bancaire ou de votre compte.

## 5. Exportations, Sauvegardes et Suppression des Données
Les notes d'atelier en texte brut, les journaux CSV, les rapports PDF pour mécaniciens et les sauvegardes JSON sont créés sur l'appareil uniquement lorsque vous initiez une exportation. Vous pouvez supprimer les sessions enregistrées, les inspections ou les données locales de l'application à tout moment dans l'application ou via les paramètres du système Android, ou demander la suppression des enregistrements synchronisés dans le cloud en envoyant un e-mail à maanindersinghsidhu@gmail.com.

## 6. Confidentialité des Enfants et Mises à Jour de la Politique
BayScope est un outil d'atelier automobile non destiné aux enfants de moins de 13 ans. Les mises à jour de cette politique sont publiées sur `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bay-scope`.
