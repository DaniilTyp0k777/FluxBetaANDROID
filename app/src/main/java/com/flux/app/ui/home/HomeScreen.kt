package com.flux.app.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.flux.app.ui.components.glass
import com.flux.app.ui.components.pressable
import com.flux.app.ui.settings.SettingsScreen
import com.flux.app.ui.theme.LocalPalette
import com.flux.app.ui.theme.rob
import com.flux.app.ui.tr

/** Floating glass tab bar over the two tab roots (Chats, Settings), as on iOS. */
@Composable
fun HomeScreen(meId: String, unread: Int, onOpenChat: (String) -> Unit, onNewChat: () -> Unit, onOpen: (String) -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Box(Modifier.fillMaxSize()) {
        if (tab == 0) ChatListScreen(meId, onOpenChat = onOpenChat, onAvatar = { tab = 1 })
        else SettingsScreen(meId, onOpen = onOpen)
        TabBarRow(
            tab = tab, unread = unread, onSelect = { tab = it }, onCompose = onNewChat,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun TabBarRow(tab: Int, unread: Int, onSelect: (Int) -> Unit, onCompose: () -> Unit, modifier: Modifier) {
    val p = LocalPalette.current
    val haptic = LocalHapticFeedback.current
    Row(
        modifier.fillMaxWidth().navigationBarsPadding().padding(start = 16.dp, end = 16.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BoxWithConstraints(Modifier.weight(1f).height(64.dp).glass(CircleShape, elevation = 14.dp).padding(5.dp)) {
            val itemWidth = maxWidth / 2
            val pillX by animateDpAsState(itemWidth * tab, spring(dampingRatio = 0.8f, stiffness = 500f), label = "pill")
            Box(
                Modifier.offset(x = pillX).width(itemWidth).fillMaxHeight()
                    .background(p.accent.copy(alpha = if (p.isLight) 0.13f else 0.2f), CircleShape)
            )
            Row(Modifier.fillMaxSize()) {
                listOf(Icons.Rounded.Forum to "tab_chats", Icons.Rounded.Settings to "tab_settings").forEachIndexed { i, (icon, key) ->
                    val active = i == tab
                    Column(
                        Modifier.weight(1f).fillMaxHeight().pressable {
                            if (i != tab) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(i)
                        },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box {
                            Icon(icon, null, tint = if (active) p.accent else p.text.copy(alpha = 0.75f), modifier = Modifier.size(24.dp))
                            if (i == 0 && unread > 0) {
                                Text(
                                    if (unread > 99) "99+" else unread.toString(),
                                    style = rob(11f, FontWeight.Bold), color = Color.White,
                                    modifier = Modifier.align(Alignment.TopEnd).offset(x = 14.dp, y = (-6).dp)
                                        .widthIn(min = 18.dp).background(p.danger, CircleShape)
                                        .border(1.5.dp, if (p.isLight) Color.White else p.bg, CircleShape)
                                        .padding(horizontal = 5.dp),
                                )
                            }
                        }
                        Text(tr(key), style = rob(11f, FontWeight.Medium), color = if (active) p.accent else p.text.copy(alpha = 0.75f))
                    }
                }
            }
        }
        AnimatedVisibility(tab == 0, enter = scaleIn(spring(0.7f, 600f)) + fadeIn(), exit = scaleOut() + fadeOut()) {
            Box(
                Modifier.size(64.dp).pressable(onClick = onCompose).glass(CircleShape, elevation = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Edit, tr("new_message"), tint = p.text, modifier = Modifier.size(24.dp))
            }
        }
    }
}
