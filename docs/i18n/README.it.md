# BayScope (`bay-scope`)

Decodifica guasti OBD-II e ispeziona candele, cinghie e perdite del motore fianco a fianco.

## Panoramica
BayScope è una console di comando per la diagnostica automobilistica avanzata che funziona offline, progettata per meccanici hobbisti e professionisti d'officina. Unisce un robusto decodificatore offline di codici di guasto P/B/C/U SAE J2012 con calcoli di plausibilità dei fermoimmagine (freeze-frame) e un atlante interattivo dell'usura del vano motore.

## Funzionalità Principali
- **Decoder SAE J2012 Offline**: Ricerca istantanea di codici di guasto P/B/C/U con punteggio di gravità e ranking di probabilità della causa principale, senza richiedere una connessione internet attiva.
- **Calcolatore di Plausibilità del Fermoimmagine**: Valuta i correttori di carburante STFT/LTFT, le pendenze di riscaldamento del liquido di raffreddamento e le tensioni di carica per individuare perdite di vuoto nascoste o termostati difettosi.
- **Atlante Motore Interattivo**: Guida visiva comparativa per depositi sugli isolanti delle candele, screpolature delle cinghie trapezoidali/servizi e identificazione di perdite di fluidi colorati.
- **Registrazione Sessioni e Consegna**: Registra sessioni di diagnostica ed esporta note di consegna pulite in formato testo o CSV.
- **Triage Professionale Gemini 2.5 Flash (Livello Pro)**: Analisi multimodale IA delle foto del vano motore che correla i codici di guasto con lo stato di candele e fluidi.
- **Sincronizzazione Officina Multi-Dispositivo**: Backup sicuro della flotta di veicoli tramite Firebase Auth (Google Sign-In) e Cloud Firestore.
- **Report Pro per Meccanici**: Genera report PDF completi che combinano la telemetria OBD in tempo reale con foto annotate di ispezione del vano motore.

## Architettura e Stack Tecnologico
- **Interfaccia**: Jetpack Compose, Material 3, tipografia Barlow Condensed & JetBrains Mono, supporto edge-to-edge.
- **Architettura**: MVVM pulito, Coroutines & Flow Kotlin, database locale Room, preferenze DataStore.
- **Doppie Varianti**: `foss` (100% open source, zero tracker/binari proprietari) e `play` (Google Play Billing v8, Firebase Auth, Gemini AI).

## Politica sulla Riservatezza (Privacy Policy)
[Informativa sulla Privacy di BayScope](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bay-scope)

## Istruzioni di Compilazione
```bash
# Compilare l'APK di debug FOSS
./gradlew :app:assembleFossDebug

# Eseguire test unitari e instrumentati
./gradlew :app:testFossDebugUnitTest
```

## Licenza
Apache-2.0 © 2026 Northfield Software LTD.
