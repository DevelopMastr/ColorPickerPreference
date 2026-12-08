![logo](./logotype.png)

# Android Color Picker

[![](https://jitpack.io/v/DevelopMastr/ColorPickerPreference.svg)](https://jitpack.io/#DevelopMastr/ColorPickerPreference)

`ColorPickerPreference` — это легкая библиотека AndroidX для выбора цвета через диалоговое окно или напрямую в `PreferenceScreen`.

## Подключение

### Шаг 1. Добавьте репозиторий JitPack

В файл `settings.gradle` или `settings.gradle.kts`:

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

### Шаг 2. Добавьте зависимость

В `build.gradle` (или `build.gradle.kts`) вашего модуля:
```groovy
dependencies {
    implementation 'com.github.DevelopMastr:ColorPickerPreference:2.0.1'
}
```

## Использование

### Диалоговое окно (Java / Kotlin)
Создайте `PickerDialog` и вызовите `.show()`. Для включения прозрачности (alpha) передайте `true` третьим параметром:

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
        // color — выбранный пользователем цвет
    }

    @Override
    public void onCancel(PickerDialog dialog) {
        // нажата кнопка отмена
    }
});
dialog.show();
```

### Настройки (`Preference`)
Добавьте виджет в ваш XML-файл настроек:
```xml
<com.dm.ColorPickerPreference.widget.PickerPreference
    android:key="your_preference_key"
    android:defaultValue="#FF6699CC"
    app:supportsAlpha="true"
    android:title="Pick a color" />
```
