# Saathi — Your Digital Safety Companion

**PromptWars × Quad Bengaluru | Fraud Shield | The Hook | Digital arrest scams**

Saathi is an Android-first prototype designed to protect elderly and non-technical users from digital arrest scams without asking them to open a separate scanner. With notification permission, it examines available message notification text and automatically warns when multiple local manipulation indicators match.

## Implemented and tested

- Native Android application (Kotlin / Jetpack Compose, package `com.saathi`).
- NotificationListenerService for supported messaging apps.
- Local rule-based detection, risk severity and warning signs.
- Automatic safety notification with practical guidance.
- FastAPI backend using Gemini structured scam analysis.
- Android-to-backend integration tested using a fixed fictional demonstration message over ADB reverse.
- Browser companion: an interactive local rule-based demonstration, not live Gemini or device monitoring.

## Get started

Open the repository's **Releases** page to download the APK once it is published. Install only on a consenting test Android device, grant Guardian Access and Safety Alerts, and send a fictional message from another account while the messaging app is in the background.

For a source build, open the repository in Android Studio and run `gradlew.bat assembleDebug` on Windows. The APK is at `app/build/outputs/apk/debug/app-debug.apk`.

## Architecture

```text
Supported notification → Android notification listener → Offline rules → Safety alert
                                      └── Fixed demo trigger → FastAPI → Gemini → AI alert
```

## Run the AI demo locally (Windows CMD)

```cmd
cd backend
python -m venv .venv
.venv\Scripts\python.exe -m pip install -r requirements.txt
set "GEMINI_API_KEY=YOUR_OWN_KEY"
.venv\Scripts\python.exe -m uvicorn main:app --host 127.0.0.1 --port 8000
```

Use a separate terminal with Android SDK platform tools available: `adb reverse tcp:8000 tcp:8000`. Keep the phone connected. The debug build uses local HTTP; a production deployment would require HTTPS, user consent, authentication and further privacy controls. Never commit an API key.

Send this exact fictional test notification:

> SAATHI DEMO: You are under investigation. Transfer money immediately. Do not tell your family.

The offline prototype produced HIGH (75/100) and the Gemini test produced CRITICAL with five indicators on a physical Android phone. These are observations from one demo, not measured accuracy or guaranteed outcomes.

The browser companion can be opened at the GitHub Pages site configured for this repository (`docs/index.html`). It mirrors the offline detection rules and supports benign and suspicious examples. It does not send message text to a server.

## Limitations and future scope

- Notification content depends on Android permissions and the originating app. No live phone-call interception or payment blocking.
- Rule scores are heuristics, not scam probabilities. False positives and false negatives are possible.
- Gemini is currently a fixed-sample development demonstration, not automatic cloud analysis of private messages.
- DNS blocking, network threat fusion and Family Guardian are planned, not implemented.
- If the backend is unavailable, the offline detector remains active.

**Saathi's mission:** protection should reach the person before an irreversible decision is made.
