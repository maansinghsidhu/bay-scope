# Informativa sulla Privacy di BayScope

**Data di Entrata in Vigore:** Dicembre 2026  
**Sviluppatore:** Northfield Software LTD (Maani Singh)  
**Indirizzo:** 89 Queens Head Road, Birmingham, Regno Unito  
**Contatto:** maanindersinghsidhu@gmail.com  
**ID Pacchetto:** `com.northfield.bayscope`

## 1. Progettazione Offline e Archiviazione Locale dei Dati
BayScope opera offline per impostazione predefinita. La decodifica dei codici di guasto SAE J2012, i calcoli di plausibilità dei fermoimmagine e l'atlante visivo dell'usura del motore vengono eseguiti interamente sul tuo dispositivo senza trasmettere dati diagnostici ad alcun server. I profili dei veicoli, le sessioni di diagnostica e le ispezioni visive sono archiviati localmente sul dispositivo utilizzando Android Room e Jetpack DataStore.

## 2. Triage Motore IA Opzionale (Livello Pro)
Quando scegli esplicitamente di catturare o selezionare un'immagine del vano motore e tocchi **Esegui Triage IA**, la foto selezionata, il codice OBD-II inserito, il riepilogo del fermoimmagine e le note di osservazione opzionali vengono inviati tramite TLS a Firebase AI Logic (`gemini-2.5-flash`) esclusivamente per generare raccomandazioni di ispezione diagnostica. Le autorizzazioni per fotocamera e galleria vengono richieste solo quando tocchi Fotocamera o Galleria, e le immagini non vengono né vendute né utilizzate da BayScope per scopi pubblicitari.

## 3. Sincronizzazione Officina Multi-Dispositivo Opzionale (Livello Pro)
L'accesso con Google (tramite Android Credential Manager) e l'abilitazione della Sincronizzazione Cloud Firestore sono rigorosamente opzionali. Se scegli di accedere al tenant `bay-scope-22qfd` e di avviare la sincronizzazione cloud, il tuo indirizzo email, l'UID utente, i profili dei veicoli e le sessioni di diagnostica salvate vengono archiviati in un database Cloud Firestore isolato per tenant (`bay-scope`) sotto il percorso del tuo account autenticato, in modo da poter accedere al registro della tua officina su più dispositivi. Puoi disconnetterti in qualsiasi momento e continuare a usare BayScope offline.

## 4. Google Play Billing e Abbonamenti
Gli abbonamenti Pro e gli aggiornamenti a vita (`bayscope_pro_monthly`, `bayscope_pro_yearly`, `bayscope_pro_lifetime`) sono gestiti esclusivamente da Google Play Billing. Northfield Software LTD non raccoglie né memorizza mai i dati della tua carta di pagamento o del tuo conto bancario.

## 5. Esportazioni, Backup ed Eliminazione dei Dati
Note d'officina in formato testo, registri CSV, report PDF per meccanici e backup JSON vengono creati sul dispositivo solo quando avvii un'esportazione. Puoi eliminare le sessioni salvate, le ispezioni o i dati locali dell'app in qualsiasi momento all'interno dell'app o tramite le impostazioni di sistema Android, oppure richiedere l'eliminazione dei record sincronizzati sul cloud inviando un'e-mail a maanindersinghsidhu@gmail.com.

## 6. Privacy dei Minori e Aggiornamenti della Politica
BayScope è uno strumento per officine automobilistiche non rivolto a minori di 13 anni. Gli aggiornamenti di questa informativa sono pubblicati su `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bay-scope`.
