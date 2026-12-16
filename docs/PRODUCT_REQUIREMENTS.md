# Nexus Linux One-Tap — Product Requirement

**Status:** Official product requirement  
**Applies to:** All future Nexus Linux One-Tap design, implementation, and release decisions  
**Baseline:** `nexus-access-check` at the time this specification was created

## Product promise

Nexus Linux One-Tap must make entering a usable Linux environment a one-tap action after initial setup.

The product is a Linux virtual-machine launcher and experience, not a terminal-command tutorial or a complicated VM configuration tool.

## Required user experience

### First-time setup
1. Install Nexus.
2. Import or select a compatible Linux guest image.
3. Complete only the configuration that cannot safely be automated.
4. Save the guest profile and required preferences.

### Every later launch
1. Open Nexus.
2. Tap **START LINUX**.
3. Nexus prepares and starts the configured guest automatically.
4. The user is taken to the working Linux display when the guest is ready.

The normal launch path must not require Termux, shell commands, manually entering QEMU parameters, or navigating through advanced VM settings.

## Architecture principles

- **QEMU is the virtual-machine execution engine.** Do not mistake PRoot for a virtual machine or treat it as a replacement for QEMU.
- Prefer a native Android-to-QEMU execution path where device and project constraints allow it.
- PRoot may only be retained for a clearly defined supporting/bootstrap purpose; it must not silently replace the promised QEMU guest experience.
- The display layer must launch and connect automatically. XFCE is the preferred default desktop for a conventional Linux desktop image, but the guest image may use another supported desktop.
- Session management must handle startup, readiness, errors, graceful shutdown, and recovery without exposing routine engine configuration to the user.
- Guest images are selected/imported by the user; downloads must not happen unexpectedly.

## Security requirements

- Keep guest access to Android private application data blocked.
- Share only explicitly selected files and directories.
- Validate imported image/archive content and reject path traversal or unsafe file references.
- Keep display endpoints and credentials private; do not expose unauthenticated network display services.
- Request only permissions needed for a documented feature.
- Do not evade, disable, or conceal Android or Play Protect security controls. Diagnose warnings and address their actual cause.
- Preserve signing-key confidentiality and verify release signatures and artifact integrity.

## Acceptance criteria

A release is not considered to meet the One-Tap requirement until all of the following are demonstrated on supported physical Android devices:

1. After first-time setup, one tap starts the saved Linux guest.
2. QEMU starts automatically with the saved configuration.
3. The display opens automatically without manual connection steps.
4. No terminal commands or external terminal app are needed in the normal launch path.
5. Startup failures produce a useful explanation and a safe recovery path.
6. The guest cannot access Android private app data; only explicitly shared content is visible.
7. The user can stop the guest safely from Nexus.
8. The same saved guest can be launched again without repeating setup.

## Engineering decision rule

When there is a trade-off, preserve the one-tap user experience without weakening guest isolation or Android security. Internal complexity is acceptable; routine user-facing complexity is not.

A feature that adds manual steps to the normal launch path must be treated as a regression unless it is strictly required for first-time setup, user consent, or security.
