package com.flux.app.ui.chat

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Reply
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.flux.app.FluxApplication
import com.flux.app.data.MessageEntity
import com.flux.app.ui.LocalSettings
import com.flux.app.ui.LocalToast
import com.flux.app.ui.clock
import com.flux.app.ui.components.solid
import com.flux.app.ui.components.pressable
import com.flux.app.ui.dayTitle
import com.flux.app.ui.home.ChatAvatar
import com.flux.app.ui.startOfDay
import com.flux.app.ui.theme.LocalPalette
import com.flux.app.ui.theme.Palette
import com.flux.app.ui.theme.rob
import com.flux.app.ui.tr
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.min

/** iOS BubbleShape: tail in a 6 dp margin on the sender side, small corners inside a group. */
class BubbleShape(
    private val radius: Dp, private val tail: Boolean, private val groupedTop: Boolean, private val groupedBottom: Boolean,
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val tw = with(density) { TAIL.toPx() }
        val w = maxOf(size.width - tw, 1f)
        val h = size.height
        val lim = min(w, h) / 2
        val r = min(with(density) { radius.toPx() }, lim)
        val s = min(with(density) { 6.dp.toPx() }, lim)
        val rTR = if (groupedTop) s else r
        val rBR = if (tail) 0f else if (groupedBottom) s else r
        val ten = with(density) { 10.dp.toPx() }
        val p = Path()
        p.moveTo(r, 0f)
        p.lineTo(w - rTR, 0f)
        if (rTR > 0f) p.arcTo(Rect(w - 2 * rTR, 0f, w, 2 * rTR), -90f, 90f, false)
        if (tail) {
            p.lineTo(w, h - ten)
            p.quadraticBezierTo(w + tw * 0.08f, h - tw * 0.25f, w + tw, h)
            p.lineTo(w - ten, h)
        } else {
            p.lineTo(w, h - rBR)
            if (rBR > 0f) p.arcTo(Rect(w - 2 * rBR, h - 2 * rBR, w, h), 0f, 90f, false)
        }
        p.lineTo(r, h)
        if (r > 0f) p.arcTo(Rect(0f, h - 2 * r, 2 * r, h), 90f, 90f, false)
        p.lineTo(0f, r)
        if (r > 0f) p.arcTo(Rect(0f, 0f, 2 * r, 2 * r), 180f, 90f, false)
        p.close()
        return Outline.Generic(p)
    }

    companion object { val TAIL = 6.dp }
}

private sealed interface ChatItem {
    val key: String
    data class Day(val day: Long) : ChatItem { override val key get() = "d$day" }
    data class Msg(val m: MessageEntity, val top: Boolean, val bottom: Boolean) : ChatItem { override val key get() = m.id }
}

private fun buildItems(messages: List<MessageEntity>): List<ChatItem> {
    fun sameRun(a: MessageEntity, b: MessageEntity) =
        a.senderId == b.senderId && abs(b.createdAt - a.createdAt) < 300_000 && startOfDay(a.createdAt) == startOfDay(b.createdAt)
    val out = ArrayList<ChatItem>(messages.size + 8)
    var lastDay = -1L
    messages.forEachIndexed { i, m ->
        val day = startOfDay(m.createdAt)
        if (day != lastDay) { out.add(ChatItem.Day(day)); lastDay = day }
        out.add(ChatItem.Msg(m, i > 0 && sameRun(messages[i - 1], m), i < messages.size - 1 && sameRun(m, messages[i + 1])))
    }
    return out
}

/** Wallpaper: base colour, three drifting soft spots, muted outline-icon pattern drawn once. */
@Composable
fun ChatWallpaper(animated: Boolean, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    val t = if (animated) {
        val inf = rememberInfiniteTransition(label = "wall")
        inf.animateFloat(0f, 1f, infiniteRepeatable(tween(16000, easing = LinearEasing), RepeatMode.Reverse), label = "drift")
    } else null
    val icons = listOf(Icons.Rounded.EmojiEmotions, Icons.Rounded.Mic, Icons.Rounded.AttachFile, Icons.Rounded.Reply)
        .map { rememberVectorPainter(it) }
    val patternColor = if (p.isLight) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.045f)
    Box(modifier.fillMaxSize().background(p.wall[0])) {
        Canvas(Modifier.fillMaxSize().graphicsLayer {}) {
            val k = t?.value ?: 0.5f
            val w = size.width
            val h = size.height
            val d = maxOf(w, h)
            fun spot(c: Color, cx: Float, cy: Float, rad: Float) =
                drawCircle(Brush.radialGradient(listOf(c, c.copy(alpha = 0f)), Offset(cx, cy), rad), rad, Offset(cx, cy))
            spot(p.wall[1], w * (0.68f - 0.4f * k), h * (0.38f - 0.16f * k), d * 0.48f)
            spot(p.wall[2], w * (0.4f + 0.36f * k), h * (0.8f - 0.22f * k), d * 0.42f)
            spot(p.wall[3], w * (0.8f - 0.25f * k), h * (0.48f + 0.36f * k), d * 0.35f)
        }
        Canvas(Modifier.fillMaxSize()) {
            val step = 54.dp.toPx()
            val icon = 20.dp.toPx()
            var row = 0
            var y = 16.dp.toPx()
            while (y < size.height + step) {
                var x = if (row % 2 == 0) 14.dp.toPx() else 14.dp.toPx() + step / 2
                var col = 0
                while (x < size.width + step) {
                    val painter = icons[(row * 5 + col * 3) % icons.size]
                    translate(x - icon / 2, y - icon / 2) {
                        with(painter) { draw(Size(icon, icon), colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(patternColor)) }
                    }
                    x += step; col++
                }
                y += step * 0.86f; row++
            }
        }
    }
}

private val EMOJI = listOf("😀","😂","🥹","😍","😘","😎","🤔","😴","😭","😡","👍","👎","👏","🙏","🔥","❤️","💔","✨","🎉","🎁",
    "⭐","💎","🚀","🌈","☕","🍕","🍑","🐸","🐶","🐱","🌙","☀️","⚡","💯","✅","❌","👀","🤝","💪","🫶")

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatScreen(meId: String, chatId: String, onBack: () -> Unit) {
    val c = FluxApplication.container
    val p = LocalPalette.current
    val st = LocalSettings.current
    val toast = LocalToast.current
    val haptic = LocalHapticFeedback.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val chat by remember(chatId) { c.chats.chat(chatId) }.collectAsState(initial = null)
    val messages by remember(chatId) { c.chats.messages(chatId) }.collectAsState(initial = emptyList())
    val me by remember(meId) { c.session.account(meId) }.collectAsState(initial = null)
    val allChats by remember(meId) { c.chats.chats(meId) }.collectAsState(initial = emptyList())
    var draft by rememberSaveable { mutableStateOf("") }
    var reply by remember { mutableStateOf<MessageEntity?>(null) }
    var showEmoji by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val items = remember(messages) { buildItems(messages).asReversed() }
    val today = tr("today")
    val attachmentLabel = tr("attachment")
    val voiceLabel = tr("voice_message")
    val yesterday = tr("yesterday")

    LaunchedEffect(chatId, messages.size) { c.chats.markRead(chatId, meId) }
    LaunchedEffect(messages.lastOrNull()?.id) { if (messages.isNotEmpty()) listState.animateScrollToItem(0) }

    val ch = chat
    val title = if (ch?.kind == "saved") tr("saved_messages") else ch?.title ?: ""
    val membersCount = ch?.members?.split(",")?.count { it.isNotBlank() } ?: 0
    val membersFmt = tr("members_count")
    val subtitle = when (ch?.kind) {
        "saved", null -> ""
        "group", "channel" -> String.format(membersFmt, membersCount)
        else -> tr("last_seen_recently")
    }
    val isGroup = ch?.kind == "group" || ch?.kind == "channel"
    val otherUnread = allChats.filter { it.id != chatId && !it.isMuted }.sumOf { it.unread }

    Box(Modifier.fillMaxSize()) {
        ChatWallpaper(st.animatedWallpaper && !st.reduceAnimations)
        Column(Modifier.fillMaxSize().imePadding()) {
            // Floating glass header
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    Modifier.heightIn(min = 44.dp).widthIn(min = 44.dp).pressable(onClick = onBack).solid(CircleShape)
                        .padding(horizontal = if (otherUnread > 0) 12.dp else 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.ChevronLeft, tr("back"), tint = p.text, modifier = Modifier.size(24.dp))
                    if (otherUnread > 0) Text(if (otherUnread > 99) "99+" else "$otherUnread", style = rob(14f, FontWeight.Medium), color = p.text)
                }
                Column(
                    Modifier.weight(1f).heightIn(min = 44.dp).solid(CircleShape).padding(horizontal = 16.dp, vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                ) {
                    Text(title, style = rob(15f, FontWeight.Medium), color = p.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (subtitle.isNotEmpty()) Text(subtitle, style = rob(12f), color = p.muted, maxLines = 1)
                }
                Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                    if (ch != null) ChatAvatar(ch, 44.dp)
                }
            }

            LazyColumn(
                state = listState,
                reverseLayout = true,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            ) {
                items(items, key = { it.key }) { item ->
                    when (item) {
                        is ChatItem.Day -> Box(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp), contentAlignment = Alignment.Center) {
                            Text(dayTitle(item.day, st.language, today, yesterday), style = rob(12f, FontWeight.Medium),
                                color = Color.White,
                                modifier = Modifier.background(Color.Black.copy(alpha = if (p.isLight) 0.16f else 0.32f), CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                        is ChatItem.Msg -> {
                            val m = item.m
                            val outgoing = m.senderId == meId
                            var menu by remember { mutableStateOf(false) }
                            Box(Modifier.fillMaxWidth().padding(top = if (item.top) 2.dp else 7.dp).animateItem(
                                fadeInSpec = spring(stiffness = 400f), placementSpec = spring(dampingRatio = 0.8f, stiffness = 500f))) {
                                Box(Modifier.align(if (outgoing) Alignment.CenterEnd else Alignment.CenterStart)
                                    .padding(start = if (outgoing) 44.dp else 0.dp, end = if (outgoing) 0.dp else 44.dp)) {
                                    Bubble(m, outgoing, p, st.fontSize, st.bubbleRadius, item.top, item.bottom, isGroup && !outgoing && !item.top,
                                        Modifier.combinedClickable(
                                            interactionSource = remember { MutableInteractionSource() }, indication = null,
                                            onClick = {}, onLongClick = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); menu = true },
                                        ))
                                    DropdownMenu(menu, { menu = false }, shape = RoundedCornerShape(18.dp), containerColor = p.surface) {
                                        DropdownMenuItem(text = { Text(tr("reply"), style = rob(15f), color = p.text) },
                                            leadingIcon = { Icon(Icons.Rounded.Reply, null, tint = p.text) },
                                            onClick = { reply = m; menu = false })
                                        DropdownMenuItem(text = { Text(tr("copy"), style = rob(15f), color = p.text) },
                                            leadingIcon = { Icon(Icons.Rounded.ContentCopy, null, tint = p.text) },
                                            onClick = { clipboard.setText(AnnotatedString(m.text)); menu = false })
                                        DropdownMenuItem(text = { Text(tr("delete"), style = rob(15f), color = p.danger) },
                                            leadingIcon = { Icon(Icons.Rounded.Delete, null, tint = p.danger) },
                                            onClick = { menu = false; scope.launch { c.chats.deleteMessage(m) } })
                                    }
                                }
                            }
                        }
                    }
                }
                if (messages.isEmpty() && ch != null) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(top = 60.dp, start = 32.dp, end = 32.dp), contentAlignment = Alignment.Center) {
                            Text(String.format(tr("conversation_start"), title), style = rob(14f, FontWeight.Medium), color = Color.White,
                                modifier = Modifier.background(Color.Black.copy(alpha = if (p.isLight) 0.16f else 0.32f), RoundedCornerShape(18.dp))
                                    .padding(horizontal = 16.dp, vertical = 10.dp))
                        }
                    }
                }
            }

            // Reply strip
            AnimatedVisibility(reply != null, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                val r = reply
                Row(
                    Modifier.padding(horizontal = 10.dp).padding(top = 6.dp).fillMaxWidth().solid(RoundedCornerShape(20.dp))
                        .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Reply, null, tint = p.accent)
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.width(2.dp).height(32.dp).background(p.accent))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(r?.senderName ?: "", style = rob(13f, FontWeight.Medium), color = p.accent)
                        Text(r?.text ?: "", style = rob(13f), color = p.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Icon(Icons.Rounded.Close, tr("cancel"), tint = p.muted, modifier = Modifier.size(32.dp).pressable { reply = null }.padding(6.dp))
                }
            }

            // Glass input bar
            val hasText = draft.isNotBlank()
            Row(
                Modifier.fillMaxWidth().then(if (showEmoji) Modifier else Modifier.navigationBarsPadding())
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(Modifier.size(44.dp).pressable { toast.show(attachmentLabel) }.solid(CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.AttachFile, tr("attach"), tint = p.text.copy(alpha = 0.8f), modifier = Modifier.size(22.dp))
                }
                Row(Modifier.weight(1f).heightIn(min = 44.dp).solid(RoundedCornerShape(22.dp)), verticalAlignment = Alignment.Bottom) {
                    Box(Modifier.weight(1f).padding(start = 16.dp, top = 11.dp, bottom = 11.dp)) {
                        if (draft.isEmpty()) Text(tr("message_placeholder"), style = rob(16f), color = p.muted)
                        BasicTextField(draft, { draft = it }, textStyle = rob(16f).copy(color = p.text), maxLines = 6,
                            cursorBrush = SolidColor(p.accent), modifier = Modifier.fillMaxWidth())
                    }
                    Box(Modifier.size(width = 42.dp, height = 44.dp).pressable { showEmoji = !showEmoji }, contentAlignment = Alignment.Center) {
                        AnimatedContent(showEmoji, transitionSpec = { scaleIn() + fadeIn() togetherWith scaleOut() + fadeOut() }, label = "emoji") { e ->
                            Icon(if (e) Icons.Rounded.Keyboard else Icons.Rounded.EmojiEmotions, tr("emoji"), tint = p.muted)
                        }
                    }
                }
                // Mic morphs into a filled accent send button while there is text.
                Box(
                    Modifier.size(44.dp).pressable {
                        if (hasText) {
                            val text = draft.trim()
                            val r = reply
                            val sender = me ?: return@pressable
                            draft = ""; reply = null
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            scope.launch { c.chats.send(chatId, sender, text, r?.text, r?.senderName) }
                        } else toast.show(voiceLabel)
                    },
                    contentAlignment = Alignment.Center,
                ) {
                    AnimatedContent(hasText, transitionSpec = {
                        (scaleIn(spring(dampingRatio = 0.6f, stiffness = 600f), initialScale = 0.3f) + fadeIn()) togetherWith
                            (scaleOut(targetScale = 0.3f) + fadeOut())
                    }, label = "send") { send ->
                        if (send) Box(Modifier.size(44.dp).background(p.accent, CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.ArrowUpward, tr("send"), tint = Color.White, modifier = Modifier.size(22.dp))
                        } else Box(Modifier.size(44.dp).solid(CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Mic, tr("voice_message"), tint = p.text.copy(alpha = 0.8f), modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
            AnimatedVisibility(showEmoji, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                LazyVerticalGrid(
                    GridCells.Adaptive(48.dp),
                    Modifier.navigationBarsPadding().padding(horizontal = 10.dp).padding(bottom = 6.dp).fillMaxWidth().height(240.dp)
                        .solid(RoundedCornerShape(26.dp)),
                    contentPadding = PaddingValues(8.dp),
                ) {
                    items(EMOJI) { e ->
                        Box(Modifier.size(48.dp).pressable { draft += e }, contentAlignment = Alignment.Center) {
                            Text(e, style = rob(26f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Bubble(m: MessageEntity, outgoing: Boolean, p: Palette, fontSize: Float, radius: Float, top: Boolean, bottom: Boolean,
                   showSender: Boolean, modifier: Modifier) {
    val shape = remember(radius, top, bottom) { BubbleShape(radius.dp, !bottom, top, bottom) }
    val fill = if (outgoing) p.bubbleOut else p.bubbleIn
    val textColor = if (outgoing) p.bubbleOutText else p.text
    val tw = BubbleShape.TAIL
    Box(
        modifier
            .drawBehind {
                val outline = shape.createOutline(size, layoutDirection, this)
                scale(scaleX = if (outgoing) 1f else -1f, scaleY = 1f, pivot = center) {
                    translate(0f, 1.dp.toPx()) { drawOutline(outline, Color.Black.copy(alpha = if (p.isLight) 0.06f else 0.18f)) }
                    drawOutline(outline, fill)
                }
            }
            .padding(start = 10.dp + if (outgoing) 0.dp else tw, end = 10.dp + if (outgoing) tw else 0.dp, top = 7.dp, bottom = 7.dp)
            .wrapContentWidth(),
    ) {
        Column {
            if (showSender) Text(m.senderName, style = rob(13f, FontWeight.Medium), color = p.accent, modifier = Modifier.padding(bottom = 2.dp))
            if (m.replyText != null) {
                Row(Modifier.padding(bottom = 4.dp).background(p.accent.copy(alpha = 0.1f), RoundedCornerShape(6.dp)).padding(end = 6.dp)) {
                    Box(Modifier.width(2.dp).height(34.dp).background(p.accent))
                    Column(Modifier.padding(start = 6.dp)) {
                        Text(m.replySender ?: "", style = rob(12f, FontWeight.Medium), color = p.accent)
                        Text(m.replyText, style = rob(12f), color = textColor.copy(alpha = 0.75f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text(m.text, style = rob(fontSize), color = textColor, modifier = Modifier.weight(1f, fill = false))
                Spacer(Modifier.width(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 1.dp)) {
                    Text(clock(m.createdAt), style = rob(11f), color = if (outgoing) p.timeOut else p.timeIn)
                    if (outgoing) {
                        Spacer(Modifier.width(3.dp))
                        Icon(if (m.status == "read" || m.status == "delivered") Icons.Rounded.DoneAll else Icons.Rounded.Done, null,
                            tint = if (m.status == "read") p.readTick else p.timeOut, modifier = Modifier.size(15.dp))
                    }
                }
            }
        }
    }
    @Suppress("UNUSED_VARIABLE") val unused = CornerRadius.Zero
}
