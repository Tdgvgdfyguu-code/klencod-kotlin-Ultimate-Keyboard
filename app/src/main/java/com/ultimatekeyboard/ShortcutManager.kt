package com.ultimatekeyboard

import android.content.Context
import android.content.SharedPreferences

class ShortcutManager(context: Context) {

    // استخدام SharedPreferences لحفظ البيانات بشكل دائم في الهاتف
    private val prefs: SharedPreferences = context.getSharedPreferences("UltimateKeyboardShortcuts", Context.MODE_PRIVATE)

    // دالة لحفظ اختصار جديد (مثلاً: اختصار "ty" يعطي "Thank You")
    fun saveShortcut(shortcut: String, expansion: String) {
        // نقوم بتخزين الاختصار بحروف صغيرة لضمان عدم تكراره بحالات مختلفة
        prefs.edit().putString(shortcut.lowercase(), expansion).apply()
    }

    // دالة للبحث عن اختصار: إذا كتب المستخدم "ty"، نرجع له "Thank You"
    fun getShortcutExpansion(shortcut: String): String? {
        return prefs.getString(shortcut.lowercase(), null)
    }

    // دالة لحذف اختصار
    fun deleteShortcut(shortcut: String) {
        prefs.edit().remove(shortcut.lowercase()).apply()
    }

    // دالة لجلب جميع الاختصارات المحفوظة (سنحتاجها لاحقاً في شاشة الإعدادات)
    fun getAllShortcuts(): Map<String, *> {
        return prefs.all
    }
}