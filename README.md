# Nexus Linux One-Tap

Nexus Linux One-Tap is an Android ARM64-focused QEMU virtual-machine launcher built from the Vectras VM Community Edition.

## Project status

This repository is in active adaptation. The current work focuses on making the Community Edition runtime reliable on Android ARM64 devices and preparing a streamlined Debian desktop launch flow.

**Important:** a successful Android APK build does not by itself prove that a guest operating system boots or performs well. Device-level boot testing is a separate milestone.

## Intended experience

- Launch a genuine QEMU virtual machine locally on Android; this is not a PRoot-only Linux session.
- Target ARM64 guest systems, beginning with Debian ARM64.
- Provide persistent virtual disk storage.
- Simplify first-time setup and VM launch with sensible defaults.
- Preserve user control over memory, CPU, storage, and display settings.

## Current foundation

- Based on Vectras VM Community Edition.
- QEMU runtime is delivered through the project's Alpine/PROOT environment.
- ARM64 QEMU selection is supported by the upstream VM manager.
- The project retains the upstream GPL-2.0 license; see [LICENSE](LICENSE).

## Build

The Android project uses the Gradle wrapper and Java 21. GitHub Actions is configured for a manual build. The release workflow may require repository-specific configuration; do not add signing keys, service-account files, or other secrets to source control.

For local builds:

```sh
./gradlew :app:assembleDebug
```

## Roadmap

1. Correct architecture-aware QEMU runtime validation.
2. Produce a clean ARM64 APK build.
3. Verify Debian ARM64 boot on physical Android hardware.
4. Package a tested Debian + XFCE disk image.
5. Add a one-tap launch preset with persistent storage and safe resource defaults.

## Upstream and licensing

This project is derived from [Vectras VM Android](https://github.com/xoureldeen/Vectras-VM-Android). Preserve its copyright notices, GPL-2.0 terms, and third-party component licenses. Changes in this fork remain subject to the applicable license.
