package mk.rabota.app

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.webkit.JavascriptInterface

class RabotaStore(context: Context) : SQLiteOpenHelper(context, "rabota.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE app_state (state_key TEXT PRIMARY KEY NOT NULL, state_value TEXT NOT NULL)")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) { }

    @JavascriptInterface
    fun getItem(key: String): String? {
        readableDatabase.rawQuery(
            "SELECT state_value FROM app_state WHERE state_key = ?",
            arrayOf(key)
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }

    @JavascriptInterface
    fun setItem(key: String, value: String) {
        val values = ContentValues().apply {
            put("state_key", key)
            put("state_value", value)
        }
        writableDatabase.insertWithOnConflict(
            "app_state", null, values, SQLiteDatabase.CONFLICT_REPLACE
        )
    }
}
