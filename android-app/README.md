# Morrow for Android

Morrow is a local-first personal hub for saved memories, AI chat, and reusable automations. It is a standalone Kotlin/Jetpack Compose sample alongside the Python SDK; it does not change the SDK package.

## Run

Open `android-app` in Android Studio and run the `app` configuration. The project uses JDK 17 and Android SDK 35. Memories and automation definitions are stored on-device.

## AI backend

Set an HTTPS server URL in **Settings → AI server**. Morrow sends `POST <server-url>/v1/chat` with:

```json
{
  "message": "the user's prompt",
  "memories": ["up to 50 saved memory strings"]
}
```

The server should return `{"reply":"..."}`. Configure authentication and access controls on the server; do not embed a private model API key in the Android app. Until a server is configured, chat and automation execution remain unavailable. Automations can be created and enabled locally, but this first version does not run them on a schedule.

## OneDrive

Memories currently remain on-device. OneDrive sync needs a Microsoft Entra public-client app registration (client ID and native redirect URI) and Graph `Files.ReadWrite.AppFolder` permission. Those values are not present in this repository, so sync is not activated; no account or credential is assumed.
