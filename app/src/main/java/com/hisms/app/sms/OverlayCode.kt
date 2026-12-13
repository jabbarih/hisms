package com.hisms.app.sms

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

/**
 * A small card drawn above other apps, showing a bank code with a copy button.
 * It needs the "display over other apps" permission, which the user grants in settings.
 * It shows only the code and the sender, and closes itself after 30 seconds.
 */
object OverlayCode {
    private val handler = Handler(Looper.getMainLooper())
    private var current: View? = null

    fun canShow(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(context)

    fun show(context: Context, code: String, sender: String) {
        if (!canShow(context)) return
        val app = context.applicationContext
        handler.post {
            remove(app)
            val windowManager = app.getSystemService(WindowManager::class.java) ?: return@post
            val card = LinearLayout(app).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(40, 32, 40, 28)
                setBackgroundColor(Color.parseColor("#F2111827"))
            }
            card.addView(TextView(app).apply {
                text = "کد از $sender"
                setTextColor(Color.WHITE)
                textSize = 14f
            })
            card.addView(TextView(app).apply {
                text = code
                setTextColor(Color.WHITE)
                textSize = 30f
                setPadding(0, 8, 0, 16)
            })
            val buttons = LinearLayout(app).apply { orientation = LinearLayout.HORIZONTAL }
            buttons.addView(Button(app).apply {
                text = "کپی کد"
                setOnClickListener {
                    copy(app, code)
                    remove(app)
                }
            })
            buttons.addView(Button(app).apply {
                text = "بستن"
                setOnClickListener { remove(app) }
            })
            card.addView(buttons)

            val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            }
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
            )
            params.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            params.y = 120
            try {
                windowManager.addView(card, params)
                current = card
                handler.postDelayed({ remove(app) }, 30_000)
            } catch (e: Exception) {
                // the permission was removed or the window is not allowed
            }
        }
    }

    fun remove(context: Context) {
        val view = current ?: return
        current = null
        try {
            context.getSystemService(WindowManager::class.java)?.removeView(view)
        } catch (e: Exception) {
            // already gone
        }
    }

    private fun copy(context: Context, code: String) {
        context.getSystemService(ClipboardManager::class.java)
            ?.setPrimaryClip(ClipData.newPlainText("code", code))
        Toast.makeText(context, "کد کپی شد", Toast.LENGTH_SHORT).show()
    }
}
