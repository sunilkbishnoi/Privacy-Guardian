# Sensitive Resource Access Detection Methods

This document explores methods for detecting when apps access sensitive resources like microphone, camera, location, and files on Android devices.

## Android Privacy Features Overview

Android has implemented several privacy-enhancing features that can be leveraged for our privacy monitoring app:

### 1. Privacy Dashboard (Android 12+)
- Shows which apps have accessed camera, microphone, and location in the last 24 hours
- Provides a timeline of when different apps accessed sensitive data
- Available through system settings

### 2. Permission Indicators
- Visual indicators appear in the status bar when an app is using camera or microphone
- Green icons in the top-right corner of the screen indicate active usage
- Users can tap these indicators to see which app is currently using the resource

### 3. Permission Toggles
- System-wide toggles to disable camera and microphone access for all apps
- Available in Quick Settings and Privacy settings

## Detection Methods for Privacy Monitoring App

### 1. UsageStatsManager API
The UsageStatsManager is a system service that provides access to device usage history and statistics.

**Implementation Requirements:**
- Requires `android.permission.PACKAGE_USAGE_STATS` permission
- User must explicitly grant this permission through system settings
- Data is aggregated into time intervals (days, weeks, months, years)

**Code Example:**
```kotlin
// Request permission
val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
startActivity(intent)

// Check if permission is granted
fun hasUsageStatsPermission(): Boolean {
    val appOps = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    val mode = appOps.checkOpNoThrow(
        AppOpsManager.OPSTR_GET_USAGE_STATS,
        Process.myUid(),
        packageName
    )
    return mode == AppOpsManager.MODE_ALLOWED
}

// Query usage stats
val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
val endTime = System.currentTimeMillis()
val startTime = endTime - 24 * 60 * 60 * 1000 // Last 24 hours
val usageStats = usageStatsManager.queryUsageStats(
    UsageStatsManager.INTERVAL_DAILY,
    startTime,
    endTime
)
```

**Limitations:**
- Cannot directly detect when an app accesses specific resources (camera, mic)
- Only provides information about app usage time, not specific permission usage
- Requires user to grant special permission

### 2. Accessibility Service
Accessibility services can monitor UI events and potentially detect when apps are using certain permissions.

**Implementation Requirements:**
- Requires `android.permission.BIND_ACCESSIBILITY_SERVICE` permission
- User must explicitly enable the accessibility service
- Service must be declared in the manifest with specific capabilities

**Potential Approach:**
- Monitor for UI changes that indicate camera/microphone usage (like camera viewfinder)
- Look for specific UI elements or patterns that suggest resource usage
- Track when permission dialogs appear

**Limitations:**
- High battery consumption
- Cannot directly detect background resource usage
- Reliability issues as UI patterns vary across apps
- May be restricted by Google Play Store policies for non-accessibility purposes

### 3. Privacy Dashboard Integration (Android 12+)
Our app can provide a rationale for data access that appears in the Privacy Dashboard.

**Implementation Requirements:**
- Add an activity with `android:permission="android.permission.START_VIEW_PERMISSION_USAGE"`
- Add intent filters for `android.intent.action.VIEW_PERMISSION_USAGE` and `android.intent.action.VIEW_PERMISSION_USAGE_FOR_PERIOD`

**Limitations:**
- Only provides integration with existing system dashboard
- Cannot directly access other apps' permission usage data

### 4. Camera and Microphone Indicators Detection
For Android 12+, we can detect the bounds where privacy indicators appear.

**Code Example:**
```kotlin
view.setOnApplyWindowInsetsListener { view, windowInsets ->
    val indicatorBounds = windowInsets.getPrivacyIndicatorBounds()
    // Detect if indicators are visible
    windowInsets
}
```

**Limitations:**
- Cannot directly determine which app is using the resource
- Only indicates current usage, not historical data

### 5. Permission Manager and Package Manager
We can query the system to determine which apps have been granted specific permissions.

**Implementation:**
```kotlin
val packageManager = context.packageManager
val packages = packageManager.getInstalledPackages(PackageManager.GET_PERMISSIONS)

packages.forEach { packageInfo ->
    packageInfo.requestedPermissions?.forEachIndexed { index, permission ->
        val isGranted = packageInfo.requestedPermissionsFlags[index] and 
                        PackageInfo.REQUESTED_PERMISSION_GRANTED != 0
        
        if (isGranted && (permission == Manifest.permission.CAMERA || 
                          permission == Manifest.permission.RECORD_AUDIO ||
                          permission == Manifest.permission.ACCESS_FINE_LOCATION)) {
            // App has permission granted
        }
    }
}
```

**Limitations:**
- Only shows which permissions are granted, not when they are actively used
- Cannot detect actual resource access events

## Workarounds for Non-Rooted Devices

Since direct detection of resource access is limited on non-rooted devices, we can implement these workarounds:

1. **Periodic Permission Checking**:
   - Regularly check which apps have permissions granted
   - Compare with previous state to detect changes
   - Log when new permissions are granted

2. **Indicator Monitoring**:
   - On Android 12+, monitor for the appearance of privacy indicators
   - Log when indicators appear, suggesting resource usage
   - Cannot determine which app, but can timestamp the event

3. **Background Service with Foreground Notification**:
   - Run a persistent service to monitor system state
   - Use low-power techniques to minimize battery impact
   - Provide real-time notifications when indicators are detected

4. **User-Assisted Logging**:
   - Provide a quick settings tile or widget for users to manually log when they notice resource usage
   - Combine with automated detection for a more complete picture

## Recommended Approach

For our privacy monitoring app, a hybrid approach is recommended:

1. **Core Functionality (Non-Root)**:
   - Implement UsageStatsManager to track app usage times
   - Query PackageManager to monitor which apps have sensitive permissions
   - On Android 12+, detect privacy indicators to infer resource usage
   - Provide Privacy Dashboard integration

2. **Enhanced Functionality (Root, if available)**:
   - If the device is rooted, implement direct monitoring of system logs
   - Access system services directly for more accurate detection

3. **User Education**:
   - Clearly explain the limitations of detection on non-rooted devices
   - Provide guidance on using Android's built-in privacy features
   - Offer tips for identifying suspicious app behavior

This approach balances technical limitations with practical utility, providing value to users while working within Android's security model.
