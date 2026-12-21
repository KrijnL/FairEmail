# Tide for Android

Tide is an unofficial FairEmail fork. Fresh installs start in dark mode. The first build focuses on the standard inbox layout, message reading and setup. Existing mail transport, privacy settings and purchase checks are inherited from FairEmail.

## Build a preview

Use JDK 21 and point ANDROID_HOME to an Android SDK with platform 37.0, NDK 27.3.13750724 and CMake 3.22.1. From the repository root run

```sh
./gradlew :app:assembleGithubDebug
```

This produces a debuggable APK for ARM and x86 devices. Its package is `eu.faircode.email.debug`. It can coexist with stable FairEmail. Use test accounts for the preview.

## Google OAuth

Register this build as an [Android OAuth client](https://developers.google.com/workspace/guides/create-credentials) using its application ID and signing certificate SHA-1. Run `apksigner verify --print-certs Tide.apk` to find the fingerprint for your APK. A different signing key requires a new registration.

Configure the [consent screen](https://developers.google.com/workspace/guides/configure-oauth-consent) and request [Gmail IMAP and SMTP access](https://developers.google.com/workspace/gmail/imap/xoauth2-protocol) with the scope `https://mail.google.com/`. For an external app in testing, add the Google account as a test user. A Workspace administrator may need to allow the app.

On an Android device with Google Play services, open **Settings → Main → Wizard → Sign in with Google**. Enter the sender name, select the on-device Google account and approve access. Android supplies OAuth tokens. No Google account password or client secret goes into Tide.

## Migadu and catch-all replies

1. Configure [catch-all delivery and Wildcard Sending](https://www.migadu.com/guides/wildcard/) for a domain where you control all addresses.
2. Open **Settings → Main → Wizard → Migadu** and enter your mailbox address and mailbox password. Enable **Reply from the address that received the message** for this mailbox. Use Check and then Save. This uses the [Migadu TLS endpoints](https://www.migadu.com/guides/) even if the domain still points to Google.
3. For an existing identity, leaving the option unchecked preserves its current alias settings. To disable a previously configured catch-all, clear the username pattern and disable username editing in advanced identity settings.
4. Send a new message to a previously unused alias. Verify the From field in a reply and check the delivered address at the other end. Repeat with Gmail. If the original recipient is absent from forwarded or Bcc headers, the client may be unable to infer the alias.
