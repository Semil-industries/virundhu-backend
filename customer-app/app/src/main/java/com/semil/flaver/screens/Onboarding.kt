package com.semil.flaver.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.semil.flaver.R
import com.semil.flaver.nav.LocalNav
import com.semil.flaver.nav.Routes
import com.semil.flaver.ui.components.*
import com.semil.flaver.ui.motion.pressScale
import com.semil.flaver.ui.motion.riseIn
import com.semil.flaver.ui.theme.Amethyst
import com.semil.flaver.ui.theme.Flaver
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen() {
    val nav = LocalNav.current
    val spin = remember { Animatable(-90f) }
    val fade = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        launch { spin.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = 120f)) }
        fade.animateTo(1f, tween(700, delayMillis = 250))
        delay(900)
        nav.reset(Routes.Login)
    }
    val glow = rememberInfiniteTransition(label = "glow").animateFloat(0.25f, 0.55f, infiniteRepeatable(tween(1600), RepeatMode.Reverse), label = "g")
    Box(Modifier.fillMaxSize().background(Amethyst.A900).drawBehind {
        drawCircle(Brush.radialGradient(listOf(Amethyst.A600.copy(alpha = glow.value), Color.Transparent), center = center.copy(y = size.height * 0.45f), radius = size.width * 0.8f))
    }) {
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.graphicsLayer { cameraDistance = 12f * density; rotationY = spin.value; scaleX = 1f + spin.value / -300f; scaleY = scaleX }) { BrandMark(76.dp) }
            Spacer(20.dp)
            Text("flaver", color = Color.White, fontSize = 44.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1.5).sp, modifier = Modifier.graphicsLayer { alpha = fade.value; translationY = (1 - fade.value) * 30f })
            Text("Food worth gathering for", color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.graphicsLayer { alpha = fade.value })
        }
        Text("Chennai · Restaurants · Cloud kitchens · Home food", color = Color.White.copy(alpha = 0.55f), style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 28.dp).graphicsLayer { alpha = fade.value })
    }
}

@Composable
fun LoginScreen() {
    val nav = LocalNav.current
    val c = Flaver.colors
    var phone by remember { mutableStateOf("98765 43210") }
    val kb = rememberInfiniteTransition(label = "kb").animateFloat(1f, 1.08f, infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Reverse), label = "k")
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().height(400.dp).clipToBounds()) {
            Photo(R.drawable.food_meals, Modifier.fillMaxSize().graphicsLayer { scaleX = kb.value; scaleY = kb.value }, shape = androidx.compose.ui.graphics.RectangleShape)
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0.55f to Color.Transparent, 1f to c.bg)))
        }
        Column(Modifier.padding(horizontal = 20.dp).offset(y = (-40).dp)) {
            Text("Chennai’s favourite food, delivered or ready for pickup", style = MaterialTheme.typography.headlineMedium, color = c.text, modifier = Modifier.riseIn(0))
            Spacer(8.dp)
            Text("Sign in with your mobile number to continue", style = MaterialTheme.typography.bodyLarge, color = c.textSecondary, modifier = Modifier.riseIn(1))
            Spacer(20.dp)
            Row(Modifier.riseIn(2).fillMaxWidth().height(56.dp).clip(R16).background(c.surface).border(1.5.dp, c.text, R16).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("+91", style = MaterialTheme.typography.titleMedium, color = c.text)
                Box(Modifier.padding(horizontal = 14.dp).width(1.dp).height(24.dp).background(c.border))
                BasicTextField(phone, { phone = it.take(11) }, singleLine = true, textStyle = TextStyle(fontSize = 17.sp, color = c.text, fontWeight = FontWeight.Medium),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), cursorBrush = SolidColor(c.brand), modifier = Modifier.weight(1f))
            }
            Spacer(14.dp)
            PrimaryButton("Continue", Modifier.fillMaxWidth().riseIn(3)) { nav.go(Routes.Otp) }
            Spacer(16.dp)
            Row(verticalAlignment = Alignment.CenterVertically) { Divider(Modifier.weight(1f)); Text("  or  ", color = c.textMuted, style = MaterialTheme.typography.bodySmall); Divider(Modifier.weight(1f)) }
            Spacer(16.dp)
            Row(Modifier.riseIn(4).fillMaxWidth().height(52.dp).clip(R16).background(c.surface).border(1.dp, c.border, R16).clickable { nav.go(Routes.Location) },
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                GoogleG(); Spacer(Modifier.width(10.dp)); Text("Continue with Google", style = MaterialTheme.typography.labelLarge, color = c.text)
            }
            Spacer(16.dp)
            Text("By continuing you agree to our Terms and Privacy Policy", style = MaterialTheme.typography.bodySmall, color = c.textMuted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Spacer(24.dp)
        }
    }
}

@Composable
private fun GoogleG() {
    Box(Modifier.size(20.dp).drawBehind {
        val s = size.minDimension; val stroke = androidx.compose.ui.graphics.drawscope.Stroke(width = s * 0.2f)
        val inset = s * 0.1f; val tl = androidx.compose.ui.geometry.Offset(inset, inset); val sz = androidx.compose.ui.geometry.Size(s - 2 * inset, s - 2 * inset)
        drawArc(Color(0xFFEA4335), 200f, 110f, false, tl, sz, style = stroke)
        drawArc(Color(0xFFFBBC05), 130f, 70f, false, tl, sz, style = stroke)
        drawArc(Color(0xFF34A853), 40f, 90f, false, tl, sz, style = stroke)
        drawArc(Color(0xFF4285F4), -40f, 80f, false, tl, sz, style = stroke)
        drawLine(Color(0xFF4285F4), center, center.copy(x = s - inset), strokeWidth = s * 0.2f)
    })
}

@Composable
fun OtpScreen() {
    val nav = LocalNav.current
    val c = Flaver.colors
    var code by remember { mutableStateOf("4826") }
    var seconds by remember { mutableIntStateOf(24) }
    LaunchedEffect(Unit) { while (seconds > 0) { delay(1000); seconds-- } }
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to c.headerTint, 0.45f to c.bg))) {
        TopBar("", onBack = { nav.back() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Text("Enter verification code", style = MaterialTheme.typography.headlineMedium, color = c.text, modifier = Modifier.riseIn(0))
            Spacer(6.dp)
            Row(Modifier.riseIn(1)) {
                Text("Sent to +91 98765 43210  ", style = MaterialTheme.typography.bodyLarge, color = c.textSecondary)
                Text("Edit", style = MaterialTheme.typography.labelLarge, color = c.brand, modifier = Modifier.clickable { nav.back() })
            }
            Spacer(28.dp)
            BasicTextField(code, { v -> code = v.filter(Char::isDigit).take(6) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                decorationBox = {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        repeat(6) { i ->
                            val ch = code.getOrNull(i)?.toString() ?: ""
                            val focused = i == code.length
                            val pop by animateFloatAsStateSafe(if (ch.isNotEmpty()) 1f else 0f)
                            Box(Modifier.weight(1f).aspectRatio(0.82f).riseIn(2 + i).graphicsLayer { cameraDistance = 10f * density; rotationX = (1f - pop) * 0f; scaleX = 0.92f + 0.08f * pop; scaleY = scaleX }
                                .clip(R16).background(c.surface).border(if (focused) 2.dp else 1.dp, if (focused) c.brand else c.border, R16), contentAlignment = Alignment.Center) {
                                Text(ch, style = MaterialTheme.typography.headlineSmall, color = c.text, modifier = Modifier.graphicsLayer { rotationX = (1f - pop) * 90f; alpha = pop })
                            }
                        }
                    }
                })
            Spacer(18.dp)
            Text(if (seconds > 0) "Didn’t get it?  Resend in 0:${"%02d".format(seconds)}" else "Didn’t get it?  Resend code", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
        }
        Box(Modifier.navigationBarsPadding().imePadding().padding(20.dp)) {
            PrimaryButton("Verify and continue", Modifier.fillMaxWidth(), enabled = code.length >= 4) { nav.go(Routes.Location) }
        }
    }
}

@Composable
private fun animateFloatAsStateSafe(target: Float) = androidx.compose.animation.core.animateFloatAsState(target, spring(dampingRatio = 0.5f, stiffness = 400f), label = "otp")

@Composable
fun LocationScreen() {
    val nav = LocalNav.current
    val c = Flaver.colors
    val pulse = rememberInfiniteTransition(label = "pin")
    val ring by pulse.animateFloat(0f, 1f, infiniteRepeatable(tween(1800)), label = "ring")
    val bob by pulse.animateFloat(0f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "bob")
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to c.headerTint, 0.5f to c.bg)).verticalScroll(rememberScrollState()).statusBarsPadding().padding(horizontal = 20.dp)) {
        Spacer(56.dp)
        Box(Modifier.size(72.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(72.dp).graphicsLayer { scaleX = 0.6f + ring * 0.6f; scaleY = scaleX; alpha = 1f - ring }.clip(CircleShape).background(c.brand.copy(alpha = 0.25f)))
            Box(Modifier.size(52.dp).clip(CircleShape).background(c.surface), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.LocationOn, null, tint = c.brand, modifier = Modifier.size(28.dp).graphicsLayer { translationY = -bob * 4f * density; rotationY = bob * 25f })
            }
        }
        Spacer(24.dp)
        Text("Where should we bring your food?", style = MaterialTheme.typography.headlineMedium, color = c.text, modifier = Modifier.riseIn(0))
        Spacer(10.dp)
        Text("We use your location to show kitchens near you and accurate delivery or pickup times.", style = MaterialTheme.typography.bodyLarge, color = c.textSecondary, modifier = Modifier.riseIn(1))
        Spacer(24.dp)
        PrimaryButton("Use my current location", Modifier.fillMaxWidth().riseIn(2), icon = Icons.Rounded.NearMe) { nav.reset(Routes.Home) }
        Spacer(12.dp)
        SecondaryButton("Enter address manually", Modifier.fillMaxWidth().riseIn(3), icon = Icons.Rounded.MyLocation) { nav.reset(Routes.Home) }
        Spacer(32.dp)
        Overline("Saved addresses")
        Spacer(8.dp)
        listOf(Triple(Icons.Outlined.Home, "Home", "12/4, 2nd Cross St, Adyar, Chennai 600020"), Triple(Icons.Outlined.Apartment, "Office", "Tidel Park, Taramani, Chennai 600113")).forEachIndexed { i, (ic, t, s) ->
            Row(Modifier.riseIn(4 + i).fillMaxWidth().pressScale(0.98f).clip(R16).clickable { nav.reset(Routes.Home) }.padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                IconTile(ic, tint = c.text, bg = c.surface)
                Spacer(Modifier.width(14.dp))
                Column { Text(t, style = MaterialTheme.typography.titleMedium, color = c.text); Text(s, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary) }
            }
        }
        Spacer(40.dp)
    }
}
