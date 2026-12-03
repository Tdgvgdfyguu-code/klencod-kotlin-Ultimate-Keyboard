package com.ultimatekeyboard

import android.content.Context
import android.content.SharedPreferences

class SettingsManager(context: Context) {

    // ملف تخزين الإعدادات
    private val prefs: SharedPreferences = context.getSharedPreferences("UltimateKeyboardSettings", Context.MODE_PRIVATE)
    
    // مفاتيح الإعدادات
    private val KEY_VIBRATE = "vibrate_on_keypress"
    private val KEY_SOUND = "sound_on_keypress"

    // دالة لمعرفة هل الاهتزاز مفعل (الافتراضي: نعم)
    fun isVibrateEnabled(): Boolean {
        return prefs.getBoolean(KEY_VIBRATE, true)
    }

    // دالة لتفعيل أو إلغاء الاهتزاز
    fun setVibrateEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_VIBRATE, enabled).apply()
    }

    // دالة لمعرفة هل الصوت مفعل (الافتراضي: لا)
    fun isSoundEnabled(): Boolean {
        return prefs.getBoolean(KEY_SOUND, false)
    }

    // دالة لتفعيل أو إلغاء الصوت
    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND, enabled).apply()
    }
}