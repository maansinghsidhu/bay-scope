# BayScope (`bay-scope`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #16 of 150 (Wave 1 · Position #16/30)
- **Package ID:** `com.northfield.bayscope`
- **Google Play Title (`<= 30` chars):** `BayScope: OBD2 & Engine Check`
- **Cluster & Pillar:** `B3` — Home Defect, Mechanical, Agronomy, Weld & Surface AI Visual Troubleshooters (Pillar B — Multimodal AI Scanner, Vision, Audio & Document Studios)
- **Research Rubric Score:** **93/100**
- **Firebase Blaze Project:** `fleet-02-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `bay-scope-22qfd`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `bay-scope`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bay-scope`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Decode OBD-II faults and inspect spark plugs, belts, and engine leaks side by side.
- **Competitor Gap Verified:** Play Store OBD-II apps trigger widespread complaints for locking basic fault explanations and diagnostic steps behind $50+/year subscriptions or proprietary dongles, dropping Bluetooth mid-scan, and offering zero physical engine-bay wear reference for spark plugs, belts, hoses, or fluid leaks.
- **Primary ASO Keyword:** `obd2 fault code guide`
- **Secondary ASO Keywords:** `spark plug wear chart`, `engine leak diagnostic`, `check engine helper`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Live Diagnostic Command Deck**
- **Design Archetype:** Garage Oscilloscope & Workshop Reference
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F3F4F6` · Dark Surface: `#101214`
  - Primary Accent: `#E07A16` · Secondary Accent: `#2D7D9A`
- **Typography Pairing:** Barlow Condensed (DTC Headers) + JetBrains Mono (PID & Freeze-Frame Values) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive Engine-Bay Leak-Color & Spark-Plug Insulator Comparator (radial fluid-viscosity/color wheel + electrode deposit visual matcher)
- **Native Android Superpower:** Quick Settings Tile ('Quick DTC Lookup') & Home-Screen OBD-II Glance Widget
- **Permissions Policy:** `android.permission.CAMERA`

## 3. Core Pure-Kotlin Domain Engine
Offline SAE J2012 P/B/C/U fault-code decoder paired with freeze-frame plausibility rules (LTFT/STFT lean-rich trim thresholds, ECT thermostat warm-up slope, charging voltage windows) and deterministic visual fault trees for spark-plug fouling, serpentine belt cracking, and colored fluid leaks.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- Complete offline SAE J2012 P/B/C/U OBD-II fault code decoder and likely-cause probability ranking with zero ads or login wall
- Interactive freeze-frame fuel-trim (STFT/LTFT) & coolant-plausibility calculator for DIY triage
- Visual engine-bay wear atlas covering spark-plug deposit reads, serpentine belt rib cracks, and leak-fluid color ID
- Single-vehicle diagnostic session log with plain-text & CSV mechanic handoff note export

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`bayscope_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`bayscope_pro_yearly`): `$34.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`bayscope_pro_lifetime`): `$69.99`
- **Pro Features:**
- Gemini 2.5 Flash multimodal correlation of OBD-II codes/freeze-frames with engine-bay wear & leak photos
- Multi-device garage backup & sync via Firebase Auth (Google Sign-In) and Cloud Firestore
- Branded Mechanic Handoff PDF brief combining DTC freeze-frame telemetry with annotated bay photos
- Multi-vehicle garage fleet history with recurring code correlation and custom PID threshold presets
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Gemini 2.5 Flash multimodal diagnostic correlating pasted OBD-II DTC + freeze-frame trims with engine-bay photos (spark-plug insulator deposits, belt rib glazing, coolant/oil seepage) into ranked inspection checks.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`users/{uid}/vehicles`, `users/{uid}/dtc_sessions`, `users/{uid}/bay_inspections`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `backend-resilience`
- `android-qa-testing`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-offline-dtc-lookup-and-fuel-trim.yaml`
- `.maestro/02-spark-plug-and-leak-visual-check.yaml`
- `.maestro/03-pro-ai-bay-triage-and-sync.yaml`
