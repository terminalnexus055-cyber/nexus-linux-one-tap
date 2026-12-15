# Nexus Linux One-Tap security review

## Hardening applied on nexus-access-check

- VNC TCP mode is bound to loopback and is used only when an external VNC password is configured. Otherwise the VM uses its local Unix-domain VNC socket.
- SPICE is explicitly bound to 127.0.0.1 rather than all network interfaces.
- The default VNC host is loopback.
- Downloaded QEMU archives require HTTPS and a 64-character SHA-256 digest supplied by the setup manifest. The archive digest is checked before extraction.
- QEMU archive listing rejects absolute paths and parent-directory traversal entries before extraction.
- Android application backup is disabled.
- Internal activities, the X11 preference receiver, and the Termux `RunCommandService` are no longer exported to other apps. This closes an especially dangerous inherited command-execution entry point: the service accepted an external command intent but did not enforce its documented `allow-external-apps` preference.
- Cleartext network traffic is disabled at the application manifest level.

## Security boundaries and remaining work

These changes reduce exposure but do not constitute a complete security certification.

1. **SPICE authentication:** SPICE is loopback-only and uses the configured remote-desktop password through QEMU's secret object. Confirm the bundled QEMU build supports `password-secret` and test that clients without the password are rejected. Loopback prevents LAN exposure, not access by another process on the same device.
2. **Guest/host isolation:** VM disk images are ordinary virtual disks. The optional shared-folder feature grants the guest read/write access to the configured shared folder. Do not place private Android data in that folder. A complete audit of custom QEMU parameters, virtfs/9p/virtiofs devices, USB passthrough, and guest-to-host escape surfaces remains necessary.
3. **Supply-chain trust:** SHA-256 currently comes from the HTTPS setup manifest. This detects archive corruption or substitution that does not also alter the manifest, but it does not protect against compromise of the manifest source or its repository credentials. A signed manifest with an embedded public key, pinned release provenance, and reproducible release checks are still required for stronger authenticity.
4. **Custom archives:** User-selected local QEMU archives are user-trusted input and do not have a repository-provided digest. Treat them as untrusted until a trusted checksum/signature is independently verified.
5. **Package repositories:** Alpine package installation relies on the package manager's repository signature verification. Repository keys, configured mirrors, and package policy still need an explicit audit.
6. **Storage:** The inherited application still requests broad external-storage access for its existing file-manager and VM-image workflows. The guest is not intentionally mounted on Android's private app-data directory, but the broad host-side storage permission should be replaced with Storage Access Framework grants after all file-manager call sites are migrated.
7. **FileProvider:** Its current external path configuration is broad. Audit every URI grant and narrow the provider paths to only files that must be shared.
8. **External import activity:** `RomReceiverActivity` remains exported to support opening `.cvbi` imports from other apps. Its URI handling must be hardened to accept only granted content URIs and copy imports into app-private storage before processing; arbitrary file-path handling still needs review.
9. **Android privileges:** Overlay, secure-settings, microphone, and legacy storage permissions need call-site audits. Do not assume that declaring a permission grants it; Android may require user approval or signature-level privileges.
10. **Runtime lifecycle:** Foreground-service and wake-lock acquisition/release paths, process-death handling, and Android 14+ service-type compliance still need runtime validation.
11. **QEMU security:** Keep QEMU current, disable unnecessary device emulation and host-sharing features, and test the exact bundled QEMU build. No claim of guest-escape resistance is made by this review.

## Required validation before distributing an APK

- Build the debug APK from this branch and inspect the merged manifest.
- Confirm VNC with no password uses a Unix socket and that VNC with a password listens only on 127.0.0.1.
- Confirm no VNC/SPICE port is reachable from another device on the same Wi-Fi.
- Confirm SPICE is not used in production until authentication is implemented.
- Test that the guest cannot read Android private app data and can access only the explicitly configured shared folder.
- Verify downloaded archive SHA-256 against a separately trusted release record; test missing, malformed, and mismatched digests.
- Test archive path traversal rejection using malicious test archives.
- Run Android lint, dependency vulnerability scanning, and static analysis; review findings rather than treating a successful build as a security pass.
