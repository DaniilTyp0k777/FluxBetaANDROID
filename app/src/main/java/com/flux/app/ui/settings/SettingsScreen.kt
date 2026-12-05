package com.flux.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.flux.app.FluxApplication
import com.flux.app.ui.LocalSettings
import com.flux.app.ui.LocalToast
import com.flux.app.ui.chat.BubbleShape
import com.flux.app.ui.chat.ChatWallpaper
import com.flux.app.ui.components.Avatar
import com.flux.app.ui.components.FluxField
import com.flux.app.ui.components.glass
import com.flux.app.ui.components.pressable
import com.flux.app.ui.theme.Accent
import com.flux.app.ui.theme.AppearanceMode
import com.flux.app.ui.theme.Brand
import com.flux.app.ui.theme.LocalPalette
import com.flux.app.ui.theme.Palette
import com.flux.app.ui.theme.Wallpaper
import com.flux.app.ui.theme.hex
import com.flux.app.ui.theme.rob
import com.flux.app.ui.tr
import kotlinx.coroutines.launch

private data class Entry(val key: String, val icon: ImageVector, val color: Color, val route: String?, val value: String? = null)

/** Settings tab: profile header, inset grouped cards with coloured tiles, log out. */
@Composable
fun SettingsScreen(meId: String, onOpen: (String) -> Unit) {
    val c = FluxApplication.container
    val p = LocalPalette.current
    val st = LocalSettings.current
    val me by remember(meId) { c.session.account(meId) }.collectAsState(initial = null)
    var confirmLogout by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val langName = when (st.language) { "en" -> "English"; "uk" -> "Українська"; else -> "Русский" }

    val groups = listOf(
        listOf(Entry("section_edit", Icons.Rounded.Edit, hex(0x64748B), "profile")),
        listOf(
            Entry("section_appearance", Icons.Rounded.Palette, hex(0x06B6D4), "appearance", tr(st.appearance.key)),
            Entry("section_language", Icons.Rounded.Language, hex(0x8B5CF6), "language", langName),
        ),
        listOf(Entry("section_stars", Icons.Rounded.Star, hex(0xEAB308), null, "${me?.stars ?: 0}")),
    )

    LazyColumn(
        Modifier.fillMaxSize().background(p.bg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Column(Modifier.fillMaxWidth().statusBarsPadding().padding(top = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Avatar(me?.name ?: "", 100.dp, gold = true)
                Spacer(Modifier.height(12.dp))
                Text(me?.name ?: "", style = rob(24f, FontWeight.Bold), color = p.text, maxLines = 1)
                Text(me?.handle ?: "", style = rob(15f), color = p.muted)
                Spacer(Modifier.height(10.dp))
                Row(Modifier.height(36.dp).glass(CircleShape).padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Star, null, tint = Brand.gold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("${me?.stars ?: 0}", style = rob(15f, FontWeight.Bold), color = p.text)
                }
            }
        }
        items(groups) { group ->
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(p.card)) {
                group.forEachIndexed { i, e ->
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 50.dp).pressable(scaleTo = 0.985f) { e.route?.let(onOpen) }
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(30.dp).background(e.color, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                            Icon(e.icon, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Text(tr(e.key), style = rob(16f), color = p.text, modifier = Modifier.weight(1f), maxLines = 1)
                        e.value?.let { Text(it, style = rob(15f), color = p.muted) }
                        if (e.route != null) Icon(Icons.Rounded.ChevronRight, null, tint = p.muted.copy(alpha = 0.7f))
                    }
                    if (i < group.size - 1) HorizontalDivider(Modifier.padding(start = 58.dp), thickness = 0.5.dp, color = p.border)
                }
            }
        }
        item {
            Box(
                Modifier.fillMaxWidth().height(50.dp).pressable(scaleTo = 0.985f) { confirmLogout = true }
                    .clip(RoundedCornerShape(16.dp)).background(p.card),
                contentAlignment = Alignment.Center,
            ) { Text(tr("log_out"), style = rob(16f, FontWeight.Medium), color = p.danger) }
        }
        item {
            Text("Flux for Android 1.0", style = rob(12f), color = p.muted, modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }

    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            containerColor = p.surface,
            title = { Text(tr("log_out_confirm"), style = rob(17f, FontWeight.Medium), color = p.text) },
            confirmButton = { TextButton({ confirmLogout = false; scope.launch { c.session.signOut() } }) {
                Text(tr("log_out"), color = p.danger, style = rob(15f, FontWeight.Medium)) } },
            dismissButton = { TextButton({ confirmLogout = false }) { Text(tr("cancel"), color = p.accent, style = rob(15f)) } },
        )
    }
}

/** Glass header for pushed settings screens: round back button + centred title capsule. */
@Composable
fun SubHeader(title: String, onBack: () -> Unit) {
    val p = LocalPalette.current
    Box(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 6.dp)) {
        Box(Modifier.size(44.dp).pressable(onClick = onBack).glass(CircleShape).align(Alignment.CenterStart), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.ChevronLeft, tr("back"), tint = p.text)
        }
        Text(title, style = rob(16f, FontWeight.Bold), color = p.text, maxLines = 1,
            modifier = Modifier.align(Alignment.Center).padding(horizontal = 64.dp).glass(CircleShape).padding(horizontal = 18.dp, vertical = 10.dp))
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text.uppercase(), style = rob(12f, FontWeight.Medium), color = LocalPalette.current.muted,
        modifier = Modifier.padding(start = 6.dp, top = 14.dp, bottom = 6.dp))
}

@Composable
fun AppearanceScreen(onBack: () -> Unit) {
    val c = FluxApplication.container
    val p = LocalPalette.current
    val st = LocalSettings.current
    Column(Modifier.fillMaxSize().background(p.bg)) {
        SubHeader(tr("section_appearance"), onBack)
        Column(Modifier.verticalScroll(rememberScrollState()).navigationBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp)) {
            // Live preview
            Box(Modifier.fillMaxWidth().height(250.dp).clip(RoundedCornerShape(22.dp))) {
                ChatWallpaper(st.animatedWallpaper)
                Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth().glass(CircleShape).padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Avatar("Flux", 28.dp)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Flux", style = rob(13f, FontWeight.Medium), color = p.text)
                            Text(tr("last_seen_recently"), style = rob(10f), color = p.muted)
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    PreviewBubble(tr("preview_in"), false, p, st.fontSize, st.bubbleRadius)
                    PreviewBubble(tr("preview_out"), true, p, st.fontSize, st.bubbleRadius)
                }
            }
            SectionLabel(tr("appearance_mode"))
            Row(Modifier.fillMaxWidth().glass(CircleShape).padding(4.dp)) {
                AppearanceMode.entries.forEach { mode ->
                    val active = st.appearance == mode
                    Box(
                        Modifier.weight(1f).height(38.dp).pressable { c.settings.setAppearance(mode) }
                            .background(if (active) p.accent else Color.Transparent, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) { Text(tr(mode.key), style = rob(14f, FontWeight.Medium), color = if (active) Color.White else p.text) }
                }
            }
            SectionLabel(tr("accent_color"))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(p.card).padding(vertical = 8.dp)) {
                Accent.entries.forEach { a ->
                    val active = st.accent == a
                    Box(Modifier.weight(1f).height(44.dp).pressable { c.settings.setAccent(a) }, contentAlignment = Alignment.Center) {
                        if (active) Box(Modifier.size(38.dp).border(2.dp, a.color, CircleShape))
                        Box(Modifier.size(30.dp).background(a.color, CircleShape), contentAlignment = Alignment.Center) {
                            if (active) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
            SectionLabel(tr("wallpaper"))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(Wallpaper.entries) { w ->
                    val active = st.wallpaper == w
                    val walls = w.hexes(!p.isLight, st.accent).map { hex(it) }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.pressable { c.settings.setWallpaper(w) }) {
                        Box(
                            Modifier.size(72.dp, 96.dp).clip(RoundedCornerShape(14.dp))
                                .background(Brush.linearGradient(listOf(walls[1], walls[0], walls[2])))
                                .border(if (active) 2.5.dp else 1.dp, if (active) p.accent else p.border, RoundedCornerShape(14.dp)),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(tr(w.key), style = rob(12f, if (active) FontWeight.Medium else FontWeight.Normal), color = if (active) p.accent else p.muted)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(p.card).padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text(tr("wallpaper_motion"), style = rob(16f), color = p.text, modifier = Modifier.weight(1f))
                Switch(st.animatedWallpaper, { c.settings.setAnimatedWallpaper(it) },
                    colors = SwitchDefaults.colors(checkedTrackColor = p.accent))
            }
            SectionLabel(tr("message_font_size"))
            SliderCard(st.fontSize, 12f..20f, 7, "${st.fontSize.toInt()} pt") { c.settings.setFontSize(it) }
            SectionLabel(tr("bubble_radius"))
            SliderCard(st.bubbleRadius, 4f..24f, 19, "${st.bubbleRadius.toInt()} pt") { c.settings.setBubbleRadius(it) }
            Spacer(Modifier.height(14.dp))
            Box(Modifier.fillMaxWidth().height(46.dp).pressable { c.settings.resetAppearance() }.glass(CircleShape), contentAlignment = Alignment.Center) {
                Text(tr("reset"), style = rob(15f, FontWeight.Medium), color = p.accent)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SliderCard(value: Float, range: ClosedFloatingPointRange<Float>, steps: Int, label: String, onChange: (Float) -> Unit) {
    val p = LocalPalette.current
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(p.card).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Slider(value, onChange, valueRange = range, steps = steps, modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(thumbColor = p.accent, activeTrackColor = p.accent, inactiveTrackColor = p.border))
        Spacer(Modifier.width(10.dp))
        Text(label, style = rob(13f, FontWeight.Medium), color = p.text)
    }
}

@Composable
private fun PreviewBubble(text: String, out: Boolean, p: Palette, font: Float, radius: Float) {
    val shape = BubbleShape(radius.dp, tail = true, groupedTop = false, groupedBottom = false)
    Box(Modifier.fillMaxWidth(), contentAlignment = if (out) Alignment.CenterEnd else Alignment.CenterStart) {
        Row(
            Modifier.graphicsLayerMirror(!out).clip(shape).background(if (out) p.bubbleOut else p.bubbleIn)
                .graphicsLayerMirror(!out).padding(start = if (out) 11.dp else 17.dp, end = if (out) 17.dp else 11.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(text, style = rob(font), color = if (out) p.bubbleOutText else p.text)
            Spacer(Modifier.width(6.dp))
            Text("12:30", style = rob(10f), color = if (out) p.timeOut else p.timeIn)
        }
    }
}

private fun Modifier.graphicsLayerMirror(mirror: Boolean): Modifier =
    if (mirror) this.graphicsLayer { scaleX = -1f } else this

@Composable
fun LanguageScreen(onBack: () -> Unit) {
    val c = FluxApplication.container
    val p = LocalPalette.current
    val st = LocalSettings.current
    Column(Modifier.fillMaxSize().background(p.bg)) {
        SubHeader(tr("section_language"), onBack)
        Column(Modifier.padding(16.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(p.card)) {
            listOf("en" to "English", "ru" to "Русский", "uk" to "Українська").forEachIndexed { i, (code, name) ->
                Row(Modifier.fillMaxWidth().heightIn(min = 52.dp).pressable(scaleTo = 0.985f) { c.settings.setLanguage(code) }.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(name, style = rob(16f), color = p.text, modifier = Modifier.weight(1f))
                    if (st.language == code) Icon(Icons.Rounded.Check, null, tint = p.accent)
                }
                if (i < 2) HorizontalDivider(Modifier.padding(start = 16.dp), thickness = 0.5.dp, color = p.border)
            }
        }
    }
}

@Composable
fun EditProfileScreen(meId: String, onBack: () -> Unit) {
    val c = FluxApplication.container
    val p = LocalPalette.current
    val toast = LocalToast.current
    val me by remember(meId) { c.session.account(meId) }.collectAsState(initial = null)
    var name by remember(me?.id) { mutableStateOf(me?.name ?: "") }
    var username by remember(me?.id) { mutableStateOf(me?.username ?: "") }
    var bio by remember(me?.id) { mutableStateOf(me?.bio ?: "") }
    val scope = rememberCoroutineScope()
    val saved = tr("profile_saved")
    val lang = LocalSettings.current.language
    Column(Modifier.fillMaxSize().background(p.bg)) {
        SubHeader(tr("section_edit"), onBack)
        Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Avatar(name, 96.dp, gold = true)
            Spacer(Modifier.height(6.dp))
            FluxField(name, { name = it }, tr("full_name_label"), p.text, p.muted, p.card, p.border, p.accent)
            FluxField(username, { username = it }, tr("username_label"), p.text, p.muted, p.card, p.border, p.accent)
            FluxField(bio, { bio = it }, tr("bio_placeholder"), p.text, p.muted, p.card, p.border, p.accent, singleLine = false)
            Spacer(Modifier.height(6.dp))
            Box(Modifier.fillMaxWidth().height(50.dp).pressable {
                scope.launch {
                    val err = c.session.updateProfile(meId, name, username, bio)
                    toast.show(if (err == null) saved else com.flux.app.ui.L10n.t(err, lang))
                }
            }.background(p.accent, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Text(tr("save"), style = rob(16f, FontWeight.Medium), color = Color.White)
            }
        }
    }
}
