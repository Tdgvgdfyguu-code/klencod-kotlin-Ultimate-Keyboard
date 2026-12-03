package com.ultimatekeyboard

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseManager(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "UltimateKeyboardDB.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_WORDS = "user_words"
        private const val COLUMN_ID = "id"
        private const val COLUMN_WORD = "word"
    }

    // يتم استدعاء هذه الدالة عند إنشاء قاعدة البيانات لأول مرة
    override fun onCreate(db: SQLiteDatabase?) {
        val createTableQuery = "CREATE TABLE $TABLE_WORDS (" +
                "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_WORD TEXT)"
        db?.execSQL(createTableQuery)
    }

    // يتم استدعاؤها إذا قمنا بتغيير إصدار قاعدة البيانات مستقبلاً
    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_WORDS")
        onCreate(db)
    }

    // دالة لإضافة كلمة جديدة إلى قاعدة البيانات (لتجنب تكرارها)
    fun addWord(word: String) {
        val db = this.writableDatabase
        
        // نتحقق أولاً إذا كانت الكلمة موجودة
        val cursor = db.query(TABLE_WORDS, arrayOf(COLUMN_WORD), "$COLUMN_WORD = ?", arrayOf(word), null, null, null)
        if (cursor.count == 0) {
            val values = ContentValues().apply {
                put(COLUMN_WORD, word)
            }
            db.insert(TABLE_WORDS, null, values)
        }
        cursor.close()
        db.close()
    }

    // دالة لجلب جميع الكلمات المحفوظة
    fun getAllWords(): List<String> {
        val wordList = mutableListOf<String>()
        val db = this.readableDatabase
        val cursor = db.query(TABLE_WORDS, arrayOf(COLUMN_WORD), null, null, null, null, null)
        
        if (cursor.moveToFirst()) {
            do {
                val word = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WORD))
                wordList.add(word)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return wordList
    }
}