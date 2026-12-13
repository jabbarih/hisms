package com.hisms.app.data

import android.content.Context
import android.provider.BlockedNumberContract

/** Numbers blocked in the phone's own settings. Readable because Hisms is the default SMS app. */
object SystemBlocked {
    fun keys(context: Context): Set<String> = try {
        context.contentResolver.query(
            BlockedNumberContract.BlockedNumbers.CONTENT_URI,
            arrayOf(BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER),
            null, null, null
        )?.use { cursor ->
            val result = HashSet<String>()
            while (cursor.moveToNext()) {
                val number = cursor.getString(0)
                if (!number.isNullOrBlank()) result.add(phoneKey(number))
            }
            result
        } ?: emptySet()
    } catch (e: Exception) {
        emptySet()
    }
}
