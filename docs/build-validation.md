# Nexus Linux One-Tap build validation

The `nexus-access-check` branch uses `.github/workflows/android.yml` to build a universal Android debug APK with `:app:assembleDebug`.

Expected artifact: `nexus-linux-one-tap-debug-<run-number>` containing `app-debug.apk`.

A successful Android compilation confirms only that the application package builds. It does not prove that a Debian guest image is bundled, that one-tap provisioning is implemented, or that a guest boots on a physical device.