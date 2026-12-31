#!/usr/bin/env bash
# Opens an APK on the running emulator: passes once the browser is in front, fails if the app crashes.
# Usage: launch-test.sh <apk>
set -uo pipefail
app=es.seriesoftub.game
crashed() { adb logcat -b crash -d | grep -q "Process: $app"; }

adb install -r "$1" || exit 1
adb logcat -b crash -c
adb shell am start -W -n "$app/com.google.androidbrowserhelper.trusted.LauncherActivity"
front=
for _ in $(seq 30); do
  crashed && break
  front=$(adb shell dumpsys activity activities | grep -m1 'ResumedActivity' || true)
  case "$front" in *com.android.chrome/*) sleep 3; break ;; esac
  sleep 1
done
adb exec-out screencap -p > launch.png
if crashed; then echo "::error::The app crashes when it opens."; adb logcat -b crash -d; exit 1; fi
echo "In front: $front"
case "$front" in *com.android.chrome/*) ;; *) echo "::error::The app did not open the browser."; exit 1 ;; esac
