#!/bin/sh
set -eu

# Select the QEMU system emulator that matches this Android runtime.
case "$(uname -m)" in
    aarch64|arm64) qemu_system="qemu-system-aarch64" ;;
    x86_64|amd64) qemu_system="qemu-system-x86_64" ;;
    armv7l|armv8l) qemu_system="qemu-system-arm" ;;
    *)
        echo "ERROR: Unsupported runtime architecture: $(uname -m)" >&2
        exit 1
        ;;
esac

command -v "$qemu_system" >/dev/null 2>&1 || {
    echo "ERROR: $qemu_system is not installed or not on PATH." >&2
    exit 1
}
command -v qemu-img >/dev/null 2>&1 || {
    echo "ERROR: qemu-img is not installed or not on PATH." >&2
    exit 1
}

needs_libiscsi=false
for binary in /usr/local/bin/qemu-system-* /usr/bin/qemu-system-* /usr/local/bin/qemu-img /usr/bin/qemu-img; do
    [ -f "$binary" ] || continue
    if ldd "$binary" 2>&1 | grep -q 'Error loading shared library libiscsi.so.9'; then
        needs_libiscsi=true
    fi
done

# Some older archives link to libiscsi, absent from Alpine 3.19 main/community.
# Use testing only for this package; do not change the system repositories.
if [ "$needs_libiscsi" = true ]; then
    apk add --repository https://dl-cdn.alpinelinux.org/alpine/edge/testing libiscsi
fi

echo "Checking $qemu_system..."
"$qemu_system" --version
qemu-img --version
echo "QEMU runtime checks passed."
