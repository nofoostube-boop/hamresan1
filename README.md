# هم‌رسان (HamResan) — Android MVP starter

Persian RTL Android app starter for a multi-messenger publishing SaaS, prioritized for:
- Eitaa
- Soroush Plus
- Rubika
- Bale

## Included
- Android Kotlin + Jetpack Compose scaffold
- Persian RTL-friendly composer/dashboard UI
- Destination selection for the four priority messengers
- Text and image URI selection (Android Photo Picker)
- API client scaffold using Retrofit
- FastAPI backend scaffold with publish endpoint and per-destination result model
- Adapter interface and mock adapters (NOT live integrations)
- Docker Compose for PostgreSQL and Redis

## Important
The included adapters are deliberately **mock adapters**. Do not treat them as live publishing.
Before production, obtain and verify each platform's official/authorized API access, credentials,
commercial-use terms, media limits, rate limits, and channel-admin permissions. Never automate
private-client login or store user passwords. Store integration secrets encrypted server-side.

## Build Android
Open `android/` in Android Studio (recent stable version), allow Gradle sync, then run `app`.

## Run backend (Python 3.11+)
```bash
cd backend
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --reload
```

Swagger docs: http://127.0.0.1:8000/docs

## MVP next steps
1. Add authentication (OAuth/JWT + tenant isolation).
2. Implement official/authorized adapters for each provider.
3. Encrypt tokens with KMS or equivalent.
4. Add durable queue, retries with idempotency, rate-limit handling.
5. Add billing, plan enforcement, audit logs, admin panel, monitoring.


## Build APK without installing Android Studio (GitHub Actions)
1. Create a GitHub account and a new repository.
2. Upload the **contents** of this project ZIP to the repository (keep `.github/workflows/android-apk.yml`).
3. Open the repository's **Actions** tab and run **Build HamResan APK** (or push to `main`).
4. When the workflow completes, open its run and download artifact `hamresan-debug-apk`.
5. Extract the artifact; install `app-debug.apk` on your Android device.

This cloud build creates a debug APK for testing. It is not a production-signed release.
