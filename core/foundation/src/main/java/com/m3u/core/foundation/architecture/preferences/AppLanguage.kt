package com.m3u.core.foundation.architecture.preferences

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.os.LocaleListCompat
import com.m3u.i18n.R
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

enum class AppLanguage(val languageTag: String?) {
    SYSTEM(null),
    ENGLISH("en"),
    TURKISH("tr-TR");

    val storageValue: String get() = languageTag.orEmpty()

    companion object {
        val DEFAULT: AppLanguage = SYSTEM

        fun fromStorage(value: String?): AppLanguage =
            entries.firstOrNull { language -> language.storageValue == value } ?: DEFAULT
    }
}

fun appLanguageLocaleList(language: AppLanguage): LocaleListCompat =
    language.languageTag
        ?.let(LocaleListCompat::forLanguageTags)
        ?: LocaleListCompat.getEmptyLocaleList()

fun applyAppLanguage(language: AppLanguage) {
    val target = appLanguageLocaleList(language)
    val current = AppCompatDelegate.getApplicationLocales()
    if (current.toLanguageTags() != target.toLanguageTags()) {
        AppCompatDelegate.setApplicationLocales(target)
    }
}

@Composable
fun rememberAppliedAppLanguage(): AppLanguage {
    val dataStore = LocalContext.current.settings
    val loadedLanguage by produceState<AppLanguage?>(initialValue = null, dataStore) {
        dataStore.data
            .map { preferences ->
                AppLanguage.fromStorage(preferences[PreferencesKeys.APP_LANGUAGE])
            }
            .distinctUntilChanged()
            .collect { language -> value = language }
    }
    loadedLanguage?.let { language ->
        LaunchedEffect(language) {
            applyAppLanguage(language)
        }
    }
    return loadedLanguage ?: AppLanguage.DEFAULT
}

@Composable
fun AppLanguage.displayName(): String = stringResource(
    when (this) {
        AppLanguage.SYSTEM -> R.string.ui_language_system
        AppLanguage.ENGLISH -> R.string.ui_language_english
        AppLanguage.TURKISH -> R.string.ui_language_turkish
    }
)
