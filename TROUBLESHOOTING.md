# Troubleshooting Guide - App Won't Open

## Common Issues and Solutions

### Issue 1: Handler Deprecated Error ✅ FIXED
**Problem**: `Handler().postDelayed()` crashes on Android API 30+

**Solution**: Updated SplashActivity to use `Handler(Looper.getMainLooper())`

### Issue 2: Check Logcat for Errors

Run this command in terminal to see crash logs:
```bash
adb logcat | grep -i "exception\|error\|crash"
```

Or in Android Studio:
1. Open **Logcat** tab (bottom of screen)
2. Select your device/emulator
3. Filter by **Error** level
4. Look for stack traces

### Issue 3: Theme Issues

Check if the theme is causing crashes:

**Verify themes.xml contains all required styles:**
- ✅ TextHeading1
- ✅ TextHeading2
- ✅ TextHeading3
- ✅ TextBody
- ✅ TextBodySecondary
- ✅ TextLabel
- ✅ ButtonPrimary
- ✅ ButtonSecondary
- ✅ InputStyle
- ✅ CardStyle
- ✅ StatusBadgeWarning

### Issue 4: Missing Resources

Verify all drawable resources exist:
```bash
ls app/src/main/res/drawable/
```

Should include:
- ✅ ic_dashboard.xml
- ✅ ic_inventory.xml
- ✅ ic_sales.xml
- ✅ ic_reports.xml
- ✅ splash_background.xml

### Issue 5: Build Configuration

**Clean and Rebuild:**
```bash
cd "C:\Users\kgots\OneDrive\Documents\github\BusinessInventoryManagementSystem"
gradlew clean
gradlew assembleDebug
```

**Or in Android Studio:**
1. Build → Clean Project
2. Build → Rebuild Project
3. Run → Run 'app'

### Issue 6: Gradle Sync

If dependencies aren't syncing:
1. File → Invalidate Caches / Restart
2. File → Sync Project with Gradle Files
3. Wait for sync to complete

### Issue 7: Emulator/Device Issues

**Emulator:**
- Use API 24+ (minimum SDK)
- Try API 30 or 33 for best compatibility
- Ensure sufficient RAM allocated

**Physical Device:**
- Enable USB Debugging
- Check device is detected: `adb devices`
- Ensure Android version ≥ 7.0 (API 24)

## Step-by-Step Debugging

### Step 1: Check if App Installs
```bash
adb shell pm list packages | grep businessinventory
```

Should show:
```
package:com.example.businessinventorymanagementsystem
```

### Step 2: Try Launching Manually
```bash
adb shell am start -n com.example.businessinventorymanagementsystem/.SplashActivity
```

### Step 3: Check for Crashes
```bash
adb logcat -c  # Clear logs
adb shell am start -n com.example.businessinventorymanagementsystem/.SplashActivity
adb logcat | grep -E "AndroidRuntime|FATAL"
```

### Step 4: Check Permissions
```bash
adb shell dumpsys package com.example.businessinventorymanagementsystem | grep permission
```

## Common Error Messages

### "ClassNotFoundException"
**Cause**: Activity not found in manifest
**Solution**: Verify AndroidManifest.xml has all activities declared

### "InflateException"
**Cause**: XML layout has errors
**Solution**: Check all layout files for syntax errors

### "ResourcesNotFoundException"
**Cause**: Missing drawable/color/string resource
**Solution**: Verify all @drawable, @color, @string references exist

### "IllegalStateException"
**Cause**: Activity lifecycle issue
**Solution**: Check onCreate() methods don't have errors

## Quick Fixes to Try

### Fix 1: Simplify SplashActivity (Temporary)

Replace SplashActivity.java with minimal version:
```java
package com.example.businessinventorymanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Skip splash, go straight to Dashboard
        Intent intent = new Intent(this, com.example.businessinventorymanagementsystem.activities.DashboardActivity.class);
        startActivity(intent);
        finish();
    }
}
```

### Fix 2: Test DashboardActivity Directly

Update AndroidManifest.xml temporarily:
```xml
<activity
    android:name=".activities.DashboardActivity"
    android:exported="true">
    <intent-filter>
        <action android:name="android.intent.action.MAIN" />
        <category android:name="android.intent.category.LAUNCHER" />
    </intent-filter>
</activity>
```

### Fix 3: Check Theme Compatibility

Update themes.xml to use simpler parent:
```xml
<style name="Base.Theme.BusinessInventoryManagementSystem" parent="Theme.AppCompat.Light.NoActionBar">
```

## Verification Checklist

Before running, verify:

- [ ] **Java Version**: JDK 11 configured
- [ ] **Gradle Sync**: No errors in sync
- [ ] **Build Success**: "BUILD SUCCESSFUL" in console
- [ ] **APK Generated**: app/build/outputs/apk/debug/app-debug.apk exists
- [ ] **Device Connected**: Shows in `adb devices`
- [ ] **Installation Success**: No errors during install
- [ ] **Logcat Running**: Can see logs in Android Studio

## Advanced Debugging

### Enable Verbose Logging

Add to MainActivity onCreate():
```java
Log.d("MainActivity", "onCreate called");
```

### Check Memory
```bash
adb shell dumpsys meminfo com.example.businessinventorymanagementsystem
```

### Check App Size
```bash
ls -lh app/build/outputs/apk/debug/app-debug.apk
```

Should be around 5-10MB

## Still Not Working?

### Get Full Error Log
```bash
adb logcat -d > crash_log.txt
```

Then check crash_log.txt for:
- Fatal exceptions
- Class not found errors
- Resource errors
- Permission denials

### Test Individual Components

Create a simple test activity to verify basics work:
```java
public class TestActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TextView tv = new TextView(this);
        tv.setText("Test Activity Works!");
        setContentView(tv);
    }
}
```

## Contact Support

If still having issues, provide:
1. Full logcat output (first 100 lines after launch)
2. Build output from Gradle
3. Android version and device model
4. Steps that lead to the crash

## Success Indicators

App is working if you see:
1. Splash screen appears (AWS Squid Ink background)
2. Orange progress bar visible
3. Transitions to Dashboard after 2 seconds
4. Dashboard shows 4 metric cards
5. Bottom navigation is visible
6. Can tap navigation items

---

**Most Common Fix**: Clean build + Restart emulator
```bash
gradlew clean
gradlew assembleDebug
# Then restart emulator and reinstall
```
