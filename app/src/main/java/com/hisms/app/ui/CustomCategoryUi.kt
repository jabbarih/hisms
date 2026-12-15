package com.hisms.app.ui

import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.hisms.app.data.CustomCategory

/** Colours a user can give to a category. */
val categoryColors = listOf(
    Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF10B981),
    Color(0xFF3B82F6), Color(0xFF8B5CF6), Color(0xFFEC4899)
)

/** Icons a user can give to a category: key -> icon. */
val categoryIcons: Map<String, ImageVector> = linkedMapOf(
    "star" to Icons.Filled.Star,
    "heart" to Icons.Filled.Favorite,
    "home" to Icons.Filled.Home,
    "shop" to Icons.Filled.ShoppingCart,
    "person" to Icons.Filled.Person,
    "info" to Icons.Filled.Info
)

fun categoryColor(cat: CustomCategory): Color = categoryColors[cat.colorIndex % categoryColors.size]

/** Asks for the name, colour and icon of a new category. */
@Composable
fun CategoryEditorDialog(onDismiss: () -> Unit, onSave: (String, Int, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var colorIndex by remember { mutableStateOf(0) }
    var iconKey by remember { mutableStateOf(categoryIcons.keys.first()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("دسته‌ی جدید") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 20) name = it },
                    singleLine = true,
                    label = { Text("نام دسته") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(14.dp))
                Text("رنگ", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categoryColors.forEachIndexed { i, c ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(c)
                                .clickable { colorIndex = i },
                            contentAlignment = Alignment.Center
                        ) {
                            if (colorIndex == i) Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White)
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text("آیکون", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categoryIcons.forEach { (key, icon) ->
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .clickable { iconKey = key },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                icon,
                                contentDescription = null,
                                tint = if (iconKey == key) categoryColors[colorIndex] else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank(), onClick = { onSave(name.trim(), colorIndex, iconKey) }) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

/** Chooses the category of one contact (or none). */
@Composable
fun CategoryPickDialog(
    categories: List<CustomCategory>,
    current: String?,
    onPick: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("دسته‌ی این مخاطب") },
        text = {
            Column {
                TextButton(onClick = { onPick(null) }) { Text(if (current == null) "✓ بدون دسته" else "بدون دسته") }
                categories.forEach { cat ->
                    TextButton(onClick = { onPick(cat.id) }) {
                        Text(if (cat.id == current) "✓ ${cat.name}" else cat.name)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("بستن") } }
    )
}

/** Background numbers and their names, as used by the chat backgrounds. */
val wallpaperNames: Map<Int, String> = linkedMapOf(
    0 to "بی‌رنگ", 1 to "آبی و بنفش", 2 to "سبز", 3 to "سرمه‌ای", 4 to "خاکستری",
    5 to "نیلی", 6 to "نارنجی", 7 to "گلی", 8 to "فیروزه‌ای"
)

/** Chooses the background of one conversation (or the default one). */
@Composable
fun ContactWallpaperDialog(current: Int?, onPick: (Int?) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("پس‌زمینه‌ی این گفتگو") },
        text = {
            Column {
                TextButton(onClick = { onPick(null) }) { Text(if (current == null) "✓ پیش‌فرض" else "پیش‌فرض") }
                wallpaperNames.forEach { (key, name) ->
                    TextButton(onClick = { onPick(key) }) { Text(if (current == key) "✓ $name" else name) }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("بستن") } }
    )
}
