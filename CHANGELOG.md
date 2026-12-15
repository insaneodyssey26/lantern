# Changelog

All notable changes to **Lantern** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

---

## [2.3]

### Added
- **Redesigned Home Screen**: Compact power card, interactive vertical activity bars, collapsible Top Tracked Apps (with app icons and tap-to-open Insights), and a collapsible Advanced card.
- **Arrange Home**: Reorder Home screen cards by dragging or using the up/down arrows, persisted via `SettingsRepository`.
- **Share Summary Card**: Share a themed PNG summary card of blocked trackers and top tracked apps from Home or Insights.
- **App Sheet Filters**: Filter an app's queries by All, Trackers, or Clean inside Insights.
- **Baseline Profiles**: Added `:baselineprofile` module and generated baseline/startup profiles for faster cold starts.

### Fixed & Improved
- **Memory Usage (`OutOfMemoryError`)**: Reduced `BlocklistTrie` memory footprint by making leaf `children` lazy and scanning domains without temporary list allocations, plus enabled `largeHeap`.
- **Keyboard Flash on Sheet Dismiss**: Added `FLAG_ALT_FOCUSABLE_IM` to non-input `ModalBottomSheet` dialogs so Gboard doesn't flash when closing sheets.
- **Plain-English Labels & Light Mode**: Simplified technical terms across Home and Settings, and improved Light Mode card contrast.

## [2.2]

### Added
- **Per-App Firewall**: Block Wi-Fi or mobile data for individual apps right from Settings (`AppFirewallScreen`), enforced via `NetworkMonitor` and `PacketProcessor`.
- **Tracker Company Labels**: Query logs and session details now tag known tracker domains with the actual company (like Google Analytics, Meta, AppsFlyer, ByteDance, etc.).
- **Custom Private DNS**: Added a full-width DNS dropdown in Settings with a Custom DNS option for any IP, DoT hostname, or DoH URL—plus custom DNS support in the speed benchmark.
- **Native Font Size Setter**: Pick from 4 font scale presets (85% to 130%) or use the slider in Settings.
- **Ko-fi Link**: Added an optional "Support on Ko-fi" row in the About page.

### Improved
- Switched all screens to native `NavHost` predictive back transitions and removed the old `PredictiveBackContainer` wrapper.
- Sped up the splash screen exit (`400ms`) using Android's native splash transition so the logo doesn't linger on the home screen.
- Fixed keyboard flashes when closing bottom sheets and dropdowns, and fixed dropdowns reopening when tapped a second time.
- Cleaned up the Session Detail summary card and replaced `blk`/`aud` abbreviations with `blocked` and `audited`.

## [2.1]

### Added
- **Dedicated About Page**: Moved application info, update checks, diagnostics, and legal documents to a dedicated subpage from Settings.
- **On-Device Crash Diagnostics**: Built-in crash catcher storing uncaught crash logs locally with one-tap copy, email developer, and clear options.
- **In-App Legal Documents**: Clean, offline-readable Privacy Policy and Terms & Conditions sheets.
- **Expanded Expressive Color Themes**: Added Sakura (Pink), Cyan (Teal), and Citrus (Lime) Material 3 Expressive palettes with Dark, Light, and AMOLED support.
- **Horizontal Palette Picker**: Smooth scrolling carousel for color theme selection that fits screens of all sizes.

### Improved
- Cleaned up Settings screen to keep core DNS and firewall controls easily accessible.
- Refined button layout in crash reports to prevent text truncation on narrow screens.
- Updated repository links and documentation.

## [2.0-beta5]

> Final testing build before the stable release.

### Added
- **App Bypass Toggle in Query Sheets**: Easily exclude or include an app directly from its query details bottom sheet without opening Settings.
- **App Search and Filter in Insights**: Search apps by name or package, and filter by all apps, apps with trackers, or clean apps.
- **Unified About Card in Settings**: Single expandable section with links to GitHub repository, issue tracker, developer contact, and update checks.
- **One-Tap Filter Refresh**: Quick button to reload active filter lists in Settings.
- **Block Mode Information**: Informational dialog explaining blocking behavior and zero-rule filter warnings.
- **Splash Screen Haptic**: Subtle haptic feedback when entering the home screen after splash screen.

### Fixed
- Fixed layout clipping and text wrapping issues on small screen phones.
- Improved update dialog exit animation and added loading indicator when checking GitHub releases.
- Fixed outside-tap dismiss behavior on filter dropdown menus.

---

## [2.0-beta4]

### Added
- **Dual Update Channels**: Added expandable update options in Settings to check updates from either Google Play Store or GitHub Releases.

### Fixed
- Fixed an issue where the keyboard would briefly flash when closing menus or bottom sheets.

---

## [2.0-beta3]

### Added
- **DNS Speed Tester**: Test real ping and latency across Cloudflare, Quad9, Google, and AdGuard over standard UDP, DoH, or DoT with a 1-tap fastest resolver picker.
- **Pause Protection (5m / 15m / 1h)**: Temporarily pause blocking without disconnecting your VPN tunnel.
- **Quick Settings Tile**: Toggle protection directly from your notification shade.
- **Notification Pause Timer**: View remaining pause time in the notification bar and resume anytime with one tap.

---

## [2.0-beta2]

### Added
- **Multi-List Protection Feeds**: Ability to enable and combine multiple curated blocklists simultaneously:
  - **StevenBlack Unified** (Adware + Malware)
  - **OISD Small** (High-compatibility ad and telemetry protection)
  - **HaGeZi Threat Intelligence (TIF Mini)** (Malware and zero-day protection)
  - **AdGuard DNS Filter** (Official mobile tracking & analytics filter)
  - **AdAway OEM Feeds** (Device tracking & diagnostics suppression)
- **Custom Community Feeds**: Add any custom remote hosts or AdGuard-format filter URL with streaming download, validation, and dynamic in-memory hot-swapping.
- **One-Tap Safe Baseline**: Quick action to apply an optimal privacy baseline without breaking common websites.
- **Upstream Maintainer Attribution**: Direct repository source links and maintainer credits for all bundled feeds.
- **Smart Background Sync**: WorkManager periodic sync scheduled to automatically refresh active filter feeds on unmetered Wi-Fi and safe battery levels.
- **Grouped What's New Changelog**: Version history viewer preserving milestones and feature additions across releases.

---

## Lantern 2.0 - (Rebranded from Vigil-1.0)

### In-App GitHub Updater & What's New
- **In-App GitHub Updater**: Built-in release check and APK downloader utilizing GitHub Releases API with streaming progress, SHA/integrity checks, and native Android `PackageInstaller` integration via `FileProvider`.
- **Material 3 Expressive Squiggly Loader**: Integrated `CircularWavyProgressIndicator` with indeterminate wave animations during update checks and determinate progress during downloads.
- **What's New Release Showcase**: Material 3 Expressive bottom sheet detailing major features and release highlights with adaptive chip tags that never wrap or overflow across form factors.

### Rebranding & Architecture Overhaul
- **Project Renaming**: Rebranded from **Vigil** to **Lantern**, migrating the core Android application ID and package namespaces from `com.masum.vigil` to `com.masum.lantern`.
- **Dual Build Variant Isolation**: Configured independent debug and release builds:
  - **Debug**: `com.masum.lantern.debug` (`"Lantern (Debug)"`), allowing continuous development and live device testing alongside production builds without overwrite.
  - **Release**: `com.masum.lantern` (`"Lantern"`).
  - Dynamically scoped broadcast intents (`${applicationId}.action.STOP_VPN`, `${applicationId}.action.TOGGLE_SHIELD`) and `FileProvider` authorities to ensure strict component and IPC isolation.
- **Licensing & Privacy**: Formally adopted the [GNU General Public License v3.0 (GPLv3)](LICENSE) and published a zero-telemetry, 100% on-device [Privacy Policy](PRIVACY.md).

### Networking, VPN & DNS Engine
- **Active Sinkhole & Passive Audit**: Dual firewall operation modes:
  - **Block Trackers**: Proactively synthesizes immediate `0.0.0.0` or `NXDOMAIN` responses for known tracking, ad, and malware domains.
  - **Audit Only**: Passively inspects and logs network telemetry without dropping queries.
- **Encrypted DNS Transports**:
  - **DNS-over-HTTPS (DoH - RFC 8484)**: HTTP/2 wire-format payload framing over TLS 443 with custom `Lantern-Android-DoH` User-Agent.
  - **DNS-over-TLS (DoT - RFC 7858)**: 2-byte length-prefixed raw wire format over TLS 853.
  - Supported upstream resolvers: Cloudflare, Quad9, Google DNS, with hardcoded bootstrap IPs to prevent recursive DNS deadlock.
- **TTL Response Cache & Protected Sockets**:
  - Thread-safe 2,048-entry in-memory DNS cache honoring original record TTLs to eliminate redundant upstream round-trips.
  - Protected socket pool isolating upstream queries from entering the local VPN loop.
- **App-Level Socket Attribution**: Real-time `/proc/net/udp` socket mapping linking every DNS packet to its originating application UID, package name, and app icon.
- **OTA Blocklist Synchronizer**: Built-in background rule updater fetching over 80,000+ curated hosts from [StevenBlack/hosts](https://github.com/StevenBlack/hosts) with HTTP ETag caching and atomic Room database persistence.
- **Reverse-Label Suffix Trie**: In-memory radix trie providing sub-millisecond ($O(k)$) domain classification without regex performance overhead.

### UI & Expressive Design
- **Material 3 Expressive Design System**:
  - Custom floating capsule dock navigation with fluid indicator expansion and tactile feedback.
  - Calibrated typography powered by **Google Sans Flex** variable font.
  - AMOLED Pure Black mode and calibrated dark/light palette tokens.
  - Radar-inspired hero telemetry visualizer with dynamic status waves.
  - Connected button switchers and split-button controls.
- **Animated Gate Splash Screen**:
  - Custom hardware-accelerated Animated Vector Drawable (`avd_lantern_splash.xml`) featuring an animated gate opening glyph, settling dot, and smooth brand reveal.
  - System splash integration via `androidx.core:core-splashscreen` with post-reveal hold condition.
  - Density-specific launcher mipmaps, adaptive vector icons, and themed monochrome icon support.
- **Interactive Telemetry Dashboard**:
  - Contextual navigation clicking on blocked trackers, clean queries, and total inquiries navigating directly to pre-filtered traffic stream views.
  - Radial gauges and statistics breakdown pager.
- **Predictive Back Gestures & Motion**:
  - Predictive back animation container tracking 1:1 finger swipe gestures with dynamic corner rounding, scale transforms, and depth elevation.
  - Coordinated container scale-in and slide transitions between tabs and sub-screens.
- **Edge-to-Edge System Bar Synchronization**:
  - Seamless edge-to-edge layout across Android 10 to 16.
  - Disabled navigation bar contrast scrim (`isNavigationBarContrastEnforced = false`) for completely transparent navigation bars in light and dark modes.

### Forensics, Rules & Management
- **Forensic Data Export**: RFC 4180 compliant CSV export of query logs with automated escaping and secure system share sheet integration via Android `FileProvider`.
- **Custom Domain Rules**: Per-domain custom user allowlist and blocklist rules manageable directly from traffic feed inspection sheets or the dedicated rules dashboard.
- **Kernel-Level App Whitelist**: Granular per-application bypass (`VpnService.Builder.addDisallowedApplication`) routing trusted applications (e.g., banking, VoIP) directly through the physical network interface.
- **Persistent Notification with Quick Actions**: Low-overhead notification with live query and block counters, real-time percentage indicators, and quick `Stop` / `Toggle Mode` remote actions using `goAsync()`.
- **Editorial Onboarding & Spotlight Tour**: First-run walkthrough highlighting key firewall controls and onboarding introduction for new users.

### Performance & Testing
- **Compilation & Shrinking**: Full R8 code shrinking and resource optimization rules configured for Android Gradle Plugin 8.9+.
- **Comprehensive Test Suite**:
  - Robolectric and JUnit unit test suites covering ViewModels, repositories, Room DAOs, and domain use cases.
  - On-device instrumentation test harness verifying Compose navigation and backstack flows.

---

## [1.0.0] - 2026-06-23 - Vigil 1.0

### Added
- **Initial Release of Vigil**: First public version of the on-device Android DNS traffic monitor and firewall (`com.masum.vigil`).
- **Core VPN Interception**: Local `VpnService` tunnel intercepting UDP port 53 DNS packets.
- **On-Device Tracker Detection**: Bundled StevenBlack hosts blocklist for detecting tracking and ad queries.
- **Traffic Stream & History**: Real-time DNS query feed with app attribution, installed package icons, and Room database persistence.
- **Statistics Dashboard**: Visual breakdown of total requests, blocked trackers, and top querying applications.
- **Basic Configuration**: Settings screen with theme selection, upstream DNS selection, and log clearing.
