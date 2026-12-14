package com.hisms.app.ui

import android.app.role.RoleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.provider.Telephony
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.hisms.app.R

/** The first-run screens: what Hisms is, becoming the default SMS app, and the permissions. */
@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    val context = LocalContext.current
    var page by remember { mutableStateOf(0) }
    var tick by remember { mutableStateOf(0) }
    var triedDefault by remember { mutableStateOf(false) }
    var triedPerms by remember { mutableStateOf(false) }

    val permissions = buildList {
        add(android.Manifest.permission.READ_SMS)
        add(android.Manifest.permission.SEND_SMS)
        add(android.Manifest.permission.RECEIVE_SMS)
        add(android.Manifest.permission.READ_CONTACTS)
        add(android.Manifest.permission.READ_PHONE_STATE)
        if (Build.VERSION.SDK_INT >= 33) add(android.Manifest.permission.POST_NOTIFICATIONS)
    }.toTypedArray()

    // read again after every answer, so the screen shows the real state
    val isDefault = remember(tick) { Telephony.Sms.getDefaultSmsPackage(context) == context.packageName }
    val permsGranted = remember(tick) {
        permissions.all { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }
    }

    val roleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { tick++ }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { tick++ }

    fun requestDefault() {
        if (Build.VERSION.SDK_INT >= 29) {
            val roles = context.getSystemService(RoleManager::class.java)
            if (roles != null && roles.isRoleAvailable(RoleManager.ROLE_SMS)) {
                roleLauncher.launch(roles.createRequestRoleIntent(RoleManager.ROLE_SMS))
                return
            }
        }
        roleLauncher.launch(
            Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT)
                .putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, context.packageName)
        )
    }

    val titles = listOf("به Hisms خوش آمدی", "Hisms را پیش‌فرض کن", "چند اجازه‌ی لازم")
    val bodies = listOf(
        "پیام‌هایت روی گوشی خودت می‌مانند؛ بدون حساب کاربری، بدون تبلیغ و بدون اینترنت.",
        "برای دریافت همیشگی پیام‌ها، Hisms باید پیامک پیش‌فرض گوشی باشد.",
        "برای خواندن و ارسال پیامک، نمایش نام مخاطبین، سیم‌کارت و اعلان‌ها به چند اجازه نیاز داریم. هر کدام را بعداً در تنظیمات هم می‌توانی ببینی."
    )
    val restrictedHint =
        "اگر پنجره‌ای نیامد یا چیزی ثبت نشد، گوشی احتمالاً «تنظیمات محدودشده» را بسته است. " +
            "در صفحه‌ی تنظیمات برنامه، از سه‌نقطه‌ی بالا گزینه‌ی «اجازه دادن به تنظیمات محدودشده» را بزن و دوباره امتحان کن."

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
            Image(
                painter = painterResource(R.drawable.hisms_logo),
                contentDescription = null,
                modifier = Modifier.size(width = 200.dp, height = 100.dp)
            )
            Spacer(Modifier.height(20.dp))
            Text(
                titles[page],
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            Text(
                bodies[page],
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(20.dp))

            if (page == 1) {
                if (isDefault) {
                    Text("Hisms هم‌اکنون پیامک پیش‌فرض است", color = MaterialTheme.colorScheme.primary)
                } else {
                    Button(onClick = { triedDefault = true; requestDefault() }) { Text("پیش‌فرض کردن") }
                    if (triedDefault) {
                        Spacer(Modifier.height(12.dp))
                        Text(restrictedHint, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                    }
                }
            }
            if (page == 2) {
                if (permsGranted) {
                    Text("همه‌ی اجازه‌ها داده شده‌اند", color = MaterialTheme.colorScheme.primary)
                } else {
                    Button(onClick = { triedPerms = true; permLauncher.launch(permissions) }) { Text("دادن اجازه‌ها") }
                    if (triedPerms) {
                        Spacer(Modifier.height(12.dp))
                        Text(restrictedHint, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                    }
                }
            }
            if ((page == 1 && !isDefault && triedDefault) || (page == 2 && !permsGranted && triedPerms)) {
                TextButton(onClick = {
                    context.startActivity(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                    )
                }) { Text("باز کردن تنظیمات برنامه") }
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
