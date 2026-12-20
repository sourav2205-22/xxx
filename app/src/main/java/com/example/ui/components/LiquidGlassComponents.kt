package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.formatMoneyCompact
import com.example.model.AgingBucket
import com.example.model.AppLanguage
import com.example.model.PortfolioKpis
import com.example.ui.theme.Bucket1To30Hex
import com.example.ui.theme.Bucket31To60Hex
import com.example.ui.theme.Bucket61To90Hex
import com.example.ui.theme.Bucket90PlusHex
import com.example.ui.theme.BucketCurrentHex
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneSoft
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalClearARColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

fun bucketColor(bucket: AgingBucket): Color = when (bucket) {
    AgingBucket.CURRENT -> BucketCurrentHex
    AgingBucket.DAYS_1_30 -> Bucket1To30Hex
    AgingBucket.DAYS_31_60 -> Bucket31To60Hex
    AgingBucket.DAYS_61_90 -> Bucket61To90Hex
    AgingBucket.DAYS_90_PLUS -> Bucket90PlusHex
}

@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalClearARColors.current
    val baseBg = MaterialTheme.colorScheme.background
    val transition = rememberInfiniteTransition(label = "liquid_orbs")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_drift"
    )

    Box(modifier = modifier.fillMaxSize().background(baseBg)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val emeraldCenter = Offset(
                x = w * (0.18f + 0.08f * cos(drift)),
                y = h * (0.14f + 0.06f * sin(drift))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        EmeraldBright.copy(alpha = if (palette.isDark) 0.22f else 0.16f),
                        EmeraldDeep.copy(alpha = if (palette.isDark) 0.08f else 0.04f),
                        Color.Transparent
                    ),
                    center = emeraldCenter,
                    radius = w * 0.72f
                ),
                center = emeraldCenter,
                radius = w * 0.72f
            )

            val goldCenter = Offset(
                x = w * (0.86f + 0.07f * sin(drift)),
                y = h * (0.34f + 0.08f * cos(drift))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ChampagneGold.copy(alpha = if (palette.isDark) 0.20f else 0.22f),
                        ChampagneSoft.copy(alpha = if (palette.isDark) 0.05f else 0.08f),
                        Color.Transparent
                    ),
                    center = goldCenter,
                    radius = w * 0.68f
                ),
                center = goldCenter,
                radius = w * 0.68f
            )

            val slateCenter = Offset(
                x = w * (0.45f + 0.08f * cos(drift + 1.5f)),
                y = h * (0.86f + 0.05f * sin(drift + 1.5f))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        BucketCurrentHex.copy(alpha = if (palette.isDark) 0.20f else 0.10f),
                        Color.Transparent
                    ),
                    center = slateCenter,
                    radius = w * 0.75f
                ),
                center = slateCenter,
                radius = w * 0.75f
            )

            // Subtle architectural dot grid
            val dotColor = if (palette.isDark) {
                ChampagneGold.copy(alpha = 0.09f)
            } else {
                Color(0xFF0C1411).copy(alpha = 0.045f)
            }
            val spacing = 36.dp.toPx()
            var y = spacing / 2f
            while (y < h) {
                var x = spacing / 2f
                while (x < w) {
                    drawCircle(color = dotColor, radius = 1.1.dp.toPx(), center = Offset(x, y))
                    x += spacing
                }
                y += spacing
            }
        }
        content()
    }
}

enum class GlassTone { DEFAULT, EMERALD, GOLD }

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    tone: GlassTone = GlassTone.DEFAULT,
    cornerRadius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalClearARColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val bgBrush = when (tone) {
        GlassTone.EMERALD -> Brush.linearGradient(
            listOf(
                if (palette.isDark) Color(0xCC0D5C46) else Color(0xF0E6F4EF),
                if (palette.isDark) Color(0xCC091914) else Color(0xF5FFFFFF)
            )
        )
        GlassTone.GOLD -> Brush.linearGradient(
            listOf(
                if (palette.isDark) Color(0x3DC8A971) else Color(0xF0FBF3E4),
                if (palette.isDark) Color(0xC00E1412) else Color(0xF5FFFFFF)
            )
        )
        GlassTone.DEFAULT -> Brush.linearGradient(
            listOf(
                palette.glassCard,
                palette.glassCard.copy(alpha = (palette.glassCard.alpha - 0.05f).coerceAtLeast(0.45f))
            )
        )
    }
    val borderColor = when (tone) {
        GlassTone.EMERALD -> if (palette.isDark) EmeraldBright.copy(alpha = 0.36f) else EmeraldDeep.copy(alpha = 0.24f)
        GlassTone.GOLD -> ChampagneGold.copy(alpha = 0.48f)
        GlassTone.DEFAULT -> palette.glassBorder
    }

    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Box(
        modifier = modifier
            .clip(shape)
            .background(bgBrush)
            .border(BorderStroke(1.dp, borderColor), shape)
            .then(clickMod)
    ) {
        // Specular top glass highlight line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, palette.glassSpecularTop, Color.Transparent)
                    )
                )
        )
        content()
    }
}

@Composable
fun ClearARMonogram(size: Dp = 36.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.32f))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF0E3A2D), Color(0xFF060908), Color(0xFF2B2418))
                )
            )
            .border(1.dp, ChampagneSoft.copy(alpha = 0.5f), RoundedCornerShape(size * 0.32f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.72f)) {
            val w = this.size.width
            val h = this.size.height
            val leftPath = Path().apply {
                moveTo(w * 0.18f, h * 0.76f)
                lineTo(w * 0.5f, h * 0.14f)
                lineTo(w * 0.82f, h * 0.76f)
                lineTo(w * 0.62f, h * 0.76f)
                lineTo(w * 0.5f, h * 0.52f)
                lineTo(w * 0.38f, h * 0.76f)
                close()
            }
            drawPath(leftPath, color = EmeraldDeep)

            val rightPath = Path().apply {
                moveTo(w * 0.5f, h * 0.14f)
                lineTo(w * 0.82f, h * 0.76f)
                lineTo(w * 0.62f, h * 0.76f)
                lineTo(w * 0.5f, h * 0.52f)
                close()
            }
            drawPath(rightPath, color = EmeraldBright)

            drawCircle(
                color = ChampagneSoft,
                radius = w * 0.095f,
                center = Offset(w * 0.5f, h * 0.85f)
            )
        }
    }
}

@Composable
fun AnalystOrb(size: Dp = 32.dp, thinking: Boolean = false) {
    val transition = rememberInfiniteTransition(label = "orb_spin")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (thinking) 1800 else 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_angle"
    )
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF7E4), ChampagneSoft, EmeraldBright, Color(0xFF060908)),
                    center = Offset(r * 0.68f, r * 0.62f),
                    radius = r * 1.45f
                ),
                radius = r
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.55f),
                radius = r - 0.75.dp.toPx(),
                style = Stroke(width = 1.dp.toPx())
            )
            val rad = angle * (PI / 180.0)
            val dotX = center.x + (r * 0.62f) * cos(rad).toFloat()
            val dotY = center.y + (r * 0.34f) * sin(rad).toFloat()
            drawCircle(color = Color.White, radius = r * 0.12f, center = Offset(dotX, dotY))
            val diamond = Path().apply {
                moveTo(center.x, center.y - r * 0.38f)
                lineTo(center.x + r * 0.28f, center.y)
                lineTo(center.x, center.y + r * 0.38f)
                lineTo(center.x - r * 0.28f, center.y)
                close()
            }
            drawPath(diamond, color = Color.White.copy(alpha = 0.9f))
        }
    }
}

@Composable
fun BucketBadge(bucket: AgingBucket, text: String) {
    val palette = LocalClearARColors.current
    val (bg, fg) = when (bucket) {
        AgingBucket.CURRENT -> palette.bucketCurrentBg to palette.bucketCurrentText
        AgingBucket.DAYS_1_30 -> palette.bucket1To30Bg to palette.bucket1To30Text
        AgingBucket.DAYS_31_60 -> palette.bucket31To60Bg to palette.bucket31To60Text
        AgingBucket.DAYS_61_90 -> palette.bucket61To90Bg to palette.bucket61To90Text
        AgingBucket.DAYS_90_PLUS -> palette.bucket90PlusBg to palette.bucket90PlusText
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(0.5.dp, fg.copy(alpha = 0.28f))
    ) {
        Text(
            text = text,
            color = fg,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            maxLines = 1
        )
    }
}

@Composable
fun MiniAgingBars(
    kpis: PortfolioKpis,
    currency: String,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val palette = LocalClearARColors.current
    val total = kpis.totalOutstanding.coerceAtLeast(1.0)
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        AgingBucket.entries.forEach { bucket ->
            val amt = kpis.buckets[bucket]?.amount ?: 0.0
            val pct = (amt / total).toFloat().coerceIn(0f, 1f)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = bucket.key,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                    color = palette.mutedText,
                    modifier = Modifier.width(48.dp)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(palette.glassWell)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (amt > 0.0) pct.coerceAtLeast(0.04f) else 0f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(bucketColor(bucket))
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = formatMoneyCompact(amt, currency, language.localeTag),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.width(68.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun MiniPortfolioDonut(kpis: PortfolioKpis, modifier: Modifier = Modifier) {
    val palette = LocalClearARColors.current
    val total = (kpis.totalOutstanding + kpis.totalCollected).coerceAtLeast(1.0)
    val overdueRatio = (kpis.totalOverdue / total).toFloat()
    val currentRatio = ((kpis.totalOutstanding - kpis.totalOverdue).coerceAtLeast(0.0) / total).toFloat()
    val collectedRatio = (kpis.totalCollected / total).toFloat()

    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Canvas(modifier = Modifier.size(68.dp)) {
            val stroke = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Butt)
            val inset = 5.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            drawArc(color = palette.glassWell, startAngle = 0f, sweepAngle = 360f, useCenter = false, topLeft = Offset(inset, inset), size = arcSize, style = stroke)
            var start = -90f
            val overdueSweep = overdueRatio * 360f
            val currentSweep = currentRatio * 360f
            val collectedSweep = collectedRatio * 360f
            if (overdueSweep > 0f) {
                drawArc(color = Color(0xFF8A2230), startAngle = start, sweepAngle = overdueSweep, useCenter = false, topLeft = Offset(inset, inset), size = arcSize, style = stroke)
                start += overdueSweep
            }
            if (currentSweep > 0f) {
                drawArc(color = BucketCurrentHex, startAngle = start, sweepAngle = currentSweep, useCenter = false, topLeft = Offset(inset, inset), size = arcSize, style = stroke)
                start += currentSweep
            }
            if (collectedSweep > 0f) {
                drawArc(color = EmeraldDeep, startAngle = start, sweepAngle = collectedSweep, useCenter = false, topLeft = Offset(inset, inset), size = arcSize, style = stroke)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            LegendRow(Color(0xFF8A2230), "Overdue ${(overdueRatio * 100).roundToInt()}%")
            LegendRow(BucketCurrentHex, "Current ${(currentRatio * 100).roundToInt()}%")
            LegendRow(EmeraldDeep, "Collected ${(collectedRatio * 100).roundToInt()}%")
        }
    }
}

@Composable
private fun LegendRow(dotColor: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(dotColor))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono, fontSize = 11.sp),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
