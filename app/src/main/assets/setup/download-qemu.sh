#!/bin/sh
set -eu

# A release archive is accepted only when its SHA-256 is supplied by the
# trusted setup manifest. HTTPS alone does not establish artifact identity.
url="${1:-}"
sha256="${2:-}"
archive=/root/setup.tar.gz

case "$url" in
    https://*) ;;
    *) echo 'Refusing QEMU download: HTTPS URL required.' >&2; exit 1 ;;
esac
case "$sha256" in
    *[!0-9a-fA-F]*|'') echo 'Refusing QEMU download: a 64-character SHA-256 digest is required.' >&2; exit 1 ;;
esac
[ "${#sha256}" -eq 64 ] || { echo 'Invalid QEMU SHA-256 digest length.' >&2; exit 1; }

echo 'Downloading QEMU...'
if ! curl --fail --location --retry 3 --connect-timeout 30 \
    --proto '=https' --proto-redir '=https' --output "$archive" "$url"; then
    echo 'QEMU download failed. Retry or select a local archive.' >&2
    exit 1
fi

echo 'Verifying QEMU archive SHA-256...'
printf '%s  %s\n' "$sha256" "$archive" | sha256sum -c -

echo 'Checking QEMU archive paths...'
tar -tzf "$archive" | while IFS= read -r entry; do
    case "$entry" in
        /*|..|../*|*/../*|*/..)
            echo "Refusing unsafe archive path: $entry" >&2
            exit 1
            ;;
    esac
done

tar -tzf "$archive" >/dev/null
