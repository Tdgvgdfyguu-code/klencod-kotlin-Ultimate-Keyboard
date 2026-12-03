package com.ultimatekeyboard

import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo

class KeyboardService : InputMethodService() {

    // متغير للتحكم في واجهة اللوحة
    private var keyboardView: KeyboardView? = null
    
    // متغيرات حالة اللوحة (اللغة، زر Shift، زر Ctrl)
    var currentLanguage = "en"
    var isShiftPressed = false
    var isCtrlPressed = false

    override fun onCreateInputView(): View {
        // هنا نقوم بإنشاء واجهة اللوحة الخاصة بنا وربطها بالخدمة
        keyboardView = KeyboardView(this)
        
        // نضع مستمعاً للأزرار لكي نرسل ضغطات المستخدم إلى دالة المعالجة
        keyboardView?.setOnKeyListener(object : KeyboardView.OnKeyListener {
    override fun onKey(keyCode: String, text: String?) {
        handleKeyPress(keyCode, text)
    }
})
        
        return keyboardView!!
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        // يتم استدعاء هذه الدالة كلما ظهرت اللوحة على الشاشة
        // نقوم بإعادة ضبط زر Shift وإعادة رسم اللوحة
        isShiftPressed = false
        isCtrlPressed = false
        keyboardView?.updateLayout(currentLanguage, isShiftPressed)
    }

    override fun onFinishInput() {
        super.onFinishInput()
        // يتم استدعاء هذه الدالة عند إخفاء اللوحة
        keyboardView = null
    }
}
    // دالة معالجة ضغطات الأزرار وإرسالها إلى النظام
    private fun handleKeyPress(keyCode: String, text: String?) {
        val inputConnection = currentInputConnection ?: return

        when (keyCode) {
            "DEL" -> {
                // مسح الحرف الذي قبل المؤشر (أو مسح النص المحدد)
                val selectedText = inputConnection.getSelectedText(0)
                if (selectedText.isNullOrEmpty()) {
                    inputConnection.deleteSurroundingText(1, 0)
                } else {
                    inputConnection.commitText("", 1)
                }
            }
            "ENTER" -> {
                // إرسال زر الإدخال (Enter)
                inputConnection.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                inputConnection.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
            }
            "SPACE" -> {
                // كتابة مسافة
                inputConnection.commitText(" ", 1)
            }
            "SHIFT" -> {
                // تفعيل أو إلغاء تفعيل زر Shift
                isShiftPressed = !isShiftPressed
                keyboardView?.updateLayout(currentLanguage, isShiftPressed)
            }
            "CTRL" -> {
                // تفعيل أو إلغاء تفعيل زر Ctrl
                isCtrlPressed = !isCtrlPressed
            }
            "LANG" -> {
                // التبديل بين اللغات (عربي / إنجليزي)
                currentLanguage = if (currentLanguage == "en") "ar" else "en"
                isShiftPressed = false // إعادة ضبط Shift عند تغيير اللغة
                keyboardView?.updateLayout(currentLanguage, isShiftPressed)
            }
            else -> {
                // إذا كان زر Ctrl مفعل، نقوم بتنفيذ الاختصارات (نسخ، لصق، تحديد الكل)
                if (isCtrlPressed) {
                    when (text?.lowercase()) {
                        "c" -> inputConnection.performContextMenuAction(android.R.id.copy)
                        "v" -> inputConnection.performContextMenuAction(android.R.id.paste)
                        "x" -> inputConnection.performContextMenuAction(android.R.id.cut)
                        "a" -> inputConnection.performContextMenuAction(android.R.id.selectAll)
                    }
                    isCtrlPressed = false // إلغاء تفعيل Ctrl بعد تنفيذ الاختصار
                } else if (text != null) {
                    // كتابة الحروف العادية
                    var finalText = text
                    // إذا كان Shift مفعل واللغة إنجليزية، نحول الحرف إلى حرف كبير
                    if (isShiftPressed && currentLanguage == "en") {
                        finalText = text.uppercase()
                        isShiftPressed = false
                        keyboardView?.updateLayout(currentLanguage, isShiftPressed)
                    }
                    inputConnection.commitText(finalText, 1)
                }
            }
        }
    }
} // هذا القوس يغلق كلاس KeyboardService بالكامل