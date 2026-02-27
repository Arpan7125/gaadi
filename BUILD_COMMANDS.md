# 🚀 BUILD & RUN COMMANDS

Copy and paste these commands into your terminal/command prompt:

---

## Option 1: Clean Build + Install (Recommended)

```bash
cd F:\glaApp && ./gradlew clean build && ./gradlew installDebug
```

Or run these two commands separately:

```bash
cd F:\glaApp
./gradlew clean build
```

Then:

```bash
./gradlew installDebug
```

---

## Option 2: Quick Rebuild (if already built)

```bash
cd F:\glaApp && ./gradlew installDebug
```

---

## Option 3: For Windows Users (PowerShell)

```powershell
cd F:\glaApp; .\gradlew clean build; .\gradlew installDebug
```

---

## What Each Command Does

### `cd F:\glaApp`
- Changes directory to your project folder

### `./gradlew clean`
- Removes old build files

### `./gradlew build`
- Compiles your project
- Downloads dependencies
- Validates code

### `./gradlew installDebug`
- Creates the APK
- Installs on device/emulator
- Starts the app automatically

---

## Expected Output

When building:
```
...
BUILD SUCCESSFUL in 1m 45s
...
```

When installing:
```
...
BUILD SUCCESSFUL
Launching app...
```

---

## Troubleshooting

### If `./gradlew` not found:
Use `gradlew.bat` on Windows:
```bash
cd F:\glaApp && gradlew.bat clean build && gradlew.bat installDebug
```

### If build takes too long:
First time builds take 3-5 minutes. Subsequent builds are faster.

### If installation fails:
Make sure:
- Device/emulator is connected
- Android SDK is installed
- Device has enough storage

---

## After Successful Build

### You'll see:
✅ App launches on device  
✅ Loading spinner appears  
✅ 6 car cards display  
✅ Images load successfully  

### You can:
- Scroll the car list
- See all car details
- View beautiful Material Design UI

---

## Next Steps After Running

### Test the app:
1. Scroll up and down
2. View all 6 cars
3. Check images load
4. See all details

### When ready for real API:
1. Update BASE_URL in RetrofitInstance.kt
2. Rebuild: `./gradlew build`
3. Reinstall: `./gradlew installDebug`

---

## Quick Commands Reference

```bash
# Navigate to project
cd F:\glaApp

# Clean build
./gradlew clean build

# Install and run
./gradlew installDebug

# Both together
./gradlew clean build installDebug

# View logs
adb logcat

# Filter logs
adb logcat | grep okhttp
```

---

## Still Having Issues?

Check:
1. You're in the right directory: `F:\glaApp`
2. Device is connected: `adb devices`
3. Android SDK is installed
4. Java is in PATH

---

## You're Ready! 🎉

Pick the command option that works best for you and run it now!

**Good luck!** 🚀

