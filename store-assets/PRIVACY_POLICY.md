# Privacy Policy — Chettriz Smart AI Floor Planner

**Package:** com.smartaifloorplanner.app  
**Last updated:** 19 December 2026

Chettriz Smart AI Floor Planner ("the App", "we", "us") respects your privacy. The App is offline-first, with no account, no advertising and no developer-operated analytics.

## 1. Information stored on your device
- Floor plans, rooms, furniture, walls, doors, windows, labels, dimensions, floors and project names are stored locally in app-private storage.
- Trace underlay images (and the first page of any PDF floor plan you import) are copied/rendered into app-private storage and never uploaded.
- Style-palette photo analysis runs entirely on-device: the chosen photo is read locally to extract dominant colours and is not stored or transmitted by the App.
- Measurement unit preference is stored locally.
- Catalog favorites and recently used catalog items are stored locally.
- If cloud AI is enabled: provider, endpoint, model and API key are stored locally. The API key is encrypted with Android Keystore and excluded from cloud backup/device transfer.
- We do not receive or store your projects on any developer server. There are no accounts.

## 2. Internet permission and optional cloud AI
- Only used for optional cloud AI, disabled by default.
- When enabled, your chat message, up to the last 10 conversation messages, a short project summary, model name and API key are sent directly from your device to the endpoint you configured (OpenAI, OpenRouter, Groq, local Ollama, or another compatible provider).
- We do not operate a proxy and do not receive this data. The provider's privacy policy applies.
- Offline assistant works without network.

## 3. Exports and sharing
- PDF, PNG, OBJ, CSV, JSON files are created only on export/share action.
- Android 10+: saved under Downloads or Pictures in a "Chettriz Smart AI Floor Planner" folder via MediaStore.
- Older Android: app-specific external storage.
- Sharing uses Android's system share sheet.

## 4. Permissions
- Only `android.permission.INTERNET` (plus AndroidX internal signature permission).
- No location, camera, microphone, contacts, calendar, SMS, call log or broad storage permissions.

## 5. Ads, analytics, tracking
- No ads, IAP, paywalls, analytics SDKs, crash SDKs or advertising ID usage.
- We do not sell or share personal data.

## 6. Retention and deletion
- Data stays on device until you delete it, clear app storage or uninstall the App.
- Uninstalling removes local projects, settings and stored API key.

## 7. Children's privacy
General home-design tool, not directed at children under 13. We do not knowingly collect children's personal information.

## 8. Security
App-private storage; API keys encrypted with Android Keystore AES-GCM and excluded from backup/transfer; remote connections use HTTPS. Local Ollama on localhost may use HTTP on-device.

## 9. Changes
Updates will be posted on this page with a new "Last updated" date.

## 10. Contact
For privacy questions, support, comments or feedback, contact **dethlive@gmail.com**.
