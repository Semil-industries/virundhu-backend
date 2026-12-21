package com.semil.flaver.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.semil.flaver.LocalApp
import com.semil.flaver.R
import com.semil.flaver.data.Dish
import com.semil.flaver.ui.motion.pressScale
import com.semil.flaver.ui.theme.Flaver

val R12 = RoundedCornerShape(12.dp)
val R16 = RoundedCornerShape(16.dp)
val R20 = RoundedCornerShape(20.dp)
val R24 = RoundedCornerShape(24.dp)

fun Modifier.noRippleClick(onClick: () -> Unit) = this.clickable(
    interactionSource = null, indication = null, onClick = onClick,
)

@Composable
fun Photo(@DrawableRes res: Int, modifier: Modifier = Modifier, shape: Shape = R16) {
    Image(
        painter = painterResource(res), contentDescription = null, contentScale = ContentScale.Crop,
        modifier = modifier.clip(shape),
    )
}

/** Photo with a soft bottom scrim for legible text overlays. */
@Composable
fun ScrimPhoto(@DrawableRes res: Int, modifier: Modifier = Modifier, shape: Shape = R20, strength: Float = 0.75f, content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit = {}) {
    Box(modifier.clip(shape)) {
        Image(painterResource(res), null, contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize())
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(0f to Color.Transparent, 0.45f to Color.Black.copy(alpha = strength * 0.25f), 1f to Color.Black.copy(alpha = strength))))
        content()
    }
}

@Composable
fun FCard(modifier: Modifier = Modifier, padding: PaddingValues = PaddingValues(16.dp), shape: Shape = R20, content: @Composable () -> Unit) {
    val c = Flaver.colors
    Box(
        modifier
            .shadow(if (c.isDark) 0.dp else 2.dp, shape, ambientColor = Color(0x14000000), spotColor = Color(0x14000000))
            .clip(shape).background(c.surface)
            .border(1.dp, c.border.copy(alpha = if (c.isDark) 1f else 0.6f), shape)
            .padding(padding),
    ) { content() }
}

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, icon: ImageVector? = null, enabled: Boolean = true, onClick: () -> Unit) {
    val c = Flaver.colors
    Row(
        modifier
            .pressScale(0.97f)
            .height(54.dp)
            .shadow(if (enabled) 10.dp else 0.dp, R16, spotColor = c.brand.copy(alpha = 0.5f), ambientColor = c.brand.copy(alpha = 0.3f))
            .clip(R16)
            .background(if (enabled) Brush.verticalGradient(listOf(c.brand.copy(alpha = 0.92f), c.brand)) else Brush.verticalGradient(listOf(c.border, c.border)))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) { Icon(icon, null, tint = c.onBrand, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(10.dp)) }
        Text(text, color = if (enabled) c.onBrand else c.textMuted, style = MaterialTheme.typography.labelLarge, fontSize = 16.sp)
    }
}

@Composable
fun SecondaryButton(text: String, modifier: Modifier = Modifier, icon: ImageVector? = null, onClick: () -> Unit) {
    val c = Flaver.colors
    Row(
        modifier.pressScale(0.97f).height(52.dp).clip(R16).background(c.surface).border(1.dp, c.border, R16)
            .clickable(onClick = onClick).padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) { Icon(icon, null, tint = c.text, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(10.dp)) }
        Text(text, color = c.text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun LinkText(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Text(text, color = Flaver.colors.brand, style = MaterialTheme.typography.labelLarge, modifier = modifier.clip(R12).clickable(onClick = onClick).padding(8.dp))
}

@Composable
fun FChip(text: String, modifier: Modifier = Modifier, selected: Boolean = false, icon: ImageVector? = null, onClick: () -> Unit = {}) {
    val c = Flaver.colors
    val bg = if (selected) c.brandSoft else c.surface
    val border = if (selected) c.brand else c.border
    Row(
        modifier.pressScale().height(36.dp).clip(CircleShape).background(bg).border(1.dp, border, CircleShape)
            .clickable(onClick = onClick).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) { Icon(icon, null, tint = if (selected) c.brand else c.textSecondary, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp)) }
        Text(text, color = if (selected) c.brand else c.text, style = MaterialTheme.typography.labelMedium, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
    }
}

@Composable
fun VegMark(veg: Boolean, modifier: Modifier = Modifier) {
    val col = if (veg) Color(0xFF1E9A4F) else Color(0xFFD93A30)
    Box(modifier.size(14.dp).border(1.5.dp, col, RoundedCornerShape(3.dp)), contentAlignment = Alignment.Center) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(col))
    }
}

@Composable
fun RatingBadge(rating: Double, count: String? = null, modifier: Modifier = Modifier) {
    val c = Flaver.colors
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(16.dp).clip(CircleShape).background(c.success), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Star, null, tint = Color.White, modifier = Modifier.size(11.dp))
        }
        Spacer(Modifier.width(4.dp))
        Text(if (count != null) "$rating ($count)" else "$rating", style = MaterialTheme.typography.labelMedium, color = c.text)
    }
}

@Composable
fun SectionHeader(title: String, subtitle: String? = null, modifier: Modifier = Modifier, action: String? = null, onAction: () -> Unit = {}) {
    val c = Flaver.colors
    Row(modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.Bottom) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = c.text)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
        }
        if (action != null) Row(Modifier.clip(R12).clickable(onClick = onAction).padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(action, style = MaterialTheme.typography.labelMedium, color = c.brand)
            Icon(Icons.Rounded.ChevronRight, null, tint = c.brand, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
fun CircleIconButton(icon: ImageVector, modifier: Modifier = Modifier, bg: Color = Flaver.colors.surface, tint: Color = Flaver.colors.text, size: Dp = 40.dp, onClick: () -> Unit) {
    Box(
        modifier.pressScale(0.9f).size(size).shadow(4.dp, CircleShape, ambientColor = Color(0x22000000), spotColor = Color(0x22000000))
            .clip(CircleShape).background(bg).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp)) }
}

@Composable
fun TopBar(title: String, subtitle: String? = null, onBack: (() -> Unit)? = null, modifier: Modifier = Modifier, actions: @Composable RowScope.() -> Unit = {}) {
    val c = Flaver.colors
    Row(
        modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            Box(Modifier.pressScale(0.88f).size(40.dp).clip(CircleShape).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = c.text)
            }
            Spacer(Modifier.width(4.dp))
        } else Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary, maxLines = 1)
        }
        actions()
    }
}

/** Animated ADD → stepper with a rolling quantity counter and springy bounce. */
@Composable
fun AddStepper(dish: Dish, modifier: Modifier = Modifier, compact: Boolean = false) {
    val app = LocalApp.current
    val c = Flaver.colors
    val q = app.qty(dish)
    val w by animateDpAsState(if (q == 0) (if (compact) 72.dp else 84.dp) else (if (compact) 84.dp else 96.dp), spring(dampingRatio = 0.55f, stiffness = 500f), label = "w")
    Box(
        modifier
            .width(w).height(if (compact) 32.dp else 36.dp)
            .shadow(6.dp, R12, spotColor = Color(0x33000000))
            .clip(R12).background(if (q == 0) c.surface else c.brand)
            .border(1.dp, if (q == 0) c.border else c.brand, R12),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(q == 0, transitionSpec = { (fadeIn(tween(160)) + scaleIn(initialScale = 0.7f)) togetherWith (fadeOut(tween(120)) + scaleOut(targetScale = 0.7f)) }, label = "add") { empty ->
            if (empty) {
                Text("ADD", color = c.brand, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.fillMaxWidth().pressScale(0.9f).clickable { app.add(dish) }.wrapContentSize())
            } else {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Box(Modifier.size(32.dp).clickable { app.remove(dish) }, contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Remove, "Less", tint = c.onBrand, modifier = Modifier.size(16.dp)) }
                    AnimatedContent(q, transitionSpec = {
                        if (targetState > initialState) (slideInVertically { it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut())
                        else (slideInVertically { -it } + fadeIn()) togetherWith (slideOutVertically { it } + fadeOut())
                    }, label = "qty") { n -> Text("$n", color = c.onBrand, style = MaterialTheme.typography.labelLarge) }
                    Box(Modifier.size(32.dp).clickable { app.add(dish) }, contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Add, "More", tint = c.onBrand, modifier = Modifier.size(16.dp)) }
                }
            }
        }
    }
}

@Composable
fun FSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    val c = Flaver.colors
    Switch(checked, onChange, colors = SwitchDefaults.colors(
        checkedThumbColor = Color.White, checkedTrackColor = c.brand, uncheckedThumbColor = Color.White,
        uncheckedTrackColor = c.border, uncheckedBorderColor = c.border,
    ))
}

@Composable
fun RadioDot(selected: Boolean) {
    val c = Flaver.colors
    val inner by animateDpAsState(if (selected) 10.dp else 0.dp, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "r")
    Box(Modifier.size(22.dp).clip(CircleShape).border(2.dp, if (selected) c.brand else c.textMuted.copy(alpha = 0.5f), CircleShape), contentAlignment = Alignment.Center) {
        Box(Modifier.size(inner).clip(CircleShape).background(c.brand))
    }
}

@Composable
fun IconTile(icon: ImageVector, modifier: Modifier = Modifier, tint: Color = Flaver.colors.brand, bg: Color = Flaver.colors.brandSoft, size: Dp = 40.dp) {
    Box(modifier.size(size).clip(R12).background(bg), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}

@Composable
fun Divider(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(Flaver.colors.border))
}

@Composable
fun Overline(text: String, modifier: Modifier = Modifier) {
    Text(text.uppercase(), style = MaterialTheme.typography.labelSmall, color = Flaver.colors.textMuted, modifier = modifier)
}

@Composable
fun BottomBarContainer(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val c = Flaver.colors
    Box(
        modifier.fillMaxWidth().shadow(16.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp), spotColor = Color(0x22000000))
            .background(c.surface).windowInsetsPadding(WindowInsets.navigationBars).padding(horizontal = 20.dp, vertical = 12.dp),
    ) { content() }
}

/** [active] is read while drawing, so an animated value doesn't recompose anything. */
@Composable
fun ProgressSegments(total: Int, done: Int, active: () -> Float, modifier: Modifier = Modifier) {
    val c = Flaver.colors
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(total) { i ->
            Box(Modifier.weight(1f).height(4.dp).clip(CircleShape).background(c.border)
                .progressFill(c.success) { when { i < done -> 1f; i == done -> active(); else -> 0f } })
        }
    }
}

/** Fills the left [fraction] of the element with a rounded bar, in the draw phase only. */
fun Modifier.progressFill(color: Color, fraction: () -> Float) = drawBehind {
    drawRoundRect(color, size = Size(size.width * fraction(), size.height), cornerRadius = CornerRadius(size.height / 2))
}

/** Small copy of a photo, for avatars and list thumbnails up to about 90 dp. */
@DrawableRes
fun thumb(@DrawableRes res: Int): Int = when (res) {
    R.drawable.food_biryani -> R.drawable.food_biryani_thumb
    R.drawable.food_chettinad_chicken -> R.drawable.food_chettinad_chicken_thumb
    R.drawable.food_dosa -> R.drawable.food_dosa_thumb
    R.drawable.food_idli -> R.drawable.food_idli_thumb
    R.drawable.food_kothu_parotta -> R.drawable.food_kothu_parotta_thumb
    R.drawable.food_lemon_rice -> R.drawable.food_lemon_rice_thumb
    R.drawable.food_meals -> R.drawable.food_meals_thumb
    R.drawable.food_payasam -> R.drawable.food_payasam_thumb
    R.drawable.food_rose_milk -> R.drawable.food_rose_milk_thumb
    R.drawable.person_home_cook -> R.drawable.person_home_cook_thumb
    R.drawable.place_restaurant -> R.drawable.place_restaurant_thumb
    else -> res
}

@Composable
fun Pill(text: String, modifier: Modifier = Modifier, bg: Color = Color.White, fg: Color = Color(0xFF17121F), icon: ImageVector? = null) {
    Row(modifier.clip(CircleShape).background(bg).padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) { Icon(icon, null, tint = fg, modifier = Modifier.size(13.dp)); Spacer(Modifier.width(4.dp)) }
        Text(text, color = fg, style = MaterialTheme.typography.labelMedium, fontSize = 11.sp)
    }
}

@Composable
fun Spacer(h: Dp) = Spacer(Modifier.height(h))

@Composable
fun BrandMark(size: Dp = 64.dp) {
    Box(Modifier.size(size).shadow(18.dp, RoundedCornerShape(size * 0.28f), spotColor = Color(0xFFA56DE2)).clip(RoundedCornerShape(size * 0.28f))
        .background(Brush.linearGradient(listOf(Color(0xFF8A4FC4), Color(0xFF5A2690)))), contentAlignment = Alignment.Center) {
        Text("v", color = Color.White, fontSize = (size.value * 0.55f).sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.offset(y = (-size.value * 0.04f).dp))
    }
}

@Composable
fun rememberUnit() = remember { Unit }
