package com.ultimatekeyboard

import android.content.Context
import android.content.SharedPreferences

class LanguageManager(context: Context) {

    // ملف التخزين الخاص بإعدادات اللغة
    private val prefs: SharedPreferences = context.getSharedPreferences("UltimateKeyboardLang", Context.MODE_PRIVATE)
    private val KEY_LANGUAGE = "current_language"

    // دالة للحصول على اللغة الحالية (الافتراضي هو الإنجليزية "en")
    fun getCurrentLanguage(): String {
        return prefs.getString(KEY_LANGUAGE, "en") ?: "en"
    }

    // دالة لحفظ اللغة الجديدة
    fun saveCurrentLanguage(lang: String) {
        prefs.edit().putString(KEY_LANGUAGE, lang).apply()
    }

    // دالة لتبديل اللغة (إذا كانت إنجليزي تصبح عربي، والعكس)
    fun toggleLanguage(): String {
        val current = getCurrentLanguage()
        val next = if (current == "en") "ar" else "en"
        saveCurrentLanguage(next)
        return next
    }
}