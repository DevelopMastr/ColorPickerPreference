![logo](./logotype.png)

# Android Color Picker

[![](https://jitpack.io/v/DevelopMastr/ColorPickerPreference.svg)](https://jitpack.io/#DevelopMastr/ColorPickerPreference)

`ColorPickerPreference` is a lightweight AndroidX library for picking colors via a dialog or directly inside a `PreferenceScreen`.

![Preview](./screenshot.png)
![Preview](./screenshot_alpha.png)

## Setup

### Step 1. Add the JitPack repository
Add JitPack to your `settings.gradle` or `settings.gradle.kts` file (keep your existing repository blocks unchanged).

**Kotlin DSL (`settings.gradle.kts`):**
```kotlin
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

**Groovy (`settings.gradle`):**
```groovy
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url 'https://jitpack.io' }
    }
}
```

### Step 2. Add the dependency

In your module's `build.gradle` (или `build.gradle.kts`)
```groovy
dependencies {
    implementation 'com.github.DevelopMastr:ColorPickerPreference:2.0.1'
}
```

## Usage

### Dialog (Java / Kotlin)
Create a PickerDialog instance and call .show(). Pass true as the third parameter to enable alpha (transparency) support:

**kotlin:**
```kotlin
PickerDialog(this, initialColor, true, object : PickerDialog.OnColorPickerListener {
    override fun onOk(dialog: PickerDialog, color: Int) {}
    override fun onCancel(dialog: PickerDialog) {}
}).show()
```

**Java:**
```java
PickerDialog dialog = new PickerDialog(this, initialColor, true, new PickerDialog.OnColorPickerListener() {
    @Override
    public void onOk(PickerDialog dialog, int color) {
        // selected color
    }

    @Override
    public void onCancel(PickerDialog dialog) {
        // canceled
    }
});
dialog.show();
```

## Preference (`Preference`)
Add the widget to your XML preferences screen:
```xml
<com.dm.ColorPickerPreference.widget.PickerPreference
    android:key="your_preference_key"
    android:defaultValue="#FF6699CC"
    app:supportsAlpha="true"
    android:title="Pick a color" />
```
