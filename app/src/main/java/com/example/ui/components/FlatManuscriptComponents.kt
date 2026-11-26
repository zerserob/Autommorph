package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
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
import com.example.data.GlossaryCategory
import com.example.ui.theme.FlatPaletteSpec
import com.example.ui.theme.LocalMathColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Pitch-black atmospheric void with subtle mist glow and fine CRT horizontal scanlines
 * matching the dark gothic RPG screenshots.
 */
fun Modifier.crtAtmosphereBackground(spec: FlatPaletteSpec): Modifier = this
    .background(spec.paperBg)
    .drawBehind {
        // Subtle radial atmospheric mist behind the void
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(spec.mistGlow.copy(alpha = 0.65f), Color.Transparent),
                center = Offset(size.width * 0.5f, size.height * 0.28f),
                radius = size.maxDimension * 0.62f
            )
        )
        // Subtle CRT phosphor scanlines on dark palettes
        if (spec.crtScanlines) {
            val step = 3.dp.toPx()
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = Color.Black.copy(alpha = 0.24f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
                y += step
            }
        }
    }

/**
 * Draws the unmistakable 1dp bone-silver window border with subtle CRT green-left / red-right
 * chromatic aberration fringe seen on every dialogue & menu box in the 6 screenshots.
 */
fun Modifier.chromaticGrimoireBorder(
    spec: FlatPaletteSpec,
    borderColor: Color = spec.border
): Modifier = this.drawWithContent {
    drawContent()
    val strokePx = 1.dp.toPx()
    val half = strokePx / 2f
    if (spec.chromaticFringe) {
        val shift = 1.dp.toPx()
        // Faint phosphor-green left fringe
        drawRect(
            color = Color(0xFF45D67B).copy(alpha = 0.26f),
            topLeft = Offset(half - shift, half),
            size = Size(size.width - strokePx, size.height - strokePx),
            style = Stroke(width = strokePx)
        )
        // Faint crimson-magenta right fringe
        drawRect(
            color = Color(0xFFE03A52).copy(alpha = 0.28f),
            topLeft = Offset(half + shift, half),
            size = Size(size.width - strokePx, size.height - strokePx),
            style = Stroke(width = strokePx)
        )
    }
    // Primary bone-silver hairline border
    drawRect(
        color = borderColor,
        topLeft = Offset(half, half),
        size = Size(size.width - strokePx, size.height - strokePx),
        style = Stroke(width = strokePx)
    )
}

/**
 * The signature fading arterial-crimson hairline underline seen under active choices
 * ("Who are you?", "Offer your R hand", "Items", "Greed").
 */
@Composable
fun CrimsonFadingUnderline(
    modifier: Modifier = Modifier,
    color: Color = LocalMathColors.current.spec.accent
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(2.dp)
            .background(
                Brush.horizontalGradient(
                    0.0f to color.copy(alpha = 0.15f),
                    0.25f to color.copy(alpha = 0.95f),
                    0.75f to color.copy(alpha = 0.65f),
                    1.0f to Color.Transparent
                )
            )
    )
}

/**
 * Classic dark CRT RPG window frame with optional perched speaker/title plate directly above
 * (mirroring [ Ater Sanguis ] / [ Convict ] above the dialogue box).
 */
@Composable
fun GrimoireWindow(
    modifier: Modifier = Modifier,
    titlePlate: String? = null,
    titlePlateTrailing: (@Composable () -> Unit)? = null,
    contentPadding: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val spec = LocalMathColors.current.spec
    Column(modifier = modifier.fillMaxWidth()) {
        if (titlePlate != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Box(
                    modifier = Modifier
                        .background(spec.sheetBg)
                        .chromaticGrimoireBorder(spec)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = titlePlate,
                        style = MaterialTheme.typography.titleMedium,
                        color = spec.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (titlePlateTrailing != null) {
                    titlePlateTrailing()
                }
            }
            Spacer(Modifier.height(4.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(spec.sheetBg.copy(alpha = 0.94f))
                .chromaticGrimoireBorder(spec)
                .padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}

/**
 * Minimalist text menu option with the signature glowing crimson hairline underline when selected
 * (mirroring "Who are you?", "Items", "Skills", "Equip", "Formation").
 */
@Composable
fun GrimoireMenuChoice(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: String? = null
) {
    val spec = LocalMathColors.current.spec
    Column(
        modifier = modifier
            .heightIn(min = 42.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                color = if (selected) spec.titleGold else spec.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (trailing != null) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = trailing,
                    style = MaterialTheme.typography.labelSmall,
                    color = spec.inkMuted
                )
            }
        }
        Spacer(Modifier.height(3.dp))
        if (selected) {
            CrimsonFadingUnderline(color = spec.accent)
        } else {
            Spacer(Modifier.height(2.dp))
        }
    }
}

/**
 * Crimson-bordered square portrait/sigil frame matching Greed / Nourishment / Aegis skill icons
 * and Ater Sanguis / Morphiel portrait boxes.
 */
@Composable
fun GrimoirePortraitBox(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    borderColor: Color = LocalMathColors.current.spec.portraitBorder,
    content: @Composable BoxScope.() -> Unit
) {
    val spec = LocalMathColors.current.spec
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .background(spec.paperBg)
            .border(1.dp, borderColor),
        content = content
    )
}

/**
 * Bespoke esoteric geometric sigil drawn in fine glowing lines for each Graph Theory category,
 * inspired directly by the tiny mystical icons above Greed, Nourishment, and Aegis.
 */
@Composable
fun GrimoireCategorySigil(
    category: GlossaryCategory,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    val spec = LocalMathColors.current.spec
    val (sigilColor, frameColor) = when (category) {
        GlossaryCategory.VERTEX -> spec.titleGold to spec.border.copy(alpha = 0.7f)
        GlossaryCategory.EDGE -> spec.ink to spec.border.copy(alpha = 0.7f)
        GlossaryCategory.GRAPH -> spec.accent to spec.portraitBorder
        GlossaryCategory.MAPS -> spec.titleGold to spec.portraitBorder
        GlossaryCategory.GROUPS -> spec.exotic to spec.exotic.copy(alpha = 0.75f)
        GlossaryCategory.TOKEN -> spec.secondary to spec.secondary.copy(alpha = 0.75f)
        GlossaryCategory.FAMILY -> spec.titleGold to spec.border.copy(alpha = 0.7f)
    }

    GrimoirePortraitBox(
        size = size,
        borderColor = frameColor,
        modifier = modifier
    ) {
        Canvas(modifier = Modifier.size(size - 10.dp)) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val r = minOf(cx, cy) * 0.82f
            val stroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)

            when (category) {
                GlossaryCategory.VERTEX -> {
                    // 4-point astral vertex with halo
                    drawLine(sigilColor, Offset(cx, cy - r), Offset(cx, cy + r), stroke.width)
                    drawLine(sigilColor, Offset(cx - r, cy), Offset(cx + r, cy), stroke.width)
                    drawCircle(sigilColor, radius = r * 0.36f, center = Offset(cx, cy), style = stroke)
                }
                GlossaryCategory.EDGE -> {
                    // Twin connected nodes with diagonal chord
                    val a = Offset(cx - r * 0.65f, cy + r * 0.55f)
                    val b = Offset(cx + r * 0.65f, cy - r * 0.55f)
                    drawLine(sigilColor, a, b, stroke.width)
                    drawCircle(sigilColor, radius = r * 0.24f, center = a, style = stroke)
                    drawCircle(sigilColor, radius = r * 0.24f, center = b, style = stroke)
                }
                GlossaryCategory.GRAPH -> {
                    // 3x3 Adjacency Matrix / Lattice sigil
                    val d = r * 0.72f
                    drawRect(sigilColor, Offset(cx - d, cy - d), Size(d * 2, d * 2), style = stroke)
                    drawLine(sigilColor, Offset(cx - d, cy), Offset(cx + d, cy), 1.dp.toPx())
                    drawLine(sigilColor, Offset(cx, cy - d), Offset(cx, cy + d), 1.dp.toPx())
                    drawCircle(sigilColor, radius = 2.dp.toPx(), center = Offset(cx - d * 0.5f, cy - d * 0.5f))
                    drawCircle(sigilColor, radius = 2.dp.toPx(), center = Offset(cx + d * 0.5f, cy + d * 0.5f))
                }
                GlossaryCategory.MAPS -> {
                    // Automorphism C4 diamond with inner symmetry cross (like Aegis knotwork)
                    val p = Path().apply {
                        moveTo(cx, cy - r)
                        lineTo(cx + r, cy)
                        lineTo(cx, cy + r)
                        lineTo(cx - r, cy)
                        close()
                    }
                    drawPath(p, sigilColor, style = stroke)
                    drawCircle(sigilColor, radius = r * 0.35f, center = Offset(cx, cy), style = stroke)
                }
                GlossaryCategory.GROUPS -> {
                    // Cyclic symmetry pentagram / group ring
                    drawCircle(sigilColor, radius = r * 0.85f, center = Offset(cx, cy), style = stroke)
                    val pts = (0 until 5).map { i ->
                        val a = -PI / 2.0 + 2.0 * PI * i / 5.0
                        Offset(cx + r * 0.78f * cos(a).toFloat(), cy + r * 0.78f * sin(a).toFloat())
                    }
                    for (i in 0 until 5) {
                        drawLine(sigilColor, pts[i], pts[(i + 2) % 5], 1.1.dp.toPx())
                    }
                }
                GlossaryCategory.TOKEN -> {
                    // Dual sliding token orbs on opposing arcs (evoking F_k(G))
                    drawCircle(sigilColor, radius = r * 0.78f, center = Offset(cx, cy), style = stroke)
                    drawCircle(sigilColor, radius = r * 0.28f, center = Offset(cx - r * 0.45f, cy - r * 0.2f))
                    drawCircle(sigilColor, radius = r * 0.28f, center = Offset(cx + r * 0.45f, cy + r * 0.2f))
                }
                GlossaryCategory.FAMILY -> {
                    // Sacred polyhedral K4 tetrahedron sigil
                    val top = Offset(cx, cy - r * 0.85f)
                    val bl = Offset(cx - r * 0.8f, cy + r * 0.65f)
                    val br = Offset(cx + r * 0.8f, cy + r * 0.65f)
                    val mid = Offset(cx, cy + r * 0.15f)
                    drawLine(sigilColor, top, bl, stroke.width)
                    drawLine(sigilColor, top, br, stroke.width)
                    drawLine(sigilColor, bl, br, stroke.width)
                    drawLine(sigilColor, top, mid, 1.dp.toPx())
                    drawLine(sigilColor, bl, mid, 1.dp.toPx())
                    drawLine(sigilColor, br, mid, 1.dp.toPx())
                }
            }
        }
    }
}

/**
 * Thin horizontal blood-crimson or arcane-violet gauge bar from screenshot 6 (Morphiel / Colossus II).
 */
@Composable
fun GrimoireGaugeBar(
    label: String,
    valueText: String,
    fraction: Float,
    fillColor: Color,
    modifier: Modifier = Modifier
) {
    val spec = LocalMathColors.current.spec
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = spec.inkMuted
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge,
                color = spec.ink
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(spec.fieldBg)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0.03f, 1f))
                    .height(6.dp)
                    .background(fillColor)
            )
        }
    }
}

/**
 * Subtle hairline tag chip in Grimoire style.
 */
@Composable
fun FlatTagBadge(
    text: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    accentHighlight: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val spec = LocalMathColors.current.spec
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .heightIn(min = if (onClick != null) 34.dp else 24.dp)
            .background(if (selected) spec.accentSoft else spec.sheetBg)
            .border(1.dp, if (selected) spec.accent else if (accentHighlight) spec.portraitBorder else spec.divider)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = when {
                selected -> spec.titleGold
                accentHighlight -> spec.titleGold
                else -> spec.ink
            },
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
