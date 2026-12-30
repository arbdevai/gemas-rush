package com.arbdevai.gemasrush.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arbdevai.gemasrush.R
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val GemasCream = Color(0xFFFFF7E8)
val GemasInk = Color(0xFF3A2430)
val GemasPink = Color(0xFFFF6FA5)
val GemasPinkDark = Color(0xFFE84F8B)
val GemasGold = Color(0xFFFFC53D)
val GemasCyan = Color(0xFF19B8C9)
val GemasSoftPink = Color(0xFFFFE3EF)
val GemasSoftLavender = Color(0xFFE9E2FF)

fun formatScore(value: Int): String = String.format(Locale("id", "ID"), "%,d", value)

enum class GemasTab(val label: String, val iconRes: Int) {
    HOME("Beranda", R.drawable.ui_home),
    MISSIONS("Misi", R.drawable.ui_target),
    CHARACTERS("Karakter", R.drawable.ui_cat),
    REWARDS("Hadiah", R.drawable.ui_gift)
}

@Composable
fun ChunkyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
    enabled: Boolean = true,
    reducedMotion: Boolean = false,
    bounce: Boolean = false
) {
    val transition = rememberInfiniteTransition(label = "chunkyButton")
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = if (bounce && !reducedMotion) 1.025f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(720, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "buttonPulse"
    )
    Box(
        modifier = modifier
            .graphicsLayer { scaleX = pulse; scaleY = pulse }
            .shadow(if (primary) 8.dp else 3.dp, RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .background(
                when {
                    !enabled -> Color(0xFFD8CBD2)
                    primary -> GemasPink
                    else -> Color.White
                }
            )
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = if (primary && enabled) Color.White else GemasInk,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun IconChip(iconRes: Int, text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .shadow(3.dp, RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.94f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Image(painterResource(iconRes), contentDescription = null, modifier = Modifier.size(24.dp))
        Text(text, fontWeight = FontWeight.Black, fontSize = 15.sp, color = GemasInk)
    }
}

@Composable
fun CuteCard(
    modifier: Modifier = Modifier,
    containerColor: Color = Color.White,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(Modifier.padding(16.dp)) { content() }
    }
}

@Composable
fun CuteProgress(progress: Float, modifier: Modifier = Modifier, height: Dp = 14.dp) {
    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(Color(0xFFE8DDE3))
    ) {
        Box(
            Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(height)
                .clip(RoundedCornerShape(50))
                .background(GemasPink)
        )
    }
}

@Composable
fun BobbingImage(
    res: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    reducedMotion: Boolean = false,
    wiggle: Boolean = false
) {
    val transition = rememberInfiniteTransition(label = "bobbing")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(if (wiggle) 650 else 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bobPhase"
    )
    val dy = if (reducedMotion) 0f else sin(phase) * if (wiggle) 3f else 6f
    val rot = if (reducedMotion || !wiggle) 0f else sin(phase) * 5f
    Image(
        painterResource(res),
        contentDescription = contentDescription,
        modifier = modifier.graphicsLayer {
            translationY = dy
            rotationZ = rot
        }
    )
}

@Composable
fun GemasBottomNav(selected: GemasTab, onSelect: (GemasTab) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        GemasTab.entries.forEach { tab ->
            val active = tab == selected
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (active) GemasSoftPink else Color.Transparent)
                    .clickable(role = Role.Tab) { onSelect(tab) }
                    .padding(vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painterResource(tab.iconRes),
                    contentDescription = tab.label,
                    modifier = Modifier.size(34.dp)
                )
                Text(
                    tab.label,
                    fontSize = 12.sp,
                    fontWeight = if (active) FontWeight.Black else FontWeight.Bold,
                    color = GemasInk
                )
            }
        }
    }
}

@Composable
fun ConfettiOverlay(modifier: Modifier = Modifier, reducedMotion: Boolean = false) {
    val transition = rememberInfiniteTransition(label = "confetti")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confettiPhase"
    )
    val colors = listOf(GemasPink, GemasGold, GemasCyan, Color(0xFF8BD450), Color(0xFF8B5CF6))
    Canvas(modifier.fillMaxSize()) {
        if (reducedMotion) return@Canvas
        repeat(54) { i ->
            val seedX = ((i * 73) % 100) / 100f
            val speed = 0.55f + ((i * 29) % 40) / 100f
            val y = ((phase * speed + ((i * 41) % 100) / 100f) % 1f) * size.height
            val x = seedX * size.width + cos((phase * 6.28f) + i) * 12f
            drawCircle(
                color = colors[i % colors.size],
                radius = 4f + (i % 3) * 2f,
                center = Offset(x, y),
                alpha = 0.9f
            )
        }
    }
}

@Composable
fun CoinChip(coins: Int) {
    IconChip(R.drawable.ui_socute_coin, "${formatScore(coins)} SC")
}

fun premiumCharacterRes(id: String): Int? = when (id) {
    "candy_royal" -> R.drawable.player_candy_royal
    "forest_knight" -> R.drawable.player_forest_knight
    "sea_queen" -> R.drawable.player_sea_queen
    else -> null
}
