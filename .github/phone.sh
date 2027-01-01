#!/bin/bash
# Installs the app on the running emulator, uses it, and brings back the pictures.
set -u
# A slow emulator shows "Pixel Launcher isn't responding" on top of the app.
adb shell settings put global hide_error_dialogs 1
APP=io.github.arpan7125.gaadi
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
run() { adb shell am instrument -w "$@" $APP.test/androidx.test.runner.AndroidJUnitRunner | tee out.txt; grep -q '^OK (' out.txt; }
run; worked=$?
# The real service may be down, which is not a fault of the app. If it answers here, the app must manage too.
cp out.txt first.txt
if ! run -e real true -e class 'gaadi.PhoneTest#theRealService'; then
  if curl -fsS --max-time 30 -o /dev/null https://www.fueleconomy.gov/ws/rest/vehicle/menu/year; then
    echo 'The car service works, but the app cannot use it'; worked=1
  else echo '::warning::The car service is down, so the app was not tried with it'; fi
fi
adb logcat -d -t 400 '*:E' > errors.txt
adb root && sleep 3
mkdir -p pictures && cp first.txt out.txt errors.txt pictures/
adb pull /sdcard/Android/data/$APP/files/. pictures/
# The file people download is another build, so start that one too.
adb uninstall $APP.test; adb uninstall $APP
adb install app/build/outputs/apk/release/app-release.apk || worked=1
adb shell am start -W -n $APP/gaadi.MainActivity; sleep 12
adb shell pidof $APP || { echo 'The release build does not run'; worked=1; }
adb exec-out screencap -p > pictures/9-release.png
exit $worked
