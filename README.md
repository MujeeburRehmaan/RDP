# ShareKind (Resource Distribution Platform)

An Android-first community platform for sharing surplus resources. Donors can publish items with up to five PNG or JPEG photos and arrange pickup directly with recipients; there is no delivery service.

## Start locally

1. Start MySQL in the XAMPP Control Panel.
2. Run .\scripts\start-backend.ps1 from the project folder.
3. In another PowerShell window, run .\scripts\start-mobile.ps1.
4. Open http://localhost:8080/swagger-ui.html for the API.

## Android device connection

The mobile app defaults to `http://192.168.100.3:8080/api` for a phone connected to the same Wi-Fi as this development computer. Keep the backend running and install the generated release APK on that phone. For the Android emulator, build with `--dart-define=API_BASE_URL=http://10.0.2.2:8080/api` instead.

The local administrator and demo credentials are written to the ignored README.local.md. Change them before sharing this project. Normal registration can create donors and recipients only.

## Project folders

- backend: Java 21, Spring Boot REST API, MariaDB, JWT security, STOMP chat, OpenAPI, local recommendations and chatbot providers.
- mobile: Flutter Android app with secure token storage, product photo selection and upload, and REST/WebSocket client.
- docs: setup, API overview, tests, and optional integrations.
- scripts: PowerShell commands to start, test, and build.

Run .\scripts\test-all.ps1 to verify backend and mobile builds.

Optional integrations and more detailed instructions are in docs/SETUP.md.

## Free cloud deployment

See [deploy/README.md](deploy/README.md) for the single-server deployment setup, persistent MariaDB and upload storage, HTTPS, and building an APK that connects to the public API.

## Maps and AI listing drafts

Copy `mobile/maptiler.env.example.json` to `mobile/maptiler.env.json` and fill in your own MapTiler key. Use a client key suitable for distribution. The APK includes this key. Rebuild after changing it.

From the mobile directory, replace PC_IP with the backend computer's Wi-Fi IPv4 address and run:

    flutter build apk --debug --dart-define-from-file=maptiler.env.json --dart-define=API_BASE_URL=http://PC_IP:8080/api

Recipients can open Google Maps for accepted requests with pickup coordinates. In-app directions use MapTiler.

For donor listing drafts on Windows, run scripts\setup-gemini.ps1 from PowerShell. It checks Google model availability and saves an encrypted key for the current Windows user. Restart scripts\start-backend.ps1 to load it. For other environments set GEMINI_API_KEY and GEMINI_MODEL on the server only. Generate with AI sends the donor's notes to Google.
