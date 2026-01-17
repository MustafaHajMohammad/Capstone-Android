# Caffeina AI - Setup Guide

## Quick Start

### 1. Prerequisites
- Android Studio (latest version - Hedgehog or newer)
- JDK 17 or higher
- Android SDK (API 24 minimum)
- Firebase account
- Google AI Studio account (for Gemini API)

### 2. Firebase Configuration

1. **Create Firebase Project**
   - Go to [Firebase Console](https://console.firebase.google.com/)
   - Click "Add project"
   - Enter project name: "Caffeina AI" (or any name)
   - Follow the setup wizard

2. **Add Android App**
   - In Firebase Console, click "Add app" → Android
   - Package name: `com.mustafa.mycoffeeshopapp`
   - Download `google-services.json`
   - Place it in `app/` directory (replace the template file)

3. **Enable Firebase Services**
   - Go to Authentication → Sign-in method
   - Enable Email/Password
   - Enable Google Sign-in (configure OAuth consent screen)
   - Go to Firestore Database → Create database
   - Start in test mode (for development)

### 3. API Keys Configuration

#### Gemini API Key
1. Go to [Google AI Studio](https://makersuite.google.com/app/apikey)
2. Create a new API key
3. Copy the API key
4. Open `app/build.gradle.kts`
5. Find the line: `buildConfigField("String", "GEMINI_API_KEY", "\"YOUR_GEMINI_API_KEY\"")`
6. Replace `YOUR_GEMINI_API_KEY` with your actual key

#### Weather API Key (Optional)
1. Go to [OpenWeatherMap](https://openweathermap.org/api)
2. Sign up for a free account
3. Get your API key from the dashboard
4. Open `app/build.gradle.kts`
5. Find the line: `buildConfigField("String", "WEATHER_API_KEY", "\"YOUR_WEATHER_API_KEY\"")`
6. Replace `YOUR_WEATHER_API_KEY` with your actual key

**Note:** The app will work without the weather API key, but weather-based recommendations will use default values.

### 4. Firestore Database Setup

Create the following collections and documents:

#### Collection: `menu_items`

Example document:
```json
{
  "id": "item1",
  "name": "Espresso",
  "description": "Strong and bold coffee",
  "price": 3.50,
  "category": "coffee",
  "imageUrl": "https://example.com/espresso.jpg",
  "inStock": true,
  "tags": ["hot", "caffeinated", "strong"],
  "availableSizes": ["Small", "Medium", "Large"],
  "modifiers": []
}
```

You can add more menu items as needed. Categories can include:
- coffee
- tea
- pastry
- cold_drinks

#### Collection: `orders`
This will be created automatically when orders are placed.

### 5. Build and Run

1. Open the project in Android Studio
2. Sync Gradle files (File → Sync Project with Gradle Files)
3. Wait for dependencies to download
4. Connect an Android device or start an emulator
5. Click Run (▶️) or press `Shift + F10`

### 6. Testing

#### Test Authentication
1. Open the app
2. Click "Sign Up" to create a new account
3. Use email/password or Google Sign-in
4. Verify you can log in and out

#### Test Menu
1. After logging in, you should see the menu screen
2. Menu items will sync from Firestore
3. If no items, add some via Firebase Console

#### Test AI Chat
1. Click the chat icon (FAB or in top bar)
2. Type: "I want a coffee"
3. The AI should suggest menu items
4. Try: "I'm feeling tired and want something cold"

#### Test Cart
1. Add items to cart from menu
2. Open cart screen
3. Modify quantities
4. Proceed to checkout

#### Test Recommendations
1. Go to Recommendations screen
2. View contextual recommendations
3. Use AI suggestion feature

### 7. Troubleshooting

#### Build Errors
- **Gradle sync fails**: Check internet connection, try "Invalidate Caches / Restart" in Android Studio
- **Missing dependencies**: Ensure you have stable internet, sync Gradle again
- **API key errors**: Verify API keys are correctly set in `build.gradle.kts`

#### Runtime Errors
- **Firebase not initialized**: Ensure `google-services.json` is in `app/` directory
- **Authentication fails**: Check Firebase Authentication is enabled and configured
- **Gemini API errors**: Verify API key is correct and has proper permissions
- **No menu items**: Add items to Firestore `menu_items` collection

#### App Crashes
- Check Logcat for error messages
- Verify all dependencies are correctly added
- Ensure minimum SDK is 24 or higher

### 8. Additional Configuration

#### Google Sign-in Setup
1. In Firebase Console → Authentication → Sign-in method → Google
2. Enable Google Sign-in
3. Add support email
4. Download OAuth client ID configuration if needed
5. Add SHA-1 certificate fingerprint:
   - Run: `keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android`
   - Copy SHA-1 to Firebase Console → Project Settings → Your apps → SHA certificate fingerprints

#### ProGuard/R8 Configuration
If you enable minification, add these rules to `proguard-rules.pro`:
```
-keep class com.mustafa.mycoffeeshopapp.data.model.** { *; }
-keep class com.google.firebase.** { *; }
-keep class com.google.ai.** { *; }
```

### 9. Development Notes

- **Offline Support**: Menu items are cached in Room database for offline access
- **Real-time Sync**: Menu changes in Firestore sync automatically
- **Wait Time**: Calculated based on active orders and time of day
- **Accessibility**: App supports TalkBack with semantic labels

### 10. Next Steps

- Add more menu items to Firestore
- Customize theme colors in `ui/theme/Theme.kt`
- Add images to menu items
- Test on different devices and Android versions
- Set up CI/CD pipeline
- Deploy to Google Play Store

## Support

For issues or questions:
1. Check the README.md
2. Review Firebase documentation
3. Check Android Studio logs
4. Create an issue in the repository
