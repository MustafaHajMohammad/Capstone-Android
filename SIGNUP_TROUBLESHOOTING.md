# Sign-Up Issue Troubleshooting Guide

## Possible Issues & Solutions

### 1. **Firebase Not Configured (Most Likely)**
Your `google-services.json` file appears to be a placeholder. If Firebase isn't properly configured, sign-up won't work.

**Solution:**
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create a project (or use existing)
3. Add Android app with package name: `com.mustafa.mycoffeeshopapp`
4. Download the real `google-services.json` file
5. Replace the placeholder file in `app/google-services.json`
6. **Enable Authentication:**
   - Go to Authentication → Sign-in method
   - Enable "Email/Password"
   - Save

### 2. **Password Requirements**
Firebase requires passwords to be at least 6 characters long.

**Check:**
- Password must be at least 6 characters
- Passwords must match
- Email must be valid format

The app now shows helpful error messages for these requirements.

### 3. **Check Error Messages**
The app now displays specific error messages:
- "Password must be at least 6 characters" - if password is too short
- "Please enter a valid email address" - if email format is invalid
- "Passwords do not match" - if passwords don't match
- Firebase error messages (if Firebase is configured but there's an issue)

### 4. **Debug Steps**

1. **Check Logcat:**
   - Open Android Studio
   - View → Tool Windows → Logcat
   - Try to sign up
   - Look for Firebase error messages (usually red text)

2. **Common Firebase Errors:**
   - `Missing google-services.json` → Firebase not configured
   - `WEAK_PASSWORD` → Password is too short
   - `EMAIL_ALREADY_IN_USE` → Email already exists (try signing in instead)
   - `INVALID_EMAIL` → Email format is invalid
   - `NETWORK_ERROR` → No internet connection

3. **Test with a valid account:**
   - Email: `test@example.com`
   - Password: `password123` (at least 6 characters)

### 5. **Button Disabled?**
The sign-up button is disabled if:
- Email is invalid
- Password is less than 6 characters
- Passwords don't match
- App is currently loading

Check the error messages shown below the form.

## Quick Fix Checklist

- [ ] Real `google-services.json` file (not placeholder)
- [ ] Firebase Authentication enabled (Email/Password)
- [ ] Password is at least 6 characters
- [ ] Email format is valid (contains @ and .)
- [ ] Passwords match
- [ ] Internet connection available
- [ ] Check Logcat for error messages

## Still Not Working?

1. **Check Logcat** for specific Firebase error messages
2. **Verify Firebase Setup** - Make sure Authentication is enabled in Firebase Console
3. **Try Sign In** - If account exists, use Sign In instead
4. **Check Network** - Ensure device has internet connection
