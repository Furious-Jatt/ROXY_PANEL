#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_HOME:=${ANDROID_SDK_ROOT:-}}"
: "${ANDROID_HOME:?Set ANDROID_HOME to your installed Android SDK}"
: "${ROXY_KEYSTORE:?Set ROXY_KEYSTORE to your private signing keystore path}"
: "${ROXY_KEY_ALIAS:?Set ROXY_KEY_ALIAS to your signing key alias}"
TOOLS="$ANDROID_HOME/build-tools/35.0.0"
if [[ -x ./gradlew ]]; then GRADLE=./gradlew; else GRADLE=gradle; fi
"$GRADLE" --no-daemon assembleRelease
mkdir -p dist
"$TOOLS/zipalign" -f -p 4 app/build/outputs/apk/release/app-release-unsigned.apk dist/roxy-aligned.apk
"$TOOLS/apksigner" sign --ks "$ROXY_KEYSTORE" --ks-key-alias "$ROXY_KEY_ALIAS" --out dist/ROXY-PANEL-release.apk dist/roxy-aligned.apk
"$TOOLS/apksigner" verify --verbose --print-certs dist/ROXY-PANEL-release.apk
rm dist/roxy-aligned.apk
