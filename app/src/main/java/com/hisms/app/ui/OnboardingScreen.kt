package com.hisms.app.ui

import android.content.Intent
import android.provider.Telephony
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** The first-run screens: what Hisms is, becoming the default SMS app, and the permissions. */
@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    val context = LocalContext.current
    var page by remember { mutableStateOf(0) }
    val isDefault = Telephony.Sms.getDefaultSmsPackage(context) == context.packageName

    val permissions = buildList {
        add(android.Manifest.permission.READ_SMS)
        add(android.Manifest.permission.SEND_SMS)
        add(android.Manifest.permission.RECEIVE_SMS)
        add(android.Manifest.permission.READ_CONTACTS)
        add(android.Manifest.permission.READ_PHONE_STATE)
        if (android.os.Build.VERSION.SDK_INT >= 33) add(android.Manifest.permission.POST_NOTIFICATIONS)
    }.toTypedArray()
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }

    val titles = listOf("به Hisms خوش آمدی", "Hisms را پیش‌فرض کن", "چند اجازه‌ی لازم")
    val bodies = listOf(
        "پیام‌هایت روی گوشی خودت می‌مانند؛ بدون حساب کاربری، بدون تبلیغ و بدون اینترنت.",
        "برای دریافت همیشگی پیام‌ها، Hisms باید پیامک پیش‌فرض گوشی باشد.",
        "برای خواندن و ارسال پیامک، نمایش نام مخاطبین، سیم‌کارت و اعلان‌ها به چند اجازه نیاز داریم. هر کدام را بعداً در تنظیمات هم می‌توانی ببینی."
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                titles[page],
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            Text(
                bodies[page],
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            if (page == 1) {
                if (isDefault) {
                    Text("Hisms هم‌اکنون پیامک پیش‌فرض است", color = MaterialTheme.colorScheme.primary)
                } else {
                    Button(onClick = {
                        context.startActivity(
                            Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT)
                                .putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, context.packageName)
                        )
                    }) { Text("پیش‌فرض کردن") }
                }
            }
            if (page == 2) {
                Button(onClick = { permLauncher.launch(permissions) }) { Text("دادن اجازه‌ها") }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onDone) { Text("رد کردن") }
            Button(onClick = { if (page < 2) page++ else onDone() }) {
                Text(if (page < 2) "بعدی" else "شروع")
            }
        }
    }
}
