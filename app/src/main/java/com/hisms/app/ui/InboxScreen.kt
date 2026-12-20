package com.hisms.app.ui

import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import com.hisms.app.data.CustomCategory
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material.icons.filled.Menu
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.draw.shadow
import androidx.compose.material.icons.filled.Check
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.activity.compose.BackHandler
import com.hisms.app.data.AppSettings
import com.hisms.app.data.RemoteServer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Switch
import androidx.compose.material.icons.filled.Computer
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.animation.AnimatedContent
import kotlin.math.abs
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.animateDecay
import androidx.compose.animation.core.AnimationState
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Archive
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hisms.app.data.Categorizer
import com.hisms.app.data.Conversation
import com.hisms.app.data.MessageCategory
import com.hisms.app.data.SmsMessage
import com.hisms.app.data.contactName
import com.hisms.app.data.phoneKey
import com.hisms.app.data.phoneKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun filterColor(filter: InboxFilter): Color = when (filter) {
    InboxFilter.ALL -> Color(0xFF1E6BFF)
    InboxFilter.UNREAD -> Color(0xFFEF4444)
    InboxFilter.OTP -> Color(0xFF8B5CF6)
    InboxFilter.PERSONAL -> Color(0xFF10B981)
    InboxFilter.BANK -> Color(0xFF3B82F6)
    InboxFilter.OFFERS -> Color(0xFFEC4899)
    InboxFilter.OTHER -> Color(0xFF64748B)
    InboxFilter.STARRED -> Color(0xFFFACC15)
    InboxFilter.ARCHIVED -> Color(0xFFF59E0B)
}

enum class InboxFilter(val label: String) {
    ALL("همه"),
    UNREAD("خوانده‌نشده"),
    OTP("کدها"),
    PERSONAL("شخصی"),
    BANK("بانکی"),
    OFFERS("پیشنهادات"),
    OTHER("سایر"),
    STARRED("ستاره‌دار"),
    ARCHIVED("بایگانی")
}

/** Returns the text with every occurrence of the query in bold blue. */
private fun highlight(text: String, query: String): AnnotatedString = buildAnnotatedString {
    var start = 0
    while (true) {
        val idx = text.indexOf(query, start, ignoreCase = true)
        if (idx < 0 || query.isEmpty()) {
            append(text.substring(start))
            break
        }
        append(text.substring(start, idx))
        pushStyle(SpanStyle(color = Blue, fontWeight = FontWeight.Bold))
        append(text.substring(idx, idx + query.length))
        pop()
        start = idx + query.length
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun InboxScreen(
    title: String,
    messages: List<SmsMessage>,
    conversations: List<Conversation>,
    contacts: Map<String, String>,
    photos: Map<String, String> = emptyMap(),
    listState: LazyListState = rememberLazyListState(),
    showChips: Boolean = true,
    archivedIds: Set<Long>,
    pinnedIds: Set<Long>,
    starredThreadIds: Set<Long> = emptySet(),
    selected: Set<Long>,
    initialFilter: InboxFilter = InboxFilter.ALL,
    chipOn: (String) -> Boolean = { true },
    chipOrder: List<String> = emptyList(),
    onChipOrderChange: (List<String>) -> Unit = {},
    badgeOn: Boolean = true,
    scrollSpeed: Float = 1f,
    initialQuery: String = "",
    initialSearchOpen: Boolean = false,
    onSearchChange: (String, Boolean) -> Unit = { _, _ -> },
    drafts: Map<Long, String> = emptyMap(),
    leftHanded: Boolean = false,
    swipeOn: Boolean = true,
    onArchiveThread: (Long) -> Unit = {},
    onDeleteThread: (Long) -> Unit = {},
    mutedKeys: Set<String> = emptySet(),
    scrollFriction: Float = 1f,
    onSelectedChange: (Set<Long>) -> Unit,
    onOpenThread: (Long) -> Unit,
    onOpenMessage: (Long, Long, String) -> Unit = { threadId, _, _ -> onOpenThread(threadId) },
    onOpenSearch: () -> Unit = {},
    onMarkAllRead: () -> Unit = {},
    customCategories: List<CustomCategory> = emptyList(),
    categorySwipe: Boolean = false,
    categoryOf: Map<String, String> = emptyMap(),
    onOpenArchive: () -> Unit,
    onOpenBlocked: () -> Unit,
    onOpenTrash: () -> Unit,
    onOpenSettings: () -> Unit,
    onCopyCode: (String) -> Unit,
    onShareCode: (String) -> Unit
) {
    var query by rememberSaveable(initialQuery) { mutableStateOf(initialQuery) }
    var filter by rememberSaveable(initialFilter) { mutableStateOf(initialFilter) }
    var chipOrderState by remember {
        mutableStateOf((chipOrder + InboxFilter.entries.map { it.name }).distinct())
    }
    val timeFormat = remember { SimpleDateFormat("MM/dd HH:mm", Locale.getDefault()) }

    val named = remember(conversations, contacts) {
        conversations.map { it.copy(displayName = contactName(contacts, it.address)) }
    }

    val otps = remember(messages, archivedIds) {
        messages
            .filter { it.threadId !in archivedIds }
            .mapNotNull { m ->
                if (m.category == MessageCategory.OTP) Categorizer.extractOtp(m.body)?.let { m to it }
                else null
            }
            .take(100)
    }

    // Message-level search: every matching message is its own result.
    val results = remember(messages, query) {
        if (query.isBlank()) emptyList()
        else messages
            .filter { normalizeFa(it.body).contains(normalizeFa(query), ignoreCase = true) }
            .sortedByDescending { it.timestamp }
            .take(300)
    }

    var customFilter by rememberSaveable { mutableStateOf<String?>(null) }
    // the back button from a category goes back to "all"
    BackHandler(enabled = filter != InboxFilter.ALL || customFilter != null) {
        filter = InboxFilter.ALL
        customFilter = null
    }
    val materialNow = LocalMaterialMode.current
    val bgColorNow = MaterialTheme.colorScheme.background
    val chipFiltersNow = chipOrderState.mapNotNull { n -> InboxFilter.values().firstOrNull { it.name == n.toString() } }.filter { it != InboxFilter.ARCHIVED }
    val unreadTotal = named.count { it.unreadCount > 0 }
    val visible = named
        .filter { conv ->
            val isArchived = conv.threadId in archivedIds
            val matchesArchive = if (filter == InboxFilter.ARCHIVED) isArchived else !isArchived
            val matchesFilter = when (filter) {
                InboxFilter.ALL, InboxFilter.OTP, InboxFilter.ARCHIVED -> true
                InboxFilter.UNREAD -> conv.unreadCount > 0
                InboxFilter.PERSONAL -> contacts.containsKey(phoneKey(conv.address))
                InboxFilter.BANK -> conv.category == MessageCategory.BANK
                InboxFilter.OFFERS -> conv.category == MessageCategory.OFFERS
                InboxFilter.OTHER -> conv.category == MessageCategory.OTHER
                InboxFilter.STARRED -> conv.threadId in starredThreadIds
            }
            matchesArchive && matchesFilter && (customFilter == null || categoryOf[phoneKey(conv.address)] == customFilter)
        }
        .sortedByDescending { it.threadId in pinnedIds }

    val visibleIds = visible.map { it.threadId }.toSet()

    // Collapsed once the list has scrolled a bit: the title hides and the search field becomes an icon.
    val collapsed by remember {
        derivedStateOf { false }
    }
    var searchOpen by rememberSaveable(initialSearchOpen) { mutableStateOf(initialSearchOpen) }
    LaunchedEffect(query, searchOpen) { onSearchChange(query, searchOpen) }
    PredictiveBackHandler(enabled = query.isNotBlank() || searchOpen) { progress ->
        try {
            progress.collect { }
            query = ""
            searchOpen = false
        } catch (e: kotlinx.coroutines.CancellationException) {
            // the gesture was cancelled; the search stays open
        }
    }
    var menuOpen by remember { mutableStateOf(false) }
    var showRemote by remember { mutableStateOf(false) }
    LaunchedEffect(collapsed) {
        if (collapsed && query.isBlank()) searchOpen = false
    }
    val showField = false

    Box(modifier = Modifier.fillMaxSize()) {
    Column(modifier = Modifier.fillMaxSize().padding(top = 8.dp)) {
        if (selected.isEmpty()) {
            AnimatedVisibility(visible = false) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 0.dp)
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onSelectedChange(emptySet()) }) {
                    Icon(Icons.Filled.Close, contentDescription = "لغو انتخاب")
                }
                Text(
                    selected.size.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.weight(1f))
                IconButton(onClick = {
                    // Selects everything visible, or clears the selection if everything is already selected.
                    val allSelected = visibleIds.isNotEmpty() && visibleIds.all { it in selected }
                    onSelectedChange(if (allSelected) emptySet() else visibleIds)
                }) {
                    Icon(Icons.Filled.SelectAll, contentDescription = "انتخاب همه")
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = if (collapsed) 12.dp else 16.dp, vertical = if (collapsed) 6.dp else 0.dp)
                .then(
                    if (collapsed) Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                    else Modifier
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (collapsed) {
                Text(
                    filter.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            Box {
                IconButton(onClick = { menuOpen = !menuOpen }) {
                    val menuTurn by animateFloatAsState(
                        targetValue = if (menuOpen) 90f else 0f,
                        animationSpec = tween(350),
                        label = "menuTurn"
                    )
                    Icon(
                        if (menuOpen) Icons.Filled.Close else Icons.Filled.Menu,
                        contentDescription = "بیشتر",
                        modifier = Modifier.graphicsLayer { rotationZ = menuTurn }
                    )
                }
            }
            Spacer(Modifier.width(4.dp))
            Box(modifier = Modifier.weight(1f).height(48.dp)) {
            if (!showField) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(com.hisms.app.R.drawable.hisms_logo),
                        contentDescription = "hi SMS",
                        modifier = Modifier
                            .requiredSize(width = 110.dp, height = 55.dp)
                    )
                }
            }
            if (showField) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, RoundedCornerShape(24.dp)),
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
                    ),
                    placeholder = { Text("جستجو در همه‌ی پیام‌ها") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = {
                            query = ""
                            searchOpen = false
                        }) {
                            Icon(Icons.Filled.Close, contentDescription = "بستن جستجو")
                        }
                    }
                )
            }
            }
        }
        Spacer(Modifier.height(10.dp))

        run {
            if (showRemote) {
                RemoteControlDialog(onDismiss = { showRemote = false })
            }
            AnimatedVisibility(visible = menuOpen, enter = easyEnter, exit = easyExit) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MenuAction("بایگانی", Icons.Filled.Archive) { menuOpen = false; onOpenArchive() }
                    MenuAction("سطل زباله", Icons.Filled.Delete) { menuOpen = false; onOpenTrash() }
                    MenuAction("همه خوانده شد", Icons.Filled.DoneAll) { menuOpen = false; onMarkAllRead() }
                    MenuAction("کامپیوتر", Icons.Filled.Computer) { menuOpen = false; showRemote = true }
                    MenuAction("تنظیمات", Icons.Filled.Settings) { menuOpen = false; onOpenSettings() }
                }
            }
            if (showChips && filter != InboxFilter.ARCHIVED) {
                var editingChips by remember { mutableStateOf(false) }
                val visibleFilters = chipOrderState
                    .map { InboxFilter.valueOf(it) }
                    .filter { it != InboxFilter.ARCHIVED && (it == InboxFilter.ALL || chipOn(it.name)) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LazyRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(start = 16.dp, end = 8.dp)
                    ) {
                        items(visibleFilters) { f ->
                            FilterChip(
                                selected = f == filter && customFilter == null,
                                onClick = { filter = f; customFilter = null },
                                shape = RoundedCornerShape(50),
                                label = { Text(if (f == InboxFilter.UNREAD && unreadTotal > 0) "${f.label} ($unreadTotal)" else f.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = filterColor(f).copy(alpha = 0.12f),
                                    labelColor = filterColor(f),
                                    selectedContainerColor = filterColor(f),
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                        items(customCategories) { cat ->
                            FilterChip(
                                selected = customFilter == cat.id,
                                onClick = { customFilter = cat.id; filter = InboxFilter.ALL },
                                shape = RoundedCornerShape(50),
                                label = { Text(cat.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = categoryColor(cat).copy(alpha = 0.12f),
                                    labelColor = categoryColor(cat),
                                    selectedContainerColor = categoryColor(cat),
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
                if (editingChips) {
                    ChipOrderDialog(
                        order = chipOrderState,
                        onChange = {
                            chipOrderState = it
                            onChipOrderChange(it)
                        },
                        onDismiss = { editingChips = false }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))

            if (filter == InboxFilter.OTP) {
                if (otps.isEmpty()) {
                    EmptyState("کدی پیدا نشد")
                } else {
                    val otpKeys = chipFiltersNow.map { "std:${it.name}" } + customCategories.map { "cus:${it.id}" }
                    val otpDrag = remember { floatArrayOf(0f) }
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 120.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(otpKeys, filter, customFilter, categorySwipe) {
                                if (categorySwipe) detectHorizontalDragGestures(
                                    onDragStart = { otpDrag[0] = 0f },
                                    onHorizontalDrag = { change, amount ->
                                        change.consume()
                                        otpDrag[0] += amount
                                    },
                                    onDragEnd = {
                                        val cur = if (customFilter != null) "cus:$customFilter" else "std:${filter.name}"
                                        val idx = otpKeys.indexOf(cur)
                                        val target = when {
                                            otpDrag[0] < -120f -> idx - 1
                                            otpDrag[0] > 120f -> idx + 1
                                            else -> idx
                                        }
                                        if (idx >= 0 && target in otpKeys.indices && target != idx) {
                                            val key = otpKeys[target]
                                            if (key.startsWith("std:")) {
                                                filter = InboxFilter.valueOf(key.removePrefix("std:"))
                                                customFilter = null
                                            } else {
                                                customFilter = key.removePrefix("cus:")
                                                filter = InboxFilter.ALL
                                            }
                                        }
                                        otpDrag[0] = 0f
                                    }
                                )
                            }
                    ) {
                        items(otps, key = { it.first.id }) { (msg, code) ->
                            Box(modifier = Modifier.clickable { onOpenMessage(msg.threadId, msg.id, "") }) {
                                OtpCard(
                                    title = contactName(contacts, msg.address),
                                    code = code,
                                    body = msg.body,
                                    timestamp = msg.timestamp,
                                    isNew = msg.isIncoming && !msg.isRead,
                                    onCopy = { onCopyCode(code) },
                                    onShare = { onShareCode(code) }
                                )
                            }
                        }
                    }
                }
            } else if (visible.isEmpty()) {
                EmptyState("پیامی برای نمایش نیست")
            } else {

                val chipKeys = chipFiltersNow.map { "std:${it.name}" } + customCategories.map { "cus:${it.id}" }
                val currentKey = if (customFilter != null) "cus:$customFilter" else "std:${filter.name}"
                val dragTotal = remember { floatArrayOf(0f) }
                val dragX = remember { androidx.compose.animation.core.Animatable(0f) }
                val swipeScope = rememberCoroutineScope()
                LazyColumn(
                    state = listState,
                    flingBehavior = ScrollableDefaults.flingBehavior(),
                    contentPadding = PaddingValues(bottom = 120.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { translationX = dragX.value }
                        .pointerInput(chipKeys, currentKey, categorySwipe) {
                            if (categorySwipe) detectHorizontalDragGestures(
                                onDragStart = { dragTotal[0] = 0f },
                                onHorizontalDrag = { change, amount ->
                                    change.consume()
                                    dragTotal[0] += amount
                                    swipeScope.launch { dragX.snapTo(dragTotal[0]) }
                                },
                                onDragEnd = {
                                    val idx = chipKeys.indexOf(currentKey)
                                    val target = when {
                                        dragTotal[0] < -120f -> idx - 1
                                        dragTotal[0] > 120f -> idx + 1
                                        else -> idx
                                    }
                                    if (idx >= 0 && target in chipKeys.indices && target != idx) {
                                        val key = chipKeys[target]
                                        if (key.startsWith("std:")) {
                                            filter = InboxFilter.valueOf(key.removePrefix("std:"))
                                            customFilter = null
                                        } else {
                                            customFilter = key.removePrefix("cus:")
                                            filter = InboxFilter.ALL
                                        }
                                    }
                                    swipeScope.launch { dragX.animateTo(0f, androidx.compose.animation.core.tween(250)) }
                                    dragTotal[0] = 0f
                                }
                            )
                        }
                ) {
                    item {
                        // Pinned chats float at the top like stories, in every category.
                val pinnedConvs = named.filter { it.threadId in pinnedIds }
                if (pinnedConvs.isNotEmpty()) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        items(pinnedConvs, key = { it.threadId }) { conv ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(64.dp)
                                    .combinedClickable(
                                        onClick = {
                                            if (selected.isNotEmpty()) {
                                                onSelectedChange(if (conv.threadId in selected) selected - conv.threadId else selected + conv.threadId)
                                            } else {
                                                onOpenThread(conv.threadId)
                                            }
                                        },
                                        onLongClick = {
                                            onSelectedChange(if (conv.threadId in selected) selected - conv.threadId else selected + conv.threadId)
                                        }
                                    )
                            ) {
                                Box {
                                    ContactAvatar(conv.displayName, photos[phoneKey(conv.address)], sizeDp = 52)
                                    if (conv.threadId in selected) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary)
                                        ) {
                                            Icon(
                                                Icons.Filled.Check,
                                                contentDescription = "انتخاب شده",
                                                tint = Color.White,
                                                modifier = Modifier.fillMaxSize().padding(3.dp)
                                            )
                                        }
                                    }
                                    if (conv.unreadCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                if (conv.unreadCount > 9) "9+" else conv.unreadCount.toString(),
                                                color = Color.White,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    conv.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }                    }
                    items(visible.filter { it.threadId !in pinnedIds }, key = { it.threadId }) { conv ->
                        val isSelected = conv.threadId in selected
                        SwipeableRow(
                            leftHanded = leftHanded,
                            enabled = swipeOn && selected.isEmpty(),
                            onArchive = { onArchiveThread(conv.threadId) },
                            onDelete = { onDeleteThread(conv.threadId) }
                        ) {
                            ConversationRow(
                                conversation = conv,
                                pinned = conv.threadId in pinnedIds,
                                selected = isSelected,
                                showBadge = badgeOn,
                                draft = drafts[conv.threadId],
                                muted = phoneKey(conv.address) in mutedKeys,
                                photoUri = photos[phoneKey(conv.address)],
                                onClick = {
                                    if (selected.isNotEmpty()) {
                                        onSelectedChange(if (isSelected) selected - conv.threadId else selected + conv.threadId)
                                    } else {
                                        onOpenThread(conv.threadId)
                                    }
                                },
                                onLongClick = {
                                    onSelectedChange(if (isSelected) selected - conv.threadId else selected + conv.threadId)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
        if (snowSeason()) {
            SnowLayer(modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().height(170.dp))
        }
    }
}

@Composable
internal fun ChipOrderDialog(order: List<String>, onChange: (List<String>) -> Unit, onDismiss: () -> Unit) {
    val materialNowB = LocalMaterialMode.current
    val bgColorB = MaterialTheme.colorScheme.background
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("تمام") } },
        title = { Text("ترتیب دسته‌ها") },
        text = {
            Column {
                order.forEachIndexed { i, name ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(InboxFilter.valueOf(name).label, modifier = Modifier.weight(1f))
                        IconButton(
                            enabled = i > 0,
                            onClick = { onChange(order.toMutableList().also { java.util.Collections.swap(it, i, i - 1) }) }
                        ) {
                            Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "بالا")
                        }
                        IconButton(
                            enabled = i < order.lastIndex,
                            onClick = { onChange(order.toMutableList().also { java.util.Collections.swap(it, i, i + 1) }) }
                        ) {
                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "پایین")
                        }
                    }
                }
            }
        }
    )
}

/** Fades the top edge of the list, so messages disappear softly as they scroll up. */
private fun Modifier.fadingTopEdge(height: Dp = 28.dp): Modifier = composed {
    val materialNowB = LocalMaterialMode.current
    val bgColorB = MaterialTheme.colorScheme.background
    this
        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        drawRect(
            brush = if (materialNowB) SolidColor(bgColorB) else Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black),
                startY = 0f,
                endY = height.toPx()
            ),
            blendMode = BlendMode.DstIn
        )
    }
}

@Composable
private fun MenuAction(label: String, icon: ImageVector, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

/**
 * A fling behavior with two tunable values:
 * speed multiplies the starting velocity, friction makes the list stop sooner (bigger) or later (smaller).
 */
@Composable
fun tunedFling(speed: Float, friction: Float): FlingBehavior {
    val decay = remember(friction) { exponentialDecay<Float>(frictionMultiplier = friction) }
    return remember(speed, decay) {
        object : FlingBehavior {
            override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
                var lastValue = 0f
                AnimationState(initialValue = 0f, initialVelocity = initialVelocity * speed)
                    .animateDecay(decay) {
                        val delta = value - lastValue
                        lastValue = value
                        val consumed = scrollBy(delta)
                        if (abs(delta - consumed) > 0.5f) cancelAnimation()
                    }
                return 0f
            }
        }
    }
}

/** Turns the computer control on or off, and shows the address, code and connected computer. */
@Composable
private fun RemoteControlDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("کنترل از کامپیوتر") },
        text = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("فعال باشد", modifier = Modifier.weight(1f))
                    Switch(
                        checked = RemoteServer.running,
                        onCheckedChange = { on ->
                            runCatching { if (on) RemoteServer.start(context) else RemoteServer.stop() }
                        }
                    )
                }
                if (RemoteServer.running) {
                    Spacer(Modifier.height(8.dp))
                    Text("نشانی: http://${RemoteServer.localIp() ?: "نامشخص"}:${RemoteServer.PORT}")
                    Text("کد جفت‌سازی: ${RemoteServer.pairingCode}")
                    val connectedIp = RemoteServer.connectedIp
                    if (connectedIp != null) Text("متصل: $connectedIp")
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("بستن") } }
    )
}

/** Makes Persian text comparable: Arabic ي and ك become ی and ک, and zero-width joiners are removed. */
private fun normalizeFa(text: String): String =
    text.replace('ي', 'ی').replace('ك', 'ک').replace("\u200c", "")
