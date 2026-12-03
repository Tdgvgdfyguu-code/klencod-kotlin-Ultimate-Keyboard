package com.ultimatekeyboard

import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo

class KeyboardService : InputMethodService() {

    private var keyboardView: KeyboardView? = null
    var currentLanguage = "en"
    var isShiftPressed = false
    var isCtrlPressed = false

    override fun onCreateInputView(): View {
        keyboardView = KeyboardView(this)
        
        keyboardView?.setOnKeyListener(object : KeyboardView.OnKeyListener {
            override fun onKey(keyCode: String, text: String?) {
                handleKeyPress(keyCode, text)
            }
        })
        
        return keyboardView!!
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        isShiftPressed = false
        isCtrlPressed = false
        keyboardView?.updateLayout(currentLanguage, isShiftPressed)
    }

    override fun onFinishInput() {
        super.onFinishInput()
        keyboardView = null
    }

    private fun handleKeyPress(keyCode: String, text: String?) {
        val inputConnection = currentInputConnection ?: return

        when (keyCode) {
            "DEL" -> {
                val selectedText = inputConnection.getSelectedText(0)
                if (selectedText.isNullOrEmpty()) {
                    inputConnection.deleteSurroundingText(1, 0)
                } else {
                    inputConnection.commitText("", 1)
                }
            }
            "ENTER" -> {
                inputConnection.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                inputConnection.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
            }
            "SPACE" -> {
                inputConnection.commitText(" ", 1)
            }
            "SHIFT" -> {
                isShiftPressed = !isShiftPressed
                keyboardView?.updateLayout(currentLanguage, isShiftPressed)
            }
            "CTRL" -> {
                isCtrlPressed = !isCtrlPressed
            }
            "LANG" -> {
                currentLanguage = if (currentLanguage == "en") "ar" else "en"
                isShiftPressed = false
                keyboardView?.updateLayout(currentLanguage, isShiftPressed)
            }
            else -> {
                if (isCtrlPressed) {
                    when (text?.lowercase()) {
                        "c" -> inputConnection.performContextMenuAction(android.R.id.copy)
                        "v" -> inputConnection.performContextMenuAction(android.R.id.paste)
                        "x" -> inputConnection.performContextMenuAction(android.R.id.cut)
                        "a" -> inputConnection.performContextMenuAction(android.R.id.selectAll)
                    }
                    isCtrlPressed = false
                } else if (text != null) {
                    var finalText = text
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
}