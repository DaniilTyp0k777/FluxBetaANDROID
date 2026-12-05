package com.flux.app.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.flux.app.FluxApplication
import com.flux.app.ui.components.FluxField
import com.flux.app.ui.components.pressable
import com.flux.app.ui.theme.Brand
import com.flux.app.ui.theme.hex
import com.flux.app.ui.theme.rob
import com.flux.app.ui.tr
import kotlinx.coroutines.launch

/** Star-shaped Flux logo from auth.html (viewBox 0 0 64 64). */
@Composable
fun FluxLogo(size: androidx.compose.ui.unit.Dp) {
    Canvas(Modifier.size(size)) {
        val pts = listOf(32f to 6f, 40.2f to 22.6f, 58.5f to 25.3f, 45.2f to 38.3f, 48.3f to 56.5f,
            32f to 48.4f, 15.7f to 56.5f, 18.8f to 38.3f, 5.5f to 25.3f, 23.8f to 22.6f)
        val sx = this.size.width / 64f
        val sy = this.size.height / 64f
        val path = Path()
        pts.forEachIndexed { i, (x, y) -> if (i == 0) path.moveTo(x * sx, y * sy) else path.lineTo(x * sx, y * sy) }
        path.close()
        drawPath(path, Brush.linearGradient(Brand.logo, start = Offset.Zero, end = Offset(this.size.width, this.size.height)))
    }
}

/** Local sign in / sign up on the blue gradient (auth.css). Everything stays on the phone. */
@Composable
fun AuthScreen() {
    val session = FluxApplication.container.session
    var signUp by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var username by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorKey by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val ink = hex(0x0F172A)
    val hint = hex(0x94A3B8)
    val fill = hex(0xF8FAFC)
    val stroke = hex(0xE2E8F0)
    val blue = Brand.authTop

    Box(
        Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Brand.authTop, Brand.authBottom))),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.fillMaxSize().systemBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Column(
                Modifier.fillMaxWidth()
                    .shadow(24.dp, RoundedCornerShape(24.dp), ambientColor = Color.Black.copy(alpha = 0.25f))
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                FluxLogo(64.dp)
                Spacer(Modifier.height(14.dp))
                AnimatedContent(signUp, transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) }, label = "auth") { up ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(tr(if (up) "create_account_title" else "sign_in_title"), style = rob(24f, FontWeight.Bold), color = ink,
                            textAlign = TextAlign.Center)
                        Spacer(Modifier.height(6.dp))
                        Text(tr(if (up) "create_account_hint" else "sign_in_hint"), style = rob(14f), color = hint,
                            textAlign = TextAlign.Center)
                        Spacer(Modifier.height(20.dp))
                        if (up) {
                            FluxField(name, { name = it; errorKey = null }, tr("full_name_label"), ink, hint, fill, stroke, blue)
                            Spacer(Modifier.height(10.dp))
                        }
                        FluxField(email, { email = it; errorKey = null }, tr("email_placeholder"), ink, hint, fill, stroke, blue,
                            keyboard = KeyboardType.Email)
                        Spacer(Modifier.height(10.dp))
                        if (up) {
                            FluxField(username, { username = it; errorKey = null }, tr("username_label"), ink, hint, fill, stroke, blue)
                            Spacer(Modifier.height(10.dp))
                        }
                        FluxField(password, { password = it; errorKey = null },
                            tr(if (up) "create_password_placeholder" else "password_label"), ink, hint, fill, stroke, blue, password = true)
                    }
                }
                errorKey?.let {
                    Spacer(Modifier.height(10.dp))
                    Text(tr(it), style = rob(13f, FontWeight.Medium), color = hex(0xEF4444), textAlign = TextAlign.Center)
                }
                Spacer(Modifier.height(18.dp))
                Box(
                    Modifier.fillMaxWidth().height(52.dp)
                        .pressable(enabled = !busy) {
                            busy = true
                            scope.launch {
                                errorKey = if (signUp) session.signUp(name, email, username, password)
                                else session.signIn(email, password)
                                busy = false
                            }
                        }
                        .clip(RoundedCornerShape(14.dp))
                        .background(blue),
                    contentAlignment = Alignment.Center,
                ) {
                    if (busy) CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                    else Text(tr(if (signUp) "sign_up" else "sign_in"), style = rob(16f, FontWeight.Medium), color = Color.White)
                }
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tr(if (signUp) "already_have_account" else "dont_have_account"), style = rob(14f), color = hint)
                    Spacer(Modifier.size(6.dp))
                    Text(tr(if (signUp) "sign_in" else "sign_up"), style = rob(14f, FontWeight.Medium), color = blue,
                        modifier = Modifier.pressable { signUp = !signUp; errorKey = null })
                }
            }
        }
    }
}
