# How to Run the Caffeina AI App

## Quick Start Guide

Yes, you can run the app! Here's what you need to do:

### Method 1: Using Android Studio (Recommended)

1. **Open the Project**
   - Open Android Studio
   - Click "Open an Existing Project"
   - Navigate to: `C:\Users\Setup Account\Desktop\myCoffeeShopApp`
   - Select the folder and click OK

2. **Sync Gradle**
   - Android Studio should automatically sync Gradle
   - If not, go to: **File → Sync Project with Gradle Files**
   - Wait for dependencies to download (this may take a few minutes)

3. **Configure Firebase (Required for full functionality)**
   - The app includes a placeholder `google-services.json` file
   - **To enable Firebase features**, you need to:
     - Create a Firebase project at [Firebase Console](https://console.firebase.google.com/)
     - Download your real `google-services.json`
     - Replace the placeholder file in `app/google-services.json`

4. **Add API Keys (Optional but recommended)**
   - Open `app/build.gradle.kts`
   - Find lines 30-31
   - Replace `YOUR_GEMINI_API_KEY` with your actual Gemini API key
   - Replace `YOUR_WEATHER_API_KEY` with your actual Weather API key (optional)
   
   **Note:** The app will build and run without these keys, but AI features won't work.

5. **Build the Project**
   - Click **Build → Make Project** (or press `Ctrl+F9`)
   - Wait for the build to complete

6. **Run the App**
   - Connect an Android device or start an emulator
   - Click the **Run** button (▶️) or press `Shift+F10`
   - Select your device/emulator
   - The app will install and launch

### Method 2: Using Command Line

**Note:** Due to spaces in the username path, you may need to use Android Studio's terminal instead of Windows PowerShell.

1. **Navigate to project directory**
   ```bash
   cd "C:\Users\Setup Account\Desktop\myCoffeeShopApp"
   ```

2. **Build the project**
   ```bash
   .\gradlew.bat assembleDebug
   ```

3. **Install on device**
   ```bash
   .\gradlew.bat installDebug
   ```

## What Works Out of the Box

✅ **App will build and run** - The project is fully configured  
✅ **UI Screens** - All screens (Login, Home, Cart, etc.) are functional  
✅ **Navigation** - Navigation between screens works  
✅ **Room Database** - Local database works for offline caching  
✅ **Basic UI Components** - All Compose UI is functional  

## What Requires Configuration

⚠️ **Firebase Authentication** - Requires real `google-services.json`  
⚠️ **Firestore Menu Sync** - Requires Firebase project setup  
⚠️ **Gemini AI Features** - Requires API key in `build.gradle.kts`  
⚠️ **Weather API** - Requires API key (optional)  
⚠️ **Google Sign-in** - Requires Firebase OAuth configuration  

## Testing Without Firebase

Even without Firebase configured, you can:

1. **View the UI** - All screens are visible
2. **Test Navigation** - Navigate between screens
3. **Test Offline Features** - Room database works locally
4. **See the App Structure** - Review all the code

### To Test Authentication Without Firebase:

The login screen will show an error when you try to sign in, but you can still see the UI and navigate manually by modifying the code temporarily.

## Troubleshooting

### Build Errors

**Error: "Could not find google-services.json"**
- The placeholder file is included, but if you see this error, make sure `app/google-services.json` exists

**Error: "SDK location not found"**
- Go to **File → Project Structure → SDK Location**
- Set the Android SDK path

**Error: "Gradle sync failed"**
- Go to **File → Invalidate Caches / Restart**
- Click "Invalidate and Restart"
- Try syncing again

### Runtime Errors

**App crashes on launch**
- Check Logcat in Android Studio for error messages
- Most likely: Firebase initialization issue (use placeholder file for now)

**"No menu items"**
- Expected if Firebase isn't configured
- Menu items come from Firestore
- You can test with local Room database

### Gradle Issues

**Path with spaces error**
- Use Android Studio's built-in terminal instead of Windows PowerShell
- Or move the project to a path without spaces

## Minimum Requirements

- **Android Studio**: Hedgehog (2023.1.1) or newer
- **JDK**: 17 or higher
- **Android SDK**: API 24 minimum (Android 7.0)
- **Gradle**: 8.13+ (included in project)

## Next Steps After First Run

1. **Set up Firebase** - See `SETUP_GUIDE.md` for detailed instructions
2. **Add menu items** - Create Firestore collection with menu items
3. **Configure API keys** - Add Gemini and Weather API keys
4. **Test features** - Try authentication, AI chat, recommendations

## Quick Test Checklist

- [ ] Project opens in Android Studio
- [ ] Gradle syncs successfully
- [ ] App builds without errors
- [ ] App installs on device/emulator
- [ ] Login screen appears
- [ ] Navigation works
- [ ] No crashes on launch

If all checkboxes are checked, the app is ready to run! 🎉
