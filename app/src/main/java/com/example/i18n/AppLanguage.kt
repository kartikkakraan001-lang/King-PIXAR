package com.example.i18n

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

enum class AppLanguage(val code: String, val shortLabel: String, val nativeName: String) {
    EN("en", "EN", "English"),
    HI("hi", "हिंदी", "हिंदी");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EN
    }
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.EN }

fun applyAppLocale(context: Context, language: AppLanguage): Context {
    val locale = Locale.forLanguageTag(language.code)
    Locale.setDefault(locale)
    val config = Configuration(context.resources.configuration)
    config.setLocale(locale)
    return context.createConfigurationContext(config)
}
