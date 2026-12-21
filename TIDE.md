# Tide for Android

Tide is an unofficial FairEmail fork. Fresh installs start in dark mode. The first build focuses on the standard inbox layout, message reading and setup. Existing mail transport, privacy settings and purchase checks are inherited from FairEmail.

## Build a preview

Use JDK 21 and point ANDROID_HOME to an Android SDK with platform 37.0, NDK 27.3.13750724 and CMake 3.22.1. From the repository root run

```sh
./gradlew :app:assembleGithubDebug
```

This produces a debuggable APK for ARM and x86 devices. Its package is `eu.faircode.email.debug`. It can coexist with stable FairEmail. Use test accounts for the preview.

## Check catch-all replies

1. On a domain you control, configure both [Migadu wildcard sending](https://www.migadu.com/guides/wildcard/) and catch-all delivery. Authenticate with the mailbox credentials.
2. In [advanced identity settings](https://github.com/M66B/FairEmail/blob/master/FAQ.md#faq34), enable username editing and enter `.*` for the username pattern only if every address on that domain belongs to you.
3. Send a new message to a previously unused alias. Tap Reply and verify From before sending. Check the delivered From address at the other end.
4. Repeat with a second alias, then with a separate Gmail account. Verify Gmail replies use the Gmail identity. A custom build may need a Google app password if the account supports it.
5. Check forwarded and Bcc mail separately. If the original recipient is absent from the message headers, the client may be unable to infer the alias.
