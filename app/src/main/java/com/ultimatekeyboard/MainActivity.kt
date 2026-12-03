package com.ultimatekeyboard

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // إنشاء واجهة برمجياً (بدون الحاجة لملفات XML لتسهيل الأمر)
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER
        layout.setBackgroundColor(Color.parseColor("#1E1E1E"))
        layout.setPadding(50, 50, 50, 50)

        // عنوان التطبيق
        val title = TextView(this)
        title.text = "Ultimate Keyboard"
        title.textSize = 28f
        title.setTextColor(Color.WHITE)
        title.gravity = Gravity.CENTER
        layout.addView(title)

        // تعليمات
        val instructions = TextView(this)
        instructions.text = "\nالرجاء تفعيل لوحة المفاتيح ثم اختيارها كافتراضية.\n"
        instructions.setTextColor(Color.LTGRAY)
        instructions.gravity = Gravity.CENTER
        layout.addView(instructions)

        // زر 1: فتح إعدادات تفعيل لوحة المفاتيح
        val btnEnable = Button(this)
        btnEnable.text = "1. تفعيل لوحة المفاتيح"
        btnEnable.setOnClickListener {
            val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)
            startActivity(intent)
        }
        layout.addView(btnEnable)

        // مسافة بسيطة
        val space = TextView(this)
        space.text = "\n"
        layout.addView(space)

        // زر 2: فتح إعدادات اختيار لوحة المفاتيح الافتراضية
        val btnSelect = Button(this)
        btnSelect.text = "2. اختيار لوحة المفاتيح"
        btnSelect.setOnClickListener {
            val intent = Intent(Settings.ACTION_INPUT_METHOD_SUBTYPE_SETTINGS)
            startActivity(intent)
        }
        layout.addView(btnSelect)

        // تطبيق الواجهة
        setContentView(layout)
    }
}