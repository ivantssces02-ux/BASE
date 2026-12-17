#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
DEST="${1:-$ROOT/dist}"
mkdir -p "$DEST"
DEST="$(cd "$DEST" && pwd)"
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT
APP="$TMP/Payload/BASE.app"
mkdir -p "$APP"
cp "$ROOT/Native/Info.plist" "$APP/Info.plist"
cp "$ROOT/Native/Icons/"*.png "$APP/"
cp -R "$ROOT/Web" "$APP/Web"
if [[ "$(uname -s)" == Darwin ]]; then
    xcrun --sdk iphoneos clang -arch arm64 -miphoneos-version-min=16.0 -fobjc-arc -O2         "$ROOT/Native/App.m" -framework UIKit -framework WebKit -framework Foundation         -framework CoreFoundation -o "$APP/BASE"
    codesign --force --sign - --timestamp=none "$APP"
else
    # Requires LLVM clang and ld64.lld (same or compatible version), Python and zip.
    # Public API symbol declarations only; no SDK extraction is required.
    CLANG="${CLANG:-clang}"
    LINKER="${LD64_LLD:-ld64.lld}"
    python3 "$ROOT/Build/make-stubs.py" "$TMP/stubs"
    "$CLANG" -target arm64-apple-ios16.0 -fobjc-arc -O2 -c "$ROOT/Native/App.m" -o "$TMP/App.o"
    "$LINKER" -arch arm64 -platform_version ios 16.0 16.0 -pie -adhoc_codesign -dead_strip         -o "$APP/BASE" "$TMP/App.o" "$TMP/stubs/"{libSystem,libobjc,Foundation,UIKit,WebKit,CoreFoundation}.tbd
fi
chmod 755 "$APP/BASE"
rm -f "$DEST/BASE_v2_iOS.ipa"
(cd "$TMP" && zip -q -r "$DEST/BASE_v2_iOS.ipa" Payload)
python3 "$ROOT/Build/verify-ipa.py" "$DEST/BASE_v2_iOS.ipa"
