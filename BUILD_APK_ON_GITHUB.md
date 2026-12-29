# Build Magic Lock APK on GitHub Actions

This repo includes `.github/workflows/android-apk.yml` so you can compile and download the **Magic Lock Android APK** straight from GitHub without installing Android Studio locally.

## Steps
1. **Push this project to GitHub** (use the Push to GitHub button in AI Studio chat).
2. *(Optional for live Gemini AI in CI APKs)* Go to **GitHub Repo → Settings → Secrets and variables → Actions → New repository secret**:
   - Name: `GOOGLE_SERVICES_JSON`
   - Value: Paste the full contents of `app/google-services.json`.
   - *(Note: `debug.keystore` is auto-generated in CI if not provided, so builds work immediately even with zero secrets.)*
3. Go to the **Actions** tab in your GitHub repo.
4. Select **Build Magic Lock Android APK** (runs automatically on every push to `main`/`master`, or click **Run workflow**).
5. When the run finishes, scroll to **Artifacts** and download **`MagicLock-Debug-APK`**.
6. Extract the zip and install `app-debug.apk` on your Android phone.

## Optional: Signed Release APK
Add these 3 GitHub Secrets to automatically generate `MagicLock-Release-APK` as well:
- `RELEASE_KEYSTORE_BASE64` — base64-encoded `.jks` keystore (`keyAlias`: `upload`)
- `STORE_PASSWORD` — keystore password
- `KEY_PASSWORD` — key password
