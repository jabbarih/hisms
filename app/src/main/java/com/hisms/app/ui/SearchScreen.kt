package com.hisms.app.ui

import androidx.compose.foundation.layout.imePadding
import com.hisms.app.data.contactName
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hisms.app.data.Conversation
import com.hisms.app.data.SearchEngine
import com.hisms.app.data.SmsMessage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** A full-screen search across every message. Tapping a result opens its conversation at that message. */
@Composable
fun SearchScreen(
    messages: List<SmsMessage>,
    conversations: List<Conversation>,
    contacts: Map<String, String>,
    onBack: () -> Unit,
    onOpenMessage: (threadId: Long, messageId: Long, query: String) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(SearchEngine.Filter.ALL) }
    var period by rememberSaveable { mutableStateOf(SearchEngine.Period.ANY) }

    val hits = remember(messages, query, filter, period) {
        SearchEngine.run(messages, query, filter, period)
    }
    val timeFormat = remember { SimpleDateFormat("yyyy/MM/dd  HH:mm", Locale.US) }
    val highlightColor = MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "بازگشت")
            }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                placeholder = { Text("جستجو در همه‌ی پیام‌ها") },
                modifier = Modifier.weight(1f),
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "پاک کردن")
                        }
                    }
                }
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SearchEngine.Filter.values().toList()) { f ->
                FilterChip(
                    selected = filter == f,
                    onClick = { filter = f },
                    label = { Text(f.label) }
                )
            }
            items(SearchEngine.Period.values().toList()) { p ->
                FilterChip(
                    selected = period == p,
                    onClick = { period = p },
                    label = { Text(p.label) }
                )
            }
        }

        Text(
            text = if (hits.isEmpty()) "" else "${hits.size} نتیجه",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        if (hits.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(
                    if (query.isBlank() && filter == SearchEngine.Filter.ALL && period == SearchEngine.Period.ANY) {
                        "چیزی را بنویس یا یک فیلتر انتخاب کن"
                    } else {
                        "نتیجه‌ای پیدا نشد"
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                items(hits, key = { it.message.id }) { hit ->
                    val m = hit.message
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenMessage(m.threadId, m.id, query) }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                contactName(contacts, m.address),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                timeFormat.format(Date(m.timestamp)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            buildAnnotatedString {
                                var last = 0
                                for (r in hit.highlights) {
                                    append(hit.snippet.substring(last, r.first))
                                    pushStyle(SpanStyle(color = highlightColor, fontWeight = FontWeight.Bold))
                                    append(hit.snippet.substring(r.first, r.last + 1))
                                    pop()
                                    last = r.last + 1
                                }
                                append(hit.snippet.substring(last))
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 14.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            if (m.isIncoming) "دریافتی" else "ارسالی",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
