package com.hisms.app.data

import android.content.ContentValues
import android.content.Context
import android.provider.ContactsContract.CommonDataKinds.Phone
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Makes Iranian phone numbers in the phone's contacts look the same: 09123456789. */
object ContactNormalizer {

    private fun asciiDigits(s: String): String = buildString {
        for (c in s) {
            when (c) {
                in '\u06F0'..'\u06F9' -> append('0' + (c - '\u06F0'))
                in '\u0660'..'\u0669' -> append('0' + (c - '\u0660'))
                in '0'..'9' -> append(c)
            }
        }
    }

    /** The new form of an Iranian number, or null when the number is not Iranian or is already in that form. */
    fun normalize(raw: String): String? {
        var digits = asciiDigits(raw)
        if (digits.startsWith("0098")) digits = digits.drop(4)
        else if (digits.startsWith("98") && digits.length >= 11) digits = digits.drop(2)
        else if (digits.startsWith("9") && digits.length == 10) digits = digits
        else if (digits.startsWith("0")) return if (digits == raw.filter { it.isDigit() }) null else digits
        if (digits.length < 10) return null
        val result = "0" + digits
        return if (result.length == 11 && result.startsWith("09")) result else result
    }

    /** Runs the change. Returns a short message for the user. */
    fun run(context: Context): String {
        val resolver = context.contentResolver
        val changes = mutableListOf<Triple<Long, String, String>>()
        val cursor = resolver.query(
            Phone.CONTENT_URI,
            arrayOf(Phone._ID, Phone.NUMBER),
            null, null, null
        ) ?: return "خواندن مخاطبین ممکن نشد"
        cursor.use { c ->
            while (c.moveToNext()) {
                val id = c.getLong(0)
                val old = c.getString(1) ?: continue
                val new = normalize(old) ?: continue
                if (new != old) changes.add(Triple(id, old, new))
            }
        }
        if (changes.isEmpty()) return "همه‌ی شماره‌ها از قبل مرتب‌اند"

        // a backup first, so the old numbers can be read again
        val backup = JSONArray()
        changes.forEach { (id, old, new) ->
            backup.put(JSONObject().put("id", id).put("old", old).put("new", new))
        }
        File(context.filesDir, "contacts_backup_${System.currentTimeMillis()}.json").writeText(backup.toString())

        var done = 0
        changes.forEach { (id, _, new) ->
            val values = ContentValues().apply { put(Phone.NUMBER, new) }
            done += resolver.update(Phone.CONTENT_URI, values, "${Phone._ID} = ?", arrayOf(id.toString()))
        }
        return "$done شماره مرتب شد. نسخه‌ی پشتیبان در برنامه ذخیره شد."
    }
}
