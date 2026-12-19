package com.hisms.app.ui

import androidx.compose.runtime.snapshotFlow
import kotlin.math.roundToInt
import com.hisms.app.data.phoneKey
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.draw.blur
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import com.hisms.app.ShareInbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Call
import com.hisms.app.data.WallpaperStore
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.asImageBitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.filled.KeyboardArrowUp
import android.net.Uri
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.runtime.derivedStateOf
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Reply
import androidx.compose.material.icons.filled.Schedule
import android.content.Intent
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.Brush
import com.hisms.app.data.AppSettings
import androidx.compose.material3.AssistChip
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester
import java.util.Locale
import androidx.compose.material.icons.filled.LocationOn
import androidx.core.content.ContextCompat
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import android.widget.Toast
import android.location.LocationManager
import android.location.Location
import android.content.pm.PackageManager
import android.annotation.SuppressLint
import android.Manifest
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import android.telephony.SubscriptionManager
import android.content.Context
import androidx.compose.ui.draw.shadow
import java.util.Calendar
import android.content.ClipData
import android.content.ClipboardManager
import androidx.activity.compose.BackHandler
import com.hisms.app.data.Categorizer
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hisms.app.data.MessageCategory
import com.hisms.app.data.SmsMessage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.LaunchedEffect
import kotlin.math.ceil

/** Approximate SMS count: 160 chars per SMS (70 with non-Latin text), 153/67 per part when split. */
fun smsCounter(text: String): String {
    if (text.isEmpty()) return ""
    val unicode = text.any { it.code > 127 }
    val single = if (unicode) 70 else 160
    val multi = if (unicode) 67 else 153
    val segments = if (text.length <= single) 1 else ceil(text.length.toDouble() / multi).toInt()
    return "${text.length} کاراکتر · $segments پیامک"
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ThreadScreen(
    title: String,
    photoUri: String?,
    scrollToId: Long? = null,
    highlight: String = "",
    initialDraft: String = "",
    draftKey: String = "",
    canReply: Boolean = true,
    address: String = "",
    onCall: () -> Unit = {},
    onOpenContacts: () -> Unit = {},
    onScrolled: () -> Unit = {},
    messages: List<SmsMessage>,
    pinnedMessageIds: Set<Long>,
    textScale: Float,
    onTextScaleChange: (Float) -> Unit,
    canManage: Boolean,
    isArchived: Boolean,
    isBlocked: Boolean,
    onBack: () -> Unit,
    onOpenProfile: () -> Unit,
    onToggleArchive: () -> Unit,
    onToggleBlock: () -> Unit,
    onSend: (String, Int) -> Unit,
    onTogglePinMessages: (Set<Long>) -> Unit,
    onDeleteMessages: (Set<Long>) -> Unit
) {
    val draftContext = LocalContext.current
    var draft by remember(draftKey) { mutableStateOf(AppSettings(draftContext).draft(draftKey)) }
    LaunchedEffect(initialDraft) {
        if (initialDraft.isNotEmpty() && draft.isEmpty()) draft = initialDraft
    }
    LaunchedEffect(draft, draftKey) { AppSettings(draftContext).setDraft(draftKey, draft) }
    var selection by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var flashId by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(flashId) {
        if (flashId != null) {
            delay(2000)
            flashId = null
        }
    }
    var confirmDelete by remember { mutableStateOf(false) }
    val context = LocalContext.current
    var inputFocused by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val currentScale by rememberUpdatedState(textScale)
    // Back leaves selection mode first, instead of closing the app.
    BackHandler(enabled = selection.isNotEmpty()) { selection = emptySet() }

    val ordered = remember(messages) { messages.sortedByDescending { it.timestamp } }
    // the newest message I sent keeps its time and ticks visible
    val lastOutgoingId = remember(messages) { messages.filter { !it.isIncoming }.maxByOrNull { it.timestamp }?.id }
    // Messages with a day label placed after the oldest message of each day (list is reversed).
    val rows = remember(ordered) {
        val out = mutableListOf<Any>()
        ordered.forEachIndexed { i, m ->
            out.add(m)
            val next = ordered.getOrNull(i + 1)
            if (next == null || dayKey(next.timestamp) != dayKey(m.timestamp)) {
                out.add(DayMark(dayKey(m.timestamp), dayLabel(m.timestamp)))
            }
        }
        out
    }
    // "Follow the bottom": true while the user is at the newest message.
    // It turns false only when the user scrolls up, and true again when they come back down.
    var followBottom by remember { mutableStateOf(true) }
    var newCount by remember { mutableStateOf(0) }
    val atBottomNow by remember {
        derivedStateOf { listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset <= 24 }
    }
    LaunchedEffect(listState.isScrollInProgress) {
        if (!listState.isScrollInProgress) {
            followBottom = atBottomNow
            if (atBottomNow) newCount = 0
        }
    }
    var showDownBubble by remember { mutableStateOf(false) }
    // the down button appears at once and stays for a moment after the condition ends, so it does not flicker
    var showDownLatched by remember { mutableStateOf(false) }
    LaunchedEffect(!atBottomNow && !movingDown) {
        if (!atBottomNow && !movingDown) {
            showDownLatched = true
        } else {
            kotlinx.coroutines.delay(900L)
            showDownLatched = false
        }
    }
    // true while the list moves toward the newest message (the bottom); the list is reversed, so the index goes down
    var movingDown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        var lastPos = Long.MIN_VALUE
        snapshotFlow { listState.firstVisibleItemIndex.toLong() * 100000L - listState.firstVisibleItemScrollOffset.toLong() }
            .collect { pos ->
                if (lastPos == Long.MIN_VALUE) {
                    lastPos = pos
                } else if (Math.abs(pos - lastPos) > 40L) {
                    movingDown = pos < lastPos
                    lastPos = pos
                }
            }
    }
    val newestId = ordered.firstOrNull()?.id
    var sentId by remember { mutableStateOf<Long?>(null) }
    var lastNewest by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(newestId) {
        if (newestId == null) return@LaunchedEffect
        if (lastNewest != null && newestId != lastNewest && ordered.firstOrNull()?.isIncoming == false) {
            sentId = newestId
        }
        lastNewest = newestId
        if (followBottom && scrollToId == null) {
            listState.scrollToItem(0)
        } else {
            newCount++
        }
    }
    LaunchedEffect(inputFocused) {
        if (inputFocused && followBottom && scrollToId == null) listState.scrollToItem(0)
    }

    LaunchedEffect(scrollToId, rows.size) {
        val id = scrollToId ?: return@LaunchedEffect
        val index = rows.indexOfFirst { it is SmsMessage && it.id == id }
        if (index < 0) {
            // The message is not loaded yet. Keep the request while the list changes (this effect restarts
            // on every change); give up only after a few seconds, so the newest-message scroll comes back.
            kotlinx.coroutines.delay(4000)
            onScrolled()
            return@LaunchedEffect
        }
        listState.scrollToItem(index)
        flashId = id
        onScrolled()
    }
    val pinned = remember(messages, pinnedMessageIds) {
        messages.filter { it.id in pinnedMessageIds }.maxByOrNull { it.timestamp }
    }
    val counterSlot: @Composable () -> Unit = { Text(smsCounter(draft)) }
    val selecting = selection.isNotEmpty()
    val sims = remember { activeSims(context) }
    var simSub by rememberSaveable { mutableStateOf(-1) }
    val chosenSim = if (simSub in sims) simSub else (sims.firstOrNull() ?: -1)
    var showEmoji by remember { mutableStateOf(false) }
    var showPlus by remember { mutableStateOf(false) }
    var expandAndFocus by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val appSettings = remember { AppSettings(context) }
    var recent by remember { mutableStateOf(appSettings.recentEmojis()) }
    var infoMsg by remember { mutableStateOf<SmsMessage?>(null) }
    var actionMsg by remember { mutableStateOf<SmsMessage?>(null) }
    var localSearch by remember { mutableStateOf(false) }
    var localQuery by remember { mutableStateOf("") }
    var pendingSend by remember { mutableStateOf(false) }
    var starBurstId by remember { mutableStateOf<Long?>(null) }
    var infoId by remember { mutableStateOf<Long?>(null) }
    // the date of the message at the top of the screen; it floats there while scrolling, like Telegram
    var floatingDate by remember { mutableStateOf<String?>(null) }
    var floatingVisible by remember { mutableStateOf(false) }
    val floatingAlpha by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (floatingVisible) 1f else 0f,
        animationSpec = androidx.compose.animation.core.tween(250),
        label = "floatingDate"
    )
    val topIndex by remember { derivedStateOf { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0 } }
    LaunchedEffect(listState.isScrollInProgress, topIndex) {
        val top = rows.getOrNull(topIndex)
        floatingDate = when (top) {
            is SmsMessage -> dayLabel(top.timestamp)
            is DayMark -> top.label
            else -> floatingDate
        }
        if (listState.isScrollInProgress) {
            floatingVisible = true
        } else {
            floatingVisible = false
        }
    }
    val rowBounds = remember { mutableStateMapOf<Long, androidx.compose.ui.geometry.Rect>() }
    LaunchedEffect(starBurstId) {
        if (starBurstId != null) {
            kotlinx.coroutines.delay(1000)
            starBurstId = null
        }
    }
    val sendRing = remember { Animatable(0f) }
    val ringColor = MaterialTheme.colorScheme.primary
    var starred by remember { mutableStateOf(appSettings.starredMessageIds()) }
    val focusManager = LocalFocusManager.current

    val wallpaperFile = WallpaperStore.file(context)
    val materialNowT = LocalMaterialMode.current
    val wallpaperBitmap = remember(wallpaperFile.lastModified(), materialNowT) {
        if (wallpaperFile.exists() && !materialNowT) {
            decodeWallpaper(wallpaperFile.absolutePath)
        } else {
            null
        }
    }
    val contactWp = appSettings.contactWallpapers()[phoneKey(address)]
    val picture: androidx.compose.ui.graphics.ImageBitmap? = null
    val wallBrush = if (LocalMaterialMode.current) SolidColor(MaterialTheme.colorScheme.background)
        else wallpaperBrush(contactWp ?: appSettings.wallpaper(), MaterialTheme.colorScheme.background.luminance() < 0.5f)
    Box(modifier = Modifier.fillMaxSize()) {
        if (picture != null) {
            androidx.compose.foundation.Image(
                bitmap = picture,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().blur(appSettings.wallpaperBlur().dp)
            )
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = appSettings.wallpaperDim() / 100f)))
        }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (picture != null) SolidColor(Color.Transparent) else wallBrush)
    ) {


        pinned?.let { p ->
            Card(
                onClick = {
                    flashId = p.id
                    val index = rows.indexOfFirst { it is SmsMessage && it.id == p.id }
                    if (index >= 0) scope.launch { listState.animateScrollToItem(index) }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Row(
                    modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.PushPin, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        p.body,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { onTogglePinMessages(setOf(p.id)) }) {
                        Icon(Icons.Filled.Close, contentDescription = "برداشتن سنجاق")
                    }
                }
            }
        }

        // Search matches inside this conversation, newest first, with a bar to move between them.
        val matchIds = remember(ordered, highlight) {
            if (highlight.isBlank()) emptyList()
            else ordered.filter { it.body.contains(highlight, ignoreCase = true) }.map { it.id }
        }
        var matchPos by remember(matchIds) {
            mutableStateOf(matchIds.indexOf(scrollToId).coerceAtLeast(0))
        }
        fun jumpToMatch(position: Int) {
            val id = matchIds.getOrNull(position) ?: return
            scope.launch {
                val index = rows.indexOfFirst { it is SmsMessage && it.id == id }
                if (index >= 0) listState.animateScrollToItem(index)
                flashId = id
            }
        }
        if (false && matchIds.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${matchPos + 1} از ${matchIds.size}",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = {
                    if (matchPos < matchIds.lastIndex) {
                        matchPos++
                        jumpToMatch(matchPos)
                    }
                }) {
                    Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "قدیمی‌تر")
                }
                IconButton(onClick = {
                    if (matchPos > 0) {
                        matchPos--
                        jumpToMatch(matchPos)
                    }
                }) {
                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "جدیدتر")
                }
            }
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {

        LazyColumn(
            state = listState,
            flingBehavior = ScrollableDefaults.flingBehavior(),
            modifier = Modifier
                .fillMaxSize()
                .blur(if (actionMsg != null) 8.dp else 0.dp)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        do {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val zoom = event.calculateZoom()
                            if (zoom != 1f) {
                                onTextScaleChange((currentScale * zoom).coerceIn(0.8f, 2.2f))
                                event.changes.forEach { it.consume() }
                            }
                        } while (event.changes.any { it.pressed })
                    }
                },
            reverseLayout = true,
            // room for the emoji and attachment panels, so the last message stays above them
            contentPadding = PaddingValues(top = 84.dp, bottom = if (showEmoji || showPlus) 470.dp else 170.dp)
        ) {
            items(rows, key = { if (it is SmsMessage) it.id else (it as DayMark).key }) { row ->
                if (row is DayMark) {
                    DayChip(row.label)
                    return@items
                }
                val msg = row as SmsMessage
                val isSelected = msg.id in selection
                val isPinnedMsg = msg.id in pinnedMessageIds
                val otpCode = if (msg.category == MessageCategory.OTP) Categorizer.extractOtp(msg.body) else null

                // Pin mark sits beside the bubble, on the side away from the text
                val pinMark: @Composable () -> Unit = {
                    Icon(
                        Icons.Filled.PushPin,
                        contentDescription = "سنجاق‌شده",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(14.dp)
                            .padding(top = 6.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            else if (msg.id == flashId) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                            else Color.Transparent
                        )
                        .onGloballyPositioned { rowBounds[msg.id] = it.boundsInWindow() }
                        .combinedClickable(
                            onClick = {
                                if (selecting) {
                                    selection = if (isSelected) selection - msg.id else selection + msg.id
                                }
                            },
                            onLongClick = {
                                if (!selecting) actionMsg = msg
                            }
                        )
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (selecting) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .then(
                                    if (isSelected) Modifier.background(MaterialTheme.colorScheme.primary)
                                    else Modifier.border(1.5.dp, MaterialTheme.colorScheme.onSurfaceVariant, CircleShape)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                        Spacer(Modifier.width(6.dp))
                    }
                    if (isPinnedMsg && !msg.isIncoming) pinMark()
                    Box(modifier = Modifier.weight(1f)) {
                        Column {
                            SendEffect(animate = msg.id == sentId) {
                                StarBurst(active = msg.id == starBurstId) {
                                    MessageBubble(msg, textScale, starred = msg.id in starred, highlight = if (localSearch) localQuery else highlight, tickStyle = appSettings.tickStyle(), showInfo = infoId == msg.id || msg.id == lastOutgoingId, onTap = { infoId = if (infoId == msg.id) null else msg.id }, onLongTap = { if (!selecting) actionMsg = msg })
                                }
                            }
                            if (otpCode != null) {
                                CodeChip(code = otpCode, onCopy = {
                                    val clipboard = context.getSystemService(ClipboardManager::class.java)
                                    clipboard?.setPrimaryClip(ClipData.newPlainText("code", otpCode))
                                    android.widget.Toast.makeText(context, "کد کپی شد", android.widget.Toast.LENGTH_SHORT).show()
})
                            }
                        }
                    }
                    if (isPinnedMsg && msg.isIncoming) pinMark()
                }
            }
        }

        floatingDate?.let { label ->
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 92.dp)
                    .graphicsLayer { alpha = floatingAlpha }
                    .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(label, color = Color.White, style = MaterialTheme.typography.labelMedium)
            }
        }
        if (actionMsg != null) {
            // a soft dark layer behind the menu; a tap on it closes the menu
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.35f))
                    .clickable { actionMsg = null }
            )
        }
        Column(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
        if (!selecting) {
            val hasPhonePermission = ContextCompat.checkSelfPermission(
                context, Manifest.permission.READ_PHONE_STATE
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPhonePermission && sims.isEmpty()) {
                Text(
                    "سیم‌کارتی در این گوشی پیدا نشد؛ پیامک ارسال نمی‌شود",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                )
            }
            val expanded = canReply && (draft.isNotEmpty() || inputFocused || showPlus || showEmoji || expandAndFocus)
            LaunchedEffect(expanded) { if (followBottom && scrollToId == null) listState.scrollToItem(0) }
            LaunchedEffect(expandAndFocus) {
                if (expandAndFocus) {
                    kotlinx.coroutines.delay(60)
                    focusRequester.requestFocus()
                    expandAndFocus = false
                }
            }
            AnimatedVisibility(visible = showDownLatched, enter = easyEnter, exit = easyExit) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 16.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    SmallFloatingActionButton(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.95f), onClick = {
                        newCount = 0
                        followBottom = true
                        scope.launch { listState.animateScrollToItem(0) }
                    }) {
                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "پیام‌های جدید")
                    }
                }
            }
            if (expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .shadow(4.dp, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f))
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    minLines = 1,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = (16f * textScale).sp),
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        disabledBorderColor = Color.Transparent,
                        errorBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onFocusChanged {
                            inputFocused = it.isFocused
                            if (it.isFocused) {
                                showEmoji = false
                                showPlus = false
                            }
                        },
                    shape = RoundedCornerShape(24.dp),
                    placeholder = { Text("پیام…") },
                    supportingText = if (draft.isEmpty()) null else counterSlot
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                IconButton(onClick = {
                    if (showPlus) {
                        showPlus = false
                    } else {
                        showEmoji = false
                        focusManager.clearFocus()
                        showPlus = true
                    }
                }) {
                    Icon(Icons.Filled.Add, contentDescription = "بیشتر")
                }
                IconButton(onClick = {
                    if (showEmoji) {
                        showEmoji = false
                        focusRequester.requestFocus()
                    } else {
                        focusManager.clearFocus()
                        showEmoji = true
                    }
                }) {
                    if (showEmoji) {
                        Icon(Icons.Filled.Keyboard, contentDescription = "کیبورد")
                    } else {
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(com.hisms.app.R.drawable.emoji_smile),
                            contentDescription = "اموجی",
                            modifier = Modifier.size(24.dp),
                            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                }
                if (sims.size > 1) {
                    val index = sims.indexOf(chosenSim).coerceAtLeast(0)
                    val simColor = Color(appSettings.simColor(index))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .border(1.dp, simColor, RoundedCornerShape(50))
                            .clickable { simSub = sims[(index + 1) % sims.size] }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(com.hisms.app.R.drawable.ic_sim),
                            contentDescription = "سیم‌کارت",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(appSettings.simName(index), style = MaterialTheme.typography.labelSmall, color = simColor)
                    }
                }
                if (inputFocused || showEmoji) {
                    IconButton(onClick = {
                        focusManager.clearFocus()
                        showEmoji = false
                    }) {
                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "بستن کیبورد")
                    }
                }
                    Spacer(Modifier.weight(1f))
                LaunchedEffect(pendingSend) {
                    if (pendingSend) {
                        // the ring follows the real clock: it is full exactly after the chosen seconds
                        // the real wait is the chosen number of seconds
                        val totalMs = appSettings.sendDelay() * 1000L
                        val startNs = withFrameNanos { it }
                        var elapsedMs = 0L
                        sendRing.snapTo(0f)
                        while (pendingSend && elapsedMs < totalMs) {
                            val frameNs = withFrameNanos { it }
                            elapsedMs = (frameNs - startNs) / 1_000_000L
                            sendRing.snapTo((elapsedMs.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f))
                        }
                        if (pendingSend) {
                            pendingSend = false
                            val text = draft.trim()
                            if (text.isNotEmpty()) {
                                onSend(text, chosenSim)
                                playSendTone(context)
                                followBottom = true
                                scope.launch { listState.scrollToItem(0) }
                                draft = ""
                            }
                        }
                    }
                }
                IconButton(enabled = canReply && sims.isNotEmpty(), onClick = {
                    if (pendingSend) {
                        pendingSend = false
                        return@IconButton
                    }
                    val text = draft.trim()
                    if (text.isNotEmpty()) {
                        if (appSettings.sendDelay() > 0) {
                            pendingSend = true
                        } else {
                            onSend(text, chosenSim)
                            playSendTone(context)
                            followBottom = true
                            scope.launch { listState.scrollToItem(0) }
                            draft = ""
                        }
                    }
                }) {
                    if (pendingSend) {
                        androidx.compose.foundation.Canvas(modifier = Modifier.size(40.dp)) {
                            drawArc(
                                color = ringColor,
                                startAngle = -90f,
                                sweepAngle = 360f * sendRing.value,
                                useCenter = false,
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx())
                            )
                        }
                    }
                    Icon(
                        if (pendingSend) Icons.Filled.Close else Icons.AutoMirrored.Filled.Send,
                        contentDescription = if (pendingSend) "لغو ارسال" else "ارسال",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 2.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f))
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(enabled = canReply, modifier = Modifier.size(40.dp), onClick = {
                        showEmoji = false
                        focusManager.clearFocus()
                        showPlus = true
                    }) {
                        Icon(Icons.Filled.Add, contentDescription = "بیشتر")
                    }
                    IconButton(enabled = canReply, modifier = Modifier.size(40.dp), onClick = {
                        focusManager.clearFocus()
                        showEmoji = true
                    }) {
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(com.hisms.app.R.drawable.emoji_smile),
                            contentDescription = "اموجی",
                            modifier = Modifier.size(24.dp),
                            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                    Text(
                        if (canReply) "پیام..." else "این فرستنده شماره ندارد؛ پاسخ داده نمی‌شود",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier
                            .weight(1f)
                            .clickable(enabled = canReply) { expandAndFocus = true }
                            .padding(horizontal = 8.dp, vertical = 10.dp)
                    )
                }
            }
            if (showPlus) {
                PlusPanel(
                    address = address,
                    phrases = appSettings.phrases(),
                    onInsert = { text ->
                        draft = if (draft.isBlank()) text else "$draft $text"
                        showPlus = false
                    },
                    onOpenContacts = {
                        showPlus = false
                        onOpenContacts()
                    }
                )
            }
            if (showEmoji) {
                EmojiPanel(recent = recent, onPick = { e -> draft += e; appSettings.addRecentEmoji(e); recent = appSettings.recentEmojis() })
            }
        }

 else {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 56.dp, vertical = 10.dp),
                shape = RoundedCornerShape(36.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                shadowElevation = 12.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        onTogglePinMessages(selection)
                        selection = emptySet()
                    }) {
                        val allPinned = selection.all { it in pinnedMessageIds }
                        if (allPinned) {
                            UnpinIcon()
                        } else {
                            Icon(Icons.Filled.PushPin, contentDescription = "سنجاق کردن")
                        }
                    }
                    IconButton(onClick = {
                        val text = messages
                            .filter { it.id in selection }
                            .sortedBy { it.timestamp }
                            .joinToString("\n") { it.body }
                        val clipboard = context.getSystemService(ClipboardManager::class.java)
                        clipboard?.setPrimaryClip(ClipData.newPlainText("text", text))
                        selection = emptySet()
                    }) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "کپی")
                    }
                    IconButton(onClick = { confirmDelete = true }) {
                        Icon(Icons.Filled.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
        }
            Column(modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().background(MaterialTheme.colorScheme.background.copy(alpha = 0.95f))) {
                if (localSearch) {
                    OutlinedTextField(
                        value = localQuery,
                        onValueChange = { localQuery = it },
                        singleLine = true,
                        placeholder = { Text("جستجو در این گفتگو") },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            if (!selecting) {
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                        }
                        Box(modifier = Modifier.clickable(onClick = onOpenProfile)) {
                            ContactAvatar(title, photoUri, sizeDp = 36)
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            title,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .clickable(onClick = onOpenProfile)
                        )
                        if (canManage) {
                            IconButton(onClick = onCall) {
                                Icon(Icons.Filled.Call, contentDescription = "تماس")
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        ,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { selection = emptySet() }) {
                        Icon(Icons.Filled.Close, contentDescription = "لغو انتخاب")
                    }
                    Text(
                        selection.size.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            }
        }

    }
    }

    // the pressed message is lifted above the blurred screen, in the same place it was
    actionMsg?.let { m ->
        rowBounds[m.id]?.let { b ->
            val liftedWidth = with(androidx.compose.ui.platform.LocalDensity.current) { b.width.toDp() }
            androidx.compose.ui.window.Popup(
                popupPositionProvider = object : androidx.compose.ui.window.PopupPositionProvider {
                    override fun calculatePosition(
                        anchorBounds: androidx.compose.ui.unit.IntRect,
                        windowSize: androidx.compose.ui.unit.IntSize,
                        layoutDirection: androidx.compose.ui.unit.LayoutDirection,
                        popupContentSize: androidx.compose.ui.unit.IntSize
                    ): androidx.compose.ui.unit.IntOffset =
                        androidx.compose.ui.unit.IntOffset(b.left.roundToInt(), b.top.roundToInt())
                },
                properties = androidx.compose.ui.window.PopupProperties(focusable = false, clippingEnabled = false)
            ) {
                Box(
                    modifier = Modifier.width(liftedWidth),
                    contentAlignment = if (m.isIncoming) Alignment.CenterStart else Alignment.CenterEnd
                ) {
                    MessageBubble(m, textScale, starred = m.id in starred, highlight = if (localSearch) localQuery else highlight, tickStyle = appSettings.tickStyle(), showInfo = false, onTap = { }, onLongTap = { })
                }
            }
        }
    }
    actionMsg?.let { m ->
        MessageActionSheet(
            msg = m,
            anchor = rowBounds[m.id],
            starred = m.id in starred,
            onDismiss = { actionMsg = null },
            onSelect = {
                selection = setOf(m.id)
                actionMsg = null
            },
            onForward = {
                ShareInbox.text = m.body
                actionMsg = null
            },
            onToggleStar = { on ->
                appSettings.setStarred(m.threadId, m.id, on)
                starred = appSettings.starredMessageIds()
                if (on) starBurstId = m.id
                actionMsg = null
            },
            onDetails = {
                infoMsg = m
                actionMsg = null
            },
            onCopy = {
                copyText(context, m.body)
                actionMsg = null
            },
            onShare = {
                shareText(context, m.body)
                actionMsg = null
            },
            onDelete = {
                selection = setOf(m.id)
                actionMsg = null
                confirmDelete = true
            }
        )
    }

    infoMsg?.let { m ->
        MessageInfoDialog(
            msg = m,
            starred = m.id in starred,
            onToggleStar = { on ->
                appSettings.setStarred(m.threadId, m.id, on)
                starred = appSettings.starredMessageIds()
            },
            onDismiss = { infoMsg = null }
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("حذف پیام‌ها؟") },
            text = { Text("${selection.size} پیام از گوشی پاک می‌شوند و برگشتی ندارد.") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteMessages(selection)
                    selection = emptySet()
                    confirmDelete = false
                }) {
                    Text("حذف", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("انصراف") }
            }
        )
    }
}


private data class DayMark(val key: String, val label: String)

private fun dayKey(timestamp: Long): String {
    val c = Calendar.getInstance().apply { timeInMillis = timestamp }
    return "${c.get(Calendar.YEAR)}-${c.get(Calendar.DAY_OF_YEAR)}"
}

private fun dayLabel(timestamp: Long): String {
    val now = Calendar.getInstance()
    val c = Calendar.getInstance().apply { timeInMillis = timestamp }
    val today = now.get(Calendar.YEAR) == c.get(Calendar.YEAR) &&
        now.get(Calendar.DAY_OF_YEAR) == c.get(Calendar.DAY_OF_YEAR)
    return if (today) "امروز" else formatDateSmart(timestamp)
}

@Composable
private fun DayChip(label: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .background(
                    MaterialTheme.colorScheme.surfaceVariant,
                    RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

/** Subscription ids of the active SIMs (empty when the permission is missing). */
private fun activeSims(context: Context): List<Int> = try {
    val manager = context.getSystemService(SubscriptionManager::class.java) ?: return emptyList()
    // A SIM that is switched off in the phone is still listed, so it is checked on its own too.
    manager.activeSubscriptionInfoList.orEmpty()
        .map { it.subscriptionId }
        .filter { manager.isActiveSubscriptionId(it) }
} catch (e: SecurityException) {
    emptyList()
}

private val emojiSet = listOf(
    "😀", "😃", "😄", "😁", "😆", "😅", "😂", "🤣", "🙂", "😉", "😊", "😇", "🥰", "😍", "🤩", "😘",
    "😋", "😛", "😜", "🤪", "😎", "🤓", "🧐", "🤔", "🤫", "🤭", "😐", "😑", "😏", "😒", "🙄", "😬",
    "😌", "😔", "😴", "😷", "🤒", "🤕", "🤢", "🤧", "🥵", "🥶", "😵", "🤯", "🥳", "😭", "😢", "😥",
    "😰", "😱", "😤", "😡", "😠", "🤬", "👍", "👎", "👏", "🙏", "🤝", "💪", "👌", "✌️", "🤞", "👀",
    "❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "💔", "💯", "🔥", "✨", "🎉", "🎁", "🌹", "🌸", "🌟",
    "☀️", "🌙", "⭐", "☕", "🍕", "🍔", "🍟", "🍰", "🍎", "🌱", "🐶", "🐱", "🐻", "🦋", "🌈", "⚽",
    "🎵", "📷", "📍", "✅", "❌", "⚠️", "💬", "📞"
)

@Composable
private fun EmojiPanel(recent: List<String>, onPick: (String) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .background(MaterialTheme.colorScheme.surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Column {
            if (recent.isNotEmpty()) {
                Text("اخیر", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(modifier = Modifier.fillMaxWidth()) {
                    recent.take(10).forEach { e ->
                        Text(
                            e,
                            fontSize = 26.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onPick(e) }
                                .padding(vertical = 4.dp)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
            emojiSet.chunked(8).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    row.forEach { e ->
                        Text(
                            e,
                            fontSize = 32.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onPick(e) }
                                .padding(vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun wallpaperBrush(key: Int, dark: Boolean): Brush = if (dark) when (key) {
    1 -> Brush.verticalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF6D28D9)))
    2 -> Brush.verticalGradient(listOf(Color(0xFF064E3B), Color(0xFF1E3A8A)))
    3 -> Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF1E293B)))
    4 -> Brush.verticalGradient(listOf(Color(0xFF3F3A34), Color(0xFF57534E)))
    5 -> Brush.verticalGradient(listOf(Color(0xFF312E81), Color(0xFF0F172A)))
    6 -> Brush.verticalGradient(listOf(Color(0xFF7C2D12), Color(0xFF1E1B4B)))
    7 -> Brush.verticalGradient(listOf(Color(0xFF881337), Color(0xFF1E1B4B)))
    8 -> Brush.verticalGradient(listOf(Color(0xFF134E4A), Color(0xFF0F172A)))
    else -> Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
} else when (key) {
    5 -> Brush.verticalGradient(listOf(Color(0xFFEEF2FF), Color(0xFFFAF5FF)))
    6 -> Brush.verticalGradient(listOf(Color(0xFFFFF7ED), Color(0xFFFDF2F8)))
    7 -> Brush.verticalGradient(listOf(Color(0xFFFFE4E6), Color(0xFFF5F3FF)))
    8 -> Brush.verticalGradient(listOf(Color(0xFFECFDF5), Color(0xFFF0F9FF)))
    1 -> Brush.verticalGradient(listOf(Color(0xFFF0F6FF), Color(0xFFF5F3FF)))
    2 -> Brush.verticalGradient(listOf(Color(0xFFF0FDF8), Color(0xFFF0F7FF)))
    3 -> Brush.verticalGradient(listOf(Color(0xFFF8FAFC), Color(0xFFEEF2F7)))
    4 -> Brush.verticalGradient(listOf(Color(0xFFFFFBF2), Color(0xFFFFF4E0)))
    else -> Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
}

@Composable
private fun MessageInfoDialog(
    msg: SmsMessage,
    starred: Boolean,
    onToggleStar: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val direction = if (msg.isIncoming) "دریافتی" else "ارسال‌شده"
    val statusText = when {
        msg.failed -> "ارسال نشد"
        msg.isIncoming -> "-"
        msg.status == 0 -> "تحویل داده شد"
        else -> "ارسال شد"
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("جزئیات پیام") },
        text = {
            Column {
                InfoLine("زمان", "${formatDateSmart(msg.timestamp)} - ${formatTime(msg.timestamp)}")
                InfoLine("نوع", direction)
                InfoLine("شماره", ltrText(msg.address))
                if (msg.subId >= 0) InfoLine("شناسه‌ی سیم", msg.subId.toString())
                InfoLine("وضعیت", statusText)
            }
        },
        confirmButton = {
            TextButton(onClick = { onToggleStar(!starred) }) {
                Text(if (starred) "حذف ستاره" else "ستاره‌دار کردن")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("بستن") } }
    )
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(12.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun copyText(context: Context, text: String) {
    context.getSystemService(ClipboardManager::class.java)
        ?.setPrimaryClip(ClipData.newPlainText("message", text))
    Toast.makeText(context, "کپی شد", Toast.LENGTH_SHORT).show()
}

private fun shareText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری"))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MessageActionSheet(
    msg: SmsMessage,
    anchor: androidx.compose.ui.geometry.Rect?,
    starred: Boolean,
    onDismiss: () -> Unit,
    onSelect: () -> Unit,
    onForward: () -> Unit,
    onToggleStar: (Boolean) -> Unit,
    onDetails: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    androidx.compose.ui.window.Popup(
        alignment = Alignment.TopStart,
        offset = androidx.compose.ui.unit.IntOffset(
            (anchor?.left ?: 0f).toInt(),
            run {
                // beside the message: above it when it is in the lower half of the screen, otherwise below it
                val density = androidx.compose.ui.platform.LocalDensity.current
                val menuHeight = with(density) { 330.dp.toPx() }
                val screenHeight = with(density) {
                    androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp.dp.toPx()
                }
                val a = anchor
                if (a == null) 0
                else if (a.center.y > screenHeight / 2) (a.top - menuHeight - 8f).toInt().coerceAtLeast(0)
                else (a.bottom + 8f).toInt()
            }
        ),
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.PopupProperties(focusable = true)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .width(280.dp)
                    .shadow(10.dp, RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.88f), RoundedCornerShape(18.dp))
                    .padding(vertical = 8.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp)) {
                    val statusNow = when {
                        msg.failed -> "ارسال نشد"
                        msg.isIncoming -> "-"
                        msg.status == 0 -> "تحویل داده شد"
                        else -> "ارسال شد"
                    }
                    InfoLine("زمان", "${formatDateSmart(msg.timestamp)} - ${formatTime(msg.timestamp)}")
                    InfoLine("نوع", if (msg.isIncoming) "دریافتی" else "ارسال‌شده")
                    InfoLine("شماره", ltrText(msg.address))
                    if (msg.subId >= 0) InfoLine("شناسه‌ی سیم", msg.subId.toString())
                    InfoLine("وضعیت", statusNow)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SheetAction(Icons.Filled.Edit, "انتخاب متن", onSelect)
                    SheetAction(Icons.Filled.Star, if (starred) "حذف ستاره" else "ستاره‌دار", { onToggleStar(!starred) })
                    SheetAction(Icons.Filled.ContentCopy, "کپی متن", onCopy)
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SheetAction(Icons.AutoMirrored.Filled.Send, "باز ارسال", onForward)
                    SheetAction(Icons.Filled.Share, "اشتراک", onShare)
                    SheetAction(Icons.Filled.Delete, "حذف", onDelete)
                }
            }
        }
    }
}

@Composable
private fun SheetItem(label: String, onClick: () -> Unit) {
    Text(
        label,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 16.dp)
    )
}

@Composable
private fun SheetAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick).padding(12.dp)
    ) {
        Icon(icon, contentDescription = label)
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun PlusPanel(
    address: String,
    phrases: List<String>,
    onInsert: (String) -> Unit,
    onOpenContacts: () -> Unit
) {
    val context = LocalContext.current
    var showPhrases by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            PlusAction(Icons.Filled.Person, "مخاطبین", enabled = true, onClick = onOpenContacts)
            PlusAction(Icons.Filled.Share, "واتس‌اپ", enabled = address.any { it.isDigit() }) {
                openWhatsApp(context, address)
            }
            PlusAction(Icons.Filled.Reply, "جملات آماده", enabled = phrases.isNotEmpty()) {
                showPhrases = !showPhrases
            }
            PlusAction(Icons.Filled.Schedule, "زمان‌بندی", enabled = false, onClick = {})
        }
        if (showPhrases) {
            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(phrases) { phrase ->
                    Text(
                        phrase,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                            .clickable { onInsert(phrase) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

/** Opens the chat with this number in WhatsApp (wa.me needs the international form). */
private fun openWhatsApp(context: Context, address: String) {
    var digits = address.filter { it.isDigit() }
    if (digits.startsWith("0")) digits = "98" + digits.drop(1)
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$digits")))
}

@Composable
private fun PlusAction(icon: ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(76.dp)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            if (enabled) label else "$label (به‌زودی)",
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
        )
    }
}

/** Plays the sent sound once, then releases the player. */
private fun playSendTone(context: Context) {
    // plays half a second after the send, so it does not overlap the screen change
    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
        try {
            val player = android.media.MediaPlayer.create(context, com.hisms.app.R.raw.message_sent) ?: return@postDelayed
            player.setOnCompletionListener { it.release() }
            player.start()
        } catch (e: Exception) {
            // no sound is fine
        }
    }, 500L)
}

/** Plays a short rise-and-fade when a message I sent is added. Older messages are not animated. */
@Composable
private fun SendEffect(animate: Boolean, content: @Composable () -> Unit) {
    val progress = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(animate) {
        if (animate) progress.animateTo(1f, tween(260, easing = EasyEase))
    }
    val p = progress.value
    Box(
        modifier = Modifier.graphicsLayer {
            alpha = p
            translationY = (1f - p) * 36.dp.toPx()
            val scale = 0.85f + 0.15f * p
            scaleX = scale
            scaleY = scale
        }
    ) {
        content()
    }
}

/** Shows a star that turns and grows over the message for a moment, when the message is starred. */
@Composable
private fun StarBurst(active: Boolean, content: @Composable () -> Unit) {
    val rotation = remember { Animatable(0f) }
    val scale = remember { Animatable(0f) }
    LaunchedEffect(active) {
        if (active) {
            rotation.snapTo(0f)
            scale.snapTo(0f)
            launch { rotation.animateTo(360f, tween(900, easing = FastOutSlowInEasing)) }
            scale.animateTo(1.2f, tween(350, easing = FastOutSlowInEasing))
            scale.animateTo(0f, tween(550))
        }
    }
    Box {
        content()
        if (active) {
            Icon(
                Icons.Filled.Star,
                contentDescription = null,
                tint = Color(0xFFFFC107),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(48.dp)
                    .graphicsLayer {
                        rotationZ = rotation.value
                        scaleX = scale.value
                        scaleY = scale.value
                    }
            )
        }
    }
}

/** Reads the chat picture, scaled down so that a very large photo still shows. */
private fun decodeWallpaper(path: String): androidx.compose.ui.graphics.ImageBitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, bounds)
    val biggest = maxOf(bounds.outWidth, bounds.outHeight)
    var sample = 1
    while (biggest / (sample * 2) >= 1600) sample *= 2
    return BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })?.asImageBitmap()
}
