# BayScope Privacy Policy

**Effective Date:** December 2026  
**Developer:** Northfield Software LTD (Maani Singh)  
**Address:** 89 Queens Head Road, Birmingham, United Kingdom  
**Contact:** maanindersinghsidhu@gmail.com  
**Package ID:** `com.northfield.bayscope`

## 1. Offline-First Design & Local Data Storage
BayScope operates offline by default. SAE J2012 fault-code decoding, freeze-frame plausibility calculations, and the engine-bay visual wear atlas run entirely on your device without transmitting diagnostic entries to any server. Vehicle profiles, diagnostic sessions, and visual bay inspections are stored locally on your device using Android Room and Jetpack DataStore.

## 2. Optional AI Bay Photo Triage (Pro Tier)
When you explicitly choose to capture or pick an engine-bay image and tap **Run AI Bay Triage**, the selected photo, entered OBD-II code, freeze-frame summary, and optional observation notes are sent over TLS to Firebase AI Logic (`gemini-2.5-flash`) solely to generate diagnostic inspection recommendations. Camera and photo-picker permissions are requested only when you tap Camera or Gallery, and images are neither sold nor used by BayScope for advertising.

## 3. Optional Multi-Device Garage Sync (Pro Tier)
Signing in with Google (via Android Credential Manager) and enabling Cloud Firestore Garage Sync is strictly optional. If you choose to sign in to tenant `bay-scope-22qfd` and trigger Cloud Sync, your email address, user UID, vehicle profiles, and saved diagnostic sessions are stored in a tenant-isolated Cloud Firestore database (`bay-scope`) under your authenticated account path so you can access your garage log across devices. You can sign out at any time and continue using BayScope offline.

## 4. Google Play Billing & Subscriptions
Pro subscriptions and lifetime upgrades (`bayscope_pro_monthly`, `bayscope_pro_yearly`, `bayscope_pro_lifetime`) are processed exclusively by Google Play Billing. Northfield Software LTD never collects or stores your payment card or bank account details.

## 5. Exports, Backups, & Data Deletion
Plain-text mechanic notes, CSV logs, Mechanic Handoff PDF briefs, and JSON garage backups are created on-device only when you initiate an export. You can delete saved sessions, inspections, or local app data at any time inside the app or via Android system settings, or request deletion of cloud-synced Firestore records by emailing maanindersinghsidhu@gmail.com.

## 6. Children's Privacy & Policy Updates
BayScope is an automotive workshop tool not directed at children under 13. Updates to this policy are published at `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bay-scope`.
