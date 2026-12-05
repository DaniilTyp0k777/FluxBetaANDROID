package com.flux.app.ui.home

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.flux.app.FluxApplication
import com.flux.app.data.AccountEntity
import com.flux.app.data.ChatEntity
import com.flux.app.ui.LocalSettings
import com.flux.app.ui.chatListStamp
import com.flux.app.ui.components.Avatar
import com.flux.app.ui.components.glass
import com.flux.app.ui.components.solid
import com.flux.app.ui.components.pressable
import com.flux.app.ui.theme.LocalPalette
import com.flux.app.ui.theme.hex
import com.flux.app.ui.theme.rob
import com.flux.app.ui.tr
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

enum class ChatFolder(val key: String) {
    All("folder_all"), Unread("folder_unread"), Personal("folder_personal"), Groups("folder_groups"), Channels("folder_channels");

    fun includes(c: ChatEntity): Boolean = when (this) {
        All -> true
        Unread -> c.unread > 0
        Personal -> c.kind == "direct" || c.kind == "saved"
        Groups -> c.kind == "group"
        Channels -> c.kind == "channel"
    }
}

@Composable
fun ChatAvatar(chat: ChatEntity, size: androidx.compose.ui.unit.Dp) {
    val p = LocalPalette.current
    if (chat.kind == "saved") {
        Box(Modifier.size(size).clip(CircleShape).background(Brush.linearGradient(listOf(p.accent, p.accent2))),
            contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Bookmark, null, tint = Color.White, modifier = Modifier.size(size * 0.45f))
        }
    } else if (chat.kind == "group" || chat.kind == "channel") {
        Box(Modifier.size(size).clip(CircleShape).background(Brush.linearGradient(listOf(hex(0x34D399), hex(0x059669)))),
            contentAlignment = Alignment.Center) {
            Text(chat.title.take(1).uppercase(), style = rob(size.value * 0.4f, FontWeight.Medium), color = Color.White)
        }
    } else Avatar(chat.title, size)
}

/** Chat list: glass header (avatar, title capsule), glass search, folder chips, swipe rows. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListScreen(meId: String, onOpenChat: (String) -> Unit, onAvatar: () -> Unit) {
    val c = FluxApplication.container
    val p = LocalPalette.current
    val lang = LocalSettings.current.language
    val chats by remember(meId) { c.chats.chats(meId) }.collectAsState(initial = emptyList())
    val me by remember(meId) { c.session.account(meId) }.collectAsState(initial = null)
    val accounts by remember { c.session.allAccounts() }.collectAsState(initial = emptyList())
    var query by rememberSaveable { mutableStateOf("") }
    var folder by rememberSaveable { mutableStateOf(ChatFolder.All) }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val savedTitle = tr("saved_messages")

    val q = query.trim().lowercase()
    val visible = chats.filter { ch ->
        folder.includes(ch) && (q.isEmpty() || (if (ch.kind == "saved") savedTitle else ch.title).lowercase().contains(q) ||
            ch.lastMessageText.lowercase().contains(q))
    }
    val people: List<AccountEntity> = if (q.isEmpty()) emptyList() else accounts.filter { a ->
        a.id != meId && chats.none { it.peerId == a.id } &&
            (a.name.lowercase().contains(q) || a.username.lowercase().contains(q.removePrefix("@")))
    }

    Column(Modifier.fillMaxSize().background(p.bg)) {
        Column(Modifier.statusBarsPadding().padding(top = 4.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).pressable(onClick = onAvatar).glass(CircleShape), contentAlignment = Alignment.Center) {
                    Avatar(me?.name ?: "", 36.dp)
                }
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(tr("tab_chats"), style = rob(20f, FontWeight.Bold), color = p.text)
                }
                Spacer(Modifier.size(44.dp))
            }
            Row(
                Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(42.dp).solid(CircleShape, p.card).padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Search, null, tint = p.muted, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) Text(tr("search"), style = rob(15f), color = p.muted)
                    BasicTextField(query, { query = it }, singleLine = true, textStyle = rob(15f).copy(color = p.text),
                        cursorBrush = SolidColor(p.accent), modifier = Modifier.fillMaxWidth())
                }
                if (query.isNotEmpty()) Icon(Icons.Rounded.Close, tr("cancel"), tint = p.muted,
                    modifier = Modifier.size(20.dp).pressable { query = "" })
            }
            if (q.isEmpty() && LocalSettings.current.showFolders) {
                LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ChatFolder.entries) { f ->
                        val active = f == folder
                        val count = if (f == ChatFolder.All) 0 else chats.count { f.includes(it) && it.unread > 0 }
                        Row(
                            Modifier.height(34.dp).pressable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); folder = f
                            }.solid(CircleShape, if (active) p.accent else p.card, stroke = !active).padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(tr(f.key), style = rob(13f, FontWeight.Medium), color = if (active) Color.White else p.text)
                            if (count > 0) {
                                Spacer(Modifier.width(5.dp))
                                Text("$count", style = rob(11f, FontWeight.Bold), color = if (active) p.accent else Color.White,
                                    modifier = Modifier.widthIn(min = 17.dp).background(if (active) Color.White else p.accent, CircleShape)
                                        .padding(horizontal = 5.dp, vertical = 1.dp))
                            }
                        }
                    }
                }
            }
        }

        if (visible.isEmpty() && people.isEmpty()) {
            Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                Text(tr(if (q.isEmpty()) "welcome_title" else "nothing_found"), style = rob(19f, FontWeight.Bold), color = p.text)
                Spacer(Modifier.height(6.dp))
                Text(tr(if (q.isEmpty()) "welcome_subtitle" else "nothing_found_hint"), style = rob(14f), color = p.muted)
                Spacer(Modifier.height(120.dp))
            }
        } else {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 110.dp)) {
                items(visible, key = { it.id }) { chat ->
                    val state = rememberSwipeToDismissBoxState(confirmValueChange = { v ->
                        when (v) {
                            SwipeToDismissBoxValue.StartToEnd -> {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                scope.launch { c.chats.togglePin(chat) }
                            }
                            SwipeToDismissBoxValue.EndToStart -> {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                scope.launch { c.chats.deleteChat(chat) }
                            }
                            else -> {}
                        }
                        false
                    })
                    SwipeToDismissBox(
                        state = state,
                        modifier = Modifier.animateItem(),
                        backgroundContent = {
                            val toRight = state.dismissDirection == SwipeToDismissBoxValue.StartToEnd
                            Box(
                                Modifier.fillMaxSize().background(if (toRight) hex(0x16A34A) else p.danger).padding(horizontal = 24.dp),
                                contentAlignment = if (toRight) Alignment.CenterStart else Alignment.CenterEnd,
                            ) {
                                Icon(if (toRight) Icons.Rounded.PushPin else Icons.Rounded.Delete, null, tint = Color.White)
                            }
                        },
                    ) {
                        ChatRow(chat, savedTitle, lang) { onOpenChat(chat.id) }
                    }
                }
                if (people.isNotEmpty()) {
                    item { Text(tr("global_search"), style = rob(12f, FontWeight.Medium), color = p.muted,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) }
                    items(people, key = { "p" + it.id }) { person ->
                        Row(
                            Modifier.fillMaxWidth().background(p.bg).pressable(scaleTo = 0.98f) {
                                val meAcc = me ?: return@pressable
                                scope.launch {
                                    val chat = c.chats.openDirect(meAcc, person)
                                    query = ""
                                    onOpenChat(chat.id)
                                }
                            }.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Avatar(person.name, 54.dp)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(person.name, style = rob(16f, FontWeight.Medium), color = p.text)
                                Text(person.handle, style = rob(13f), color = p.accent)
                            }
                        }
                    }
                }
            }
        }
    }
    @Suppress("UNUSED_VARIABLE") val unused = flowOf(0)
}

@Composable
private fun ChatRow(chat: ChatEntity, savedTitle: String, lang: String, onClick: () -> Unit) {
    val p = LocalPalette.current
    Column(Modifier.background(p.bg)) {
        Row(
            Modifier.fillMaxWidth().pressable(scaleTo = 0.985f, onClick = onClick).padding(start = 12.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ChatAvatar(chat, 54.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (chat.kind == "saved") savedTitle else chat.title, style = rob(16f, FontWeight.Medium), color = p.text,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                    if (chat.isMuted) {
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Rounded.VolumeOff, null, tint = p.muted, modifier = Modifier.size(13.dp))
                    }
                    Spacer(Modifier.weight(1f))
                    Text(chatListStamp(chat.lastActivity, lang), style = rob(12f),
                        color = if (chat.unread > 0 && !chat.isMuted) p.accent else p.muted)
                }
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Text(chat.lastMessageText.ifEmpty { " " }, style = rob(14f), color = p.muted, maxLines = 2, minLines = 2,
                        overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    if (chat.unread > 0) {
                        Text(if (chat.unread > 99) "99+" else chat.unread.toString(), style = rob(12f, FontWeight.Bold), color = Color.White,
                            modifier = Modifier.padding(start = 6.dp, top = 2.dp).widthIn(min = 22.dp)
                                .background(if (chat.isMuted) hex(0x94A3B8) else p.accent, CircleShape)
                                .padding(horizontal = 6.dp, vertical = 2.dp))
                    } else if (chat.isPinned) {
                        Icon(Icons.Rounded.PushPin, null, tint = p.muted, modifier = Modifier.padding(start = 6.dp, top = 2.dp).size(16.dp))
                    }
                }
            }
        }
        HorizontalDivider(Modifier.padding(start = 78.dp), thickness = 0.5.dp, color = p.border.copy(alpha = 0.7f))
    }
}
