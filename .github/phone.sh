#!/bin/bash
# Installs the app on the running emulator, uses it, and brings back the pictures.
set -u
# A slow emulator shows "Pixel Launcher isn't responding" on top of the app.
adb shell settings put global hide_error_dialogs 1
APP=io.github.arpan7125.gaadi
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
run() { timeout -k 5 300 adb shell am instrument -w "$@" $APP.test/androidx.test.runner.AndroidJUnitRunner | tee out.txt; grep -q '^OK (' out.txt; }
# A phone that has just started is so busy that Android closes apps for being slow.
sleep 75
# The setting above is too late if the phone's own home screen got stuck while starting. Its message then
# stays in front of the app. Stopping that program closes the message; one about Gaadi itself is left alone.
for _ in $(seq 1 10); do
  stuck=$(adb shell dumpsys window | grep -m1 'mCurrentFocus.*Not Responding' | sed -E 's/.*Responding: ([A-Za-z0-9._]+).*/\1/')
  [ -n "$stuck" ] && [ "$stuck" != $APP ] || break
  echo "Closing the message that $stuck is not responding"
  adb shell am force-stop "$stuck"; sleep 5
done
run; worked=$?
# If another window was in front of the app, this says which.
[ $worked = 0 ] || { adb shell dumpsys window | grep -E 'mCurrentFocus|mFocusedApp'; mkdir -p pictures; adb exec-out screencap -p > pictures/0-failed.png; }
# Why the app was closed, if it was: a fault of its own, or Android found it too slow.
{ adb logcat -d -b crash; adb logcat -d -b events | grep -E 'am_(anr|kill|crash|proc_died)' | grep gaadi; adb logcat -d -s ActivityManager:E; } > closed.txt
# The real service may be down, which is not a fault of the app. If it answers here, the app must manage too.
cp out.txt first.txt
curl -fsS --max-time 30 -o /dev/null https://www.fueleconomy.gov/ws/rest/vehicle/menu/year; up=$?
[ $up = 0 ] || echo '::warning::The car service is down, so the app was not tried with it'
run -e real true -e class 'gaadi.PhoneTest#theRealService' || [ $up != 0 ] || { echo 'The car service works, but the app cannot use it'; worked=1; }
adb logcat -d -t 400 '*:E' > errors.txt
# This restarts the connection to the phone, and how long that takes varies a lot.
timeout 30 adb root; sleep 3
for _ in $(seq 1 20); do
  [ "$(timeout 10 adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = 1 ] && break
  timeout 10 adb reconnect offline > /dev/null 2>&1; sleep 3
done
mkdir -p pictures && cp first.txt out.txt errors.txt closed.txt pictures/
timeout 120 adb pull /sdcard/Android/data/$APP/files/. pictures/
# The file people download is another build, so start that one too.
adb uninstall $APP.test; adb uninstall $APP
adb install app/build/outputs/apk/release/app-release.apk || worked=1
adb shell am start -W -n $APP/gaadi.MainActivity; sleep 20
adb shell pidof $APP || { echo 'The release build does not run'; worked=1; }
adb shell uiautomator dump /sdcard/screen.xml && adb shell cat /sdcard/screen.xml | grep -q 'Search the makers' || [ $up != 0 ] || { echo 'The release build shows no cars'; worked=1; }
adb exec-out screencap -p > pictures/9-release.png
exit $worked
