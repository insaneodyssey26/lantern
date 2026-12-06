# Contributing to Lantern

Contributions are welcome. Lantern is an open-source, on-device DNS firewall and network monitor for Android licensed under GPLv3.

## Prerequisites

- Android Studio (latest stable) or JDK 17+
- Android SDK (compileSdk 37.1)

## Building & Testing

```bash
# Build debug APK
./gradlew assembleDebug

# Run unit tests
./gradlew testDebugUnitTest
```

## Project Structure

- `:app` — Application entry point, navigation (`LanternNavHost`), WorkManager sync, and baseline profiles.
- `:feature` — Jetpack Compose UI screens and ViewModels (`control`, `stats`, `settings`, `firewall`, `blocklists`, `domainrules`, `whitelist`).
- `:vpn` — Local `VpnService` tunnel, DNS packet parser/builder, DoH/DoT forwarders, and `NetworkMonitor`.
- `:domain` — Pure Kotlin models and repository interfaces.
- `:data` — Repository implementations, blocklist downloader/trie, and DNS benchmark engine.
- `:core:ui`, `:core:common`, `:core:database` — Shared Material 3 theme, config, and Room database.

## Pull Request Guidelines

- Keep changes focused and scoped to a single feature or fix.
- Follow existing Kotlin and Material 3 Compose conventions.
- Do not introduce tracking, analytics, or telemetry SDKs.
- Ensure `./gradlew testDebugUnitTest assembleDebug` passes before opening a PR.
