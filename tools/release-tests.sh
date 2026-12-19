#!/usr/bin/env bash
# Copyright (c) 2026 valo.media GmbH.
# All rights reserved.

# Manual only: target one explicitly disposable emulator, never a connected physical phone.
set -euo pipefail
if [[ $# != 2 || $1 != --disposable-emulator ]]; then
    echo "Usage: $0 --disposable-emulator SERIAL" >&2
    exit 2
fi
cd "$(dirname "$0")/.."
command -v adb >/dev/null
serial=$2
adb_device() { adb -s "$serial" "$@"; }
shell() { adb_device shell "$@" | tr -d '\r'; }
[[ $(shell getprop ro.kernel.qemu) == 1 ]] || { echo "Target must be an emulator" >&2; exit 2; }
[[ $(shell getprop ro.build.version.sdk) -ge 34 ]] || { echo "API 34+ is required" >&2; exit 2; }

# Remember overrides, not physical values, so restoration does not introduce new overrides.
size=$(shell wm size | awk '/Override size:/ {print $3}')
density=$(shell wm density | awk '/Override density:/ {print $3}')
font=$(shell settings get system font_scale)
rotation=$(shell settings get system user_rotation)
autorotate=$(shell settings get system accelerometer_rotation)
night=$(shell cmd uimode night | awk '{print $NF}')
case "$night" in auto|no|yes|custom_schedule|custom_bedtime) ;; *) echo "Cannot save night mode: $night" >&2; exit 2 ;; esac

restore_setting() {
    if [[ $2 == null ]]; then
        shell settings delete system "$1"
    else
        shell settings put system "$1" "$2"
    fi
}
restore() {
    local result=$?
    trap - EXIT
    # Attempt every restoration even when an emulator disconnects.
    set +e
    local cleanup_failed=0
    shell am force-stop com.example.jetnews || cleanup_failed=1
    shell wm size "${size:-reset}" || cleanup_failed=1
    shell wm density "${density:-reset}" || cleanup_failed=1
    restore_setting font_scale "$font" || cleanup_failed=1
    restore_setting user_rotation "$rotation" || cleanup_failed=1
    restore_setting accelerometer_rotation "$autorotate" || cleanup_failed=1
    shell cmd uimode night "$night" || cleanup_failed=1
    if [[ $cleanup_failed != 0 ]]; then
        echo "Device settings could not all be restored; reset the disposable emulator." >&2
        [[ $result != 0 ]] || result=1
    fi
    exit "$result"
}
trap restore EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

./gradlew :app:assembleDebug :app:assembleDebugAndroidTest -PreleaseTests=true
adb_device install -r -t app/build/outputs/apk/debug/app-debug.apk
adb_device install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk

output="$(pwd)/build/release-tests/$(date -u +%Y%m%dT%H%M%SZ)"
mkdir -p "$output"
shell getprop ro.build.fingerprint > "$output/device.txt"
shell wm size 720x1280
shell wm density 320
shell settings put system font_scale 1.0
shell settings put system accelerometer_rotation 0
failed=0
device_evidence=/sdcard/Android/data/com.example.jetnews/files/test-screenshots
for orientation in portrait landscape; do
    if [[ $orientation == portrait ]]; then angle=0; else angle=1; fi
    shell settings put system user_rotation "$angle"
    for appearance in light dark; do
        cell="$output/$orientation-$appearance"
        mkdir -p "$cell"
        if [[ $appearance == dark ]]; then mode=yes; else mode=no; fi
        shell cmd uimode night "$mode"
        # Clears only this sample app, so all scenes start with default app settings and data.
        shell pm clear com.example.jetnews | grep -qx Success
        if ! adb_device shell am instrument -w -r \
            -e class com.example.jetnews.ReleaseVisualTests \
            -e releaseTests true \
            -e releaseOrientation "$orientation" \
            -e releaseAppearance "$appearance" \
            com.example.jetnews.test/com.example.jetnews.JetnewsTestRunner \
            > "$cell/instrumentation.txt" 2>&1; then
            failed=1
        fi
        # am instrument may exit zero even after JUnit failures or a runner crash.
        if ! grep -Eq '^OK \([1-9][0-9]* tests?\)' "$cell/instrumentation.txt" ||
            grep -Eq 'FAILURES!!!|INSTRUMENTATION_FAILED|shortMsg=' "$cell/instrumentation.txt"; then
            failed=1
            tail -50 "$cell/instrumentation.txt" >&2
        fi
        collected=0
        for attempt in 1 2 3; do
            if adb_device pull "$device_evidence" "$cell/"; then
                collected=1
                break
            fi
            echo "Evidence collection failed ($attempt/3): $orientation-$appearance" >&2
            if [[ $attempt != 3 ]]; then sleep 1; fi
        done
        if [[ $collected != 1 ]]; then
            # The next cell's pm clear would delete evidence that has not been copied.
            printf 'Stopping before clearing app data. Recover evidence from %s on %s.\n' "$device_evidence" "$serial" >&2
            printf 'Partial local evidence: %s\nDo not rerun until device evidence has been recovered.\n' "$cell" >&2
            exit 1
        fi
    done
done
printf 'Release evidence: %s\nReview every PNG and its contrast/layout report before sign-off.\n' "$output"
exit "$failed"
