package com.ultimatekeyboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View

class KeyboardView(context: Context) : View(context) {

    // أدوات الرسم (الفرشاة)
    private val bgPaint = Paint()
    private val keyPaint = Paint()
    private val textPaint = Paint()

    // متغيرات حالة اللوحة
    private var currentLang = "en"
    private var isShift = false
    private var listener: OnKeyListener? = null

    // هيكل بيانات يمثل كل زر (النص، الكود، ومكانه على الشاشة)
    data class Key(val label: String, val code: String, val rect: RectF = RectF())

    // قائمة الأزرار الحالية
    private var keysList: List<Key> = emptyList()

    init {
        // إعداد لون خلفية اللوحة (رمادي غامق)
        bgPaint.color = Color.parseColor("#2C2C2C")
        
        // إعداد لون الأزرار (رمادي فاتح)
        keyPaint.color = Color.parseColor("#4A4A4A")
        
        // إعداد خط الحروف (أبيض، حجم 40، محاذاة في المنتصف)
        textPaint.color = Color.WHITE
        textPaint.textSize = 40f
        textPaint.textAlign = Paint.Align.CENTER

        // بناء اللوحة الافتراضية (إنجليزي)
        buildLayout("en", false)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        // 1. رسم خلفية اللوحة بالكامل
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // 2. رسم الأزرار والحروف
        for (key in keysList) {
            // رسم مستطيل الزر بحواف دائرية
            canvas.drawRoundRect(key.rect, 15f, 15f, keyPaint)
            
            // حساب مكان النص ليكون في منتصف الزر بالضبط
            val textVerticalCenter = key.rect.centerY() - ((textPaint.descent() + textPaint.ascent()) / 2)
            
            // رسم النص داخل الزر
            canvas.drawText(key.label, key.rect.centerX(), textVerticalCenter, textPaint)
        }
    }
        // دالة تحدد ارتفاع اللوحة على الشاشة
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val height = (resources.displayMetrics.heightPixels * 0.35).toInt() // تأخذ 35% من الشاشة
        setMeasuredDimension(width, height)
    }

    // دالة بناء وتوزيع الأزرار بناءً على اللغة
    private fun buildLayout(lang: String, shift: Boolean) {
        keysList = emptyList()
        val w = width.toFloat()
        val h = height.toFloat()
        val keyGap = 6f // المسافة بين الأزرار
        
        // مصفوفات الحروف
        val englishLower = listOf("q","w","e","r","t","y","u","i","o","p", "a","s","d","f","g","h","j","k","l", "SHIFT","z","x","c","v","b","n","m","DEL", "CTRL","LANG","SPACE","ENTER")
        val englishUpper = listOf("Q","W","E","R","T","Y","U","I","O","P", "A","S","D","F","G","H","J","K","L", "SHIFT","Z","X","C","V","B","N","M","DEL", "CTRL","LANG","SPACE","ENTER")
        val arabic = listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ","ح", "ش","س","ي","ب","ل","ا","ت","ن","م","ك", "SHIFT","ظ","ط","ذ","د","ز","ر","و","DEL", "CTRL","LANG","SPACE","ENTER")
        
        // تحديد مصفوفة الحروف الحالية
        val chars = when {
            lang == "ar" -> arabic
            shift -> englishUpper
            else -> englishLower
        }

        // حساب أماكن الأزرار (4 صفوف)
        var charIndex = 0
        for (row in 0 until 4) {
            val keysInRow = when(row) {
                0 -> 10 // الصف الأول: 10 أزرار
                1 -> 9  // الصف الثاني: 9 أزرار (سنقوم بتوسيطها)
                2 -> 9  // الصف الثالث: 9 أزرار
                else -> 4 // الصف الرابع: 4 أزرار (مسافة، إدخال، إلخ)
            }

            val rowHeight = h / 4
            // حساب عرض الزر (إذا كان الصف الرابع، نعطي الأزرار مساحات مختلفة)
            var keyWidth = w / keysInRow
            var startX = 0f

            // توسيط الصف الثاني والثالث
            if (row == 1) {
                keyWidth = w / 9.5f
                startX = keyWidth / 2
            } else if (row == 2) {
                keyWidth = w / 9.5f
                startX = keyWidth / 2
            } else if (row == 3) {
                keyWidth = w / 4f
            }

            for (col in 0 until keysInRow) {
                if (charIndex >= chars.size) break
                val char = chars[charIndex]
                
                // تخصيص عرض أكبر لزر المسافة
                var currentWidth = keyWidth - keyGap
                if (char == "SPACE") currentWidth = (keyWidth * 1.5f) - keyGap

                // حساب إحداثيات الزر (المستطيل)
                val left = startX + (col * keyWidth) + (keyGap / 2)
                val top = (row * rowHeight) + (keyGap / 2)
                val right = left + currentWidth
                val bottom = top + rowHeight - keyGap

                val rect = RectF(left, top, right, bottom)
                
                // إضافة الزر إلى القائمة (النص المعروض، والكود الذي سيرسل)
                val code = if (char.length > 1) char else char
                keysList = keysList + Key(char, code, rect)
                
                charIndex++
            }
        }
        
        // إذا كانت لغة عربية، نقوم بتعديل بسيط لتوسيط أزرار الصف الثالث
        invalidate() // إعادة رسم الشاشة
    }

    // دالة يتم استدعاؤها من الخدمة لتحديث شكل اللوحة
    fun updateLayout(lang: String, shift: Boolean) {
        currentLang = lang
        isShift = shift
        buildLayout(lang, shift)
    }

    // دالة اكتشاف لمس المستخدم للشاشة
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val x = event.x
            val y = event.y
            
            // البحث عن الزر الذي تم لمسه
            for (key in keysList) {
                if (key.rect.contains(x, y)) {
                    // إرسال إشارة بالزر المضغوط إلى الخدمة
                    listener?.onKey(key.code, key.label)
                    
                    // تأثير بصري بسيط عند الضغط (اختياري)
                    invalidate()
                    break
                }
            }
        }
        return true
    }

    // واجهة لربط الأزرار بالخدمة
    interface OnKeyListener {
        fun onKey(keyCode: String, text: String?)
    }

    fun setOnKeyListener(l: OnKeyListener) {
        listener = l
    }

} // هذا القوس يغلق كلاس KeyboardView بالكامل