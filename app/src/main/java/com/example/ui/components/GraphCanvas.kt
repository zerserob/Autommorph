package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.model.GraphEdge
import com.example.model.MathGraph
import com.example.model.Permutation
import com.example.ui.theme.LocalMathColors
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

/**
 * Interactive mathematical graph drafting canvas supporting:
 *  - Smooth animated vertex morphing under an automorphism φ
 *  - Curved permutation arrows (v -> φ(v)) & fixed-point emerald halos
 *  - Orbit color-coding & Stabilizer pinning
 *  - Token placement indicators & valid 1-step slide edge highlighting
 *  - Interactive vertex tapping, dragging, and edit-mode vertex creation
 */
@Composable
fun InteractiveGraphCanvas(
    graph: MathGraph,
    modifier: Modifier = Modifier,
    activePermutation: Permutation? = null,
    animationTrigger: Int = 0,
    permutationAccentColor: Color = MaterialTheme.colorScheme.secondary,
    showPermutationArrows: Boolean = false,
    orbitIndexByVertex: Map<Int, Int>? = null,
    highlightedVertexIds: Set<Int> = emptySet(),
    selectedVertexId: Int? = null,
    tokenVertexIds: Set<Int> = emptySet(),
    highlightedEdges: Set<GraphEdge> = emptySet(),
    allowDrag: Boolean = true,
    allowEmptyTap: Boolean = false,
    onVertexTap: ((Int) -> Unit)? = null,
    onEmptyTap: ((Float, Float) -> Unit)? = null,
    onVertexDrag: ((Int, Float, Float) -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    val mathColors = LocalMathColors.current
    val density = LocalDensity.current

    val morphProgress = remember { Animatable(0f) }

    LaunchedEffect(animationTrigger, activePermutation) {
        if (animationTrigger > 0 && activePermutation != null && !activePermutation.isIdentity) {
            morphProgress.snapTo(0f)
            morphProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 780, easing = FastOutSlowInEasing)
            )
            // Snap back gently after holding briefly so labels return to canonical spots
            kotlinx.coroutines.delay(550)
            morphProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
            )
        } else {
            morphProgress.snapTo(0f)
        }
    }

    val currentGraph by rememberUpdatedState(graph)
    val currentOnVertexTap by rememberUpdatedState(onVertexTap)
    val currentOnEmptyTap by rememberUpdatedState(onEmptyTap)
    val currentOnVertexDrag by rememberUpdatedState(onVertexDrag)

    var draggedVertexId by remember { mutableStateOf<Int?>(null) }

    val surfaceLowest = colorScheme.surfaceContainerLowest
    val surfaceLow = colorScheme.surfaceContainerLow
    val dotColor = mathColors.canvasDot
    val edgeDefaultColor = colorScheme.onSurface.copy(alpha = 0.34f)
    val vertexFillDefault = colorScheme.surfaceContainerLowest
    val vertexStrokeDefault = colorScheme.primary
    val labelColorDefault = colorScheme.onSurface
    val fixedHaloColor = colorScheme.tertiary
    val tokenColor = colorScheme.secondary
    val orbitPalette = mathColors.orbitPalette

    val nodeRadiusPx = with(density) {
        when {
            graph.order >= 16 -> 14.dp.toPx()
            graph.order >= 10 -> 17.dp.toPx()
            else -> 21.dp.toPx()
        }
    }

    val textPaint = remember(density, graph.order, labelColorDefault) {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textSize = with(density) {
                when {
                    graph.order >= 16 -> 10.dp.toPx()
                    graph.order >= 10 -> 12.dp.toPx()
                    else -> 14.dp.toPx()
                }
            }
        }
    }

    val spec = mathColors.spec
    val shape = RoundedCornerShape(0.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(spec.sheetBg)
            .chromaticGrimoireBorder(spec)
            .drawBehind {
                // Subtle eerie radial mist glow behind the graph
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(spec.mistGlow.copy(alpha = 0.55f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.5f),
                        radius = size.maxDimension * 0.55f
                    )
                )
                // Fine CRT horizontal scanlines on dark palettes
                if (spec.crtScanlines) {
                    val step = 3.dp.toPx()
                    var y = 0f
                    while (y < size.height) {
                        drawLine(
                            color = Color.Black.copy(alpha = 0.28f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                        y += step
                    }
                }
            }
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(allowEmptyTap, nodeRadiusPx) {
                    detectTapGestures { offset ->
                        val pad = nodeRadiusPx * 1.4f
                        val w = (size.width - 2 * pad).coerceAtLeast(1f)
                        val h = (size.height - 2 * pad).coerceAtLeast(1f)
                        val hitRadius = maxOf(nodeRadiusPx * 1.65f, 32f)

                        val hit = currentGraph.vertices.minByOrNull { v ->
                            val vx = pad + v.x * w
                            val vy = pad + v.y * h
                            hypot(offset.x - vx, offset.y - vy)
                        }?.takeIf { v ->
                            val vx = pad + v.x * w
                            val vy = pad + v.y * h
                            hypot(offset.x - vx, offset.y - vy) <= hitRadius
                        }

                        if (hit != null) {
                            currentOnVertexTap?.invoke(hit.id)
                        } else if (allowEmptyTap) {
                            val nx = ((offset.x - pad) / w).coerceIn(0.08f, 0.92f)
                            val ny = ((offset.y - pad) / h).coerceIn(0.08f, 0.92f)
                            currentOnEmptyTap?.invoke(nx, ny)
                        }
                    }
                }
                .pointerInput(allowDrag, nodeRadiusPx) {
                    if (!allowDrag) return@pointerInput
                    detectDragGestures(
                        onDragStart = { startOffset ->
                            val pad = nodeRadiusPx * 1.4f
                            val w = (size.width - 2 * pad).coerceAtLeast(1f)
                            val h = (size.height - 2 * pad).coerceAtLeast(1f)
                            val hitRadius = maxOf(nodeRadiusPx * 1.7f, 34f)
                            draggedVertexId = currentGraph.vertices.firstOrNull { v ->
                                val vx = pad + v.x * w
                                val vy = pad + v.y * h
                                hypot(startOffset.x - vx, startOffset.y - vy) <= hitRadius
                            }?.id
                        },
                        onDragEnd = { draggedVertexId = null },
                        onDragCancel = { draggedVertexId = null },
                        onDrag = { change, _ ->
                            val id = draggedVertexId ?: return@detectDragGestures
                            change.consume()
                            val pad = nodeRadiusPx * 1.4f
                            val w = (size.width - 2 * pad).coerceAtLeast(1f)
                            val h = (size.height - 2 * pad).coerceAtLeast(1f)
                            val nx = ((change.position.x - pad) / w).coerceIn(0.06f, 0.94f)
                            val ny = ((change.position.y - pad) / h).coerceIn(0.06f, 0.94f)
                            currentOnVertexDrag?.invoke(id, nx, ny)
                        }
                    )
                }
        ) {
            val pad = nodeRadiusPx * 1.45f
            val drawW = (size.width - 2 * pad).coerceAtLeast(1f)
            val drawH = (size.height - 2 * pad).coerceAtLeast(1f)

            val basePos = HashMap<Int, Offset>(graph.order)
            for (v in graph.vertices) {
                basePos[v.id] = Offset(pad + v.x * drawW, pad + v.y * drawH)
            }

            // Compute morphed positions when animating φ
            val t = morphProgress.value
            val currentPos = HashMap<Int, Offset>(graph.order)
            for (v in graph.vertices) {
                val start = basePos.getValue(v.id)
                val targetId = activePermutation?.apply(v.id) ?: v.id
                val end = basePos[targetId] ?: start
                if (t > 0.001f && targetId != v.id) {
                    // Subtle perpendicular arc so swapping vertices never collide head-on
                    val mid = Offset((start.x + end.x) / 2f, (start.y + end.y) / 2f)
                    val dx = end.x - start.x
                    val dy = end.y - start.y
                    val len = hypot(dx, dy).coerceAtLeast(1f)
                    val arcOffset = min(len * 0.22f, 34f)
                    val ctrl = Offset(mid.x - (dy / len) * arcOffset, mid.y + (dx / len) * arcOffset)
                    val inv = 1f - t
                    val bx = inv * inv * start.x + 2 * inv * t * ctrl.x + t * t * end.x
                    val by = inv * inv * start.y + 2 * inv * t * ctrl.y + t * t * end.y
                    currentPos[v.id] = Offset(bx, by)
                } else {
                    currentPos[v.id] = start
                }
            }

            // 1. Draw static ghost edges under animation so symmetry invariance is unmistakable
            if (t > 0.02f) {
                for (edge in graph.edges) {
                    val p1 = basePos[edge.u] ?: continue
                    val p2 = basePos[edge.v] ?: continue
                    drawLine(
                        color = edgeDefaultColor.copy(alpha = 0.22f),
                        start = p1,
                        end = p2,
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                    )
                }
            }

            // 2. Draw graph edges (using morphed positions during animation)
            for (edge in graph.edges) {
                val p1 = currentPos[edge.u] ?: continue
                val p2 = currentPos[edge.v] ?: continue
                val isHighlighted = edge in highlightedEdges
                drawLine(
                    color = if (isHighlighted) tokenColor else edgeDefaultColor,
                    start = p1,
                    end = p2,
                    strokeWidth = if (isHighlighted) 3.6.dp.toPx() else 2.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // 3. Draw curved permutation arrows v -> φ(v)
            if (showPermutationArrows && activePermutation != null && !activePermutation.isIdentity) {
                for (v in graph.vertices) {
                    val targetId = activePermutation.apply(v.id)
                    val start = basePos[v.id] ?: continue
                    if (targetId == v.id) {
                        // Fixed point halo ring
                        drawCircle(
                            color = fixedHaloColor.copy(alpha = 0.22f),
                            radius = nodeRadiusPx * 1.48f,
                            center = start
                        )
                        drawCircle(
                            color = fixedHaloColor,
                            radius = nodeRadiusPx * 1.42f,
                            center = start,
                            style = Stroke(
                                width = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f))
                            )
                        )
                    } else {
                        val end = basePos[targetId] ?: continue
                        drawCurvedArrow(
                            start = start,
                            end = end,
                            nodeRadius = nodeRadiusPx,
                            color = permutationAccentColor,
                            strokeWidth = 2.4.dp.toPx()
                        )
                    }
                }
            }

            // 4. Draw vertices
            for (v in graph.vertices) {
                val center = currentPos[v.id] ?: continue
                val isSelected = v.id == selectedVertexId
                val isHighlighted = v.id in highlightedVertexIds
                val hasToken = v.id in tokenVertexIds
                val orbitIdx = orbitIndexByVertex?.get(v.id)

                val fillColor = when {
                    hasToken -> tokenColor
                    isSelected -> colorScheme.primary
                    orbitIdx != null -> orbitPalette[orbitIdx % orbitPalette.size]
                    isHighlighted -> colorScheme.primaryContainer
                    else -> vertexFillDefault
                }

                val strokeColor = when {
                    hasToken -> colorScheme.onSecondary
                    isSelected -> colorScheme.onPrimary
                    orbitIdx != null -> surfaceLowest
                    isHighlighted -> colorScheme.primary
                    else -> vertexStrokeDefault
                }

                val textColor = when {
                    hasToken -> colorScheme.onSecondary
                    isSelected -> colorScheme.onPrimary
                    orbitIdx != null -> Color.White
                    else -> labelColorDefault
                }

                // Selection or token aura
                if (isSelected) {
                    drawCircle(
                        color = colorScheme.primary.copy(alpha = 0.24f),
                        radius = nodeRadiusPx * 1.42f,
                        center = center
                    )
                } else if (hasToken) {
                    drawCircle(
                        color = tokenColor.copy(alpha = 0.25f),
                        radius = nodeRadiusPx * 1.38f,
                        center = center
                    )
                } else if (isHighlighted && orbitIdx == null) {
                    drawCircle(
                        color = colorScheme.primary.copy(alpha = 0.16f),
                        radius = nodeRadiusPx * 1.28f,
                        center = center
                    )
                }

                // Main node disc
                drawCircle(
                    color = fillColor,
                    radius = nodeRadiusPx,
                    center = center
                )
                drawCircle(
                    color = strokeColor,
                    radius = nodeRadiusPx,
                    center = center,
                    style = Stroke(width = if (isSelected || hasToken) 2.6.dp.toPx() else 2.2.dp.toPx())
                )

                // Vertex label
                val label = v.label
                textPaint.color = textColor.toArgb()
                val scaleFactor = if (label.length >= 3) 0.78f else if (label.length == 2) 0.90f else 1f
                val savedSize = textPaint.textSize
                textPaint.textSize = savedSize * scaleFactor
                val baseline = center.y - (textPaint.descent() + textPaint.ascent()) / 2f
                drawContext.canvas.nativeCanvas.drawText(label, center.x, baseline, textPaint)
                textPaint.textSize = savedSize
            }
        }
    }
}

private fun DrawScope.drawCurvedArrow(
    start: Offset,
    end: Offset,
    nodeRadius: Float,
    color: Color,
    strokeWidth: Float
) {
    val dx = end.x - start.x
    val dy = end.y - start.y
    val dist = hypot(dx, dy)
    if (dist < nodeRadius * 1.5f) return

    val ux = dx / dist
    val uy = dy / dist

    // Control point bowed consistently to the right of the directed segment so 2-cycles separate neatly
    val perpX = -uy
    val perpY = ux
    val curveAmp = min(dist * 0.24f, 44f)
    val mid = Offset((start.x + end.x) / 2f + perpX * curveAmp, (start.y + end.y) / 2f + perpY * curveAmp)

    // Trim endpoints to sit neatly just outside vertex circles
    val sDirX = mid.x - start.x
    val sDirY = mid.y - start.y
    val sLen = hypot(sDirX, sDirY).coerceAtLeast(1f)
    val trimStart = Offset(
        start.x + (sDirX / sLen) * (nodeRadius + 4f),
        start.y + (sDirY / sLen) * (nodeRadius + 4f)
    )

    val eDirX = end.x - mid.x
    val eDirY = end.y - mid.y
    val eLen = hypot(eDirX, eDirY).coerceAtLeast(1f)
    val trimEnd = Offset(
        end.x - (eDirX / eLen) * (nodeRadius + 6f),
        end.y - (eDirY / eLen) * (nodeRadius + 6f)
    )

    val path = Path().apply {
        moveTo(trimStart.x, trimStart.y)
        quadraticTo(mid.x, mid.y, trimEnd.x, trimEnd.y)
    }
    drawPath(
        path = path,
        color = color.copy(alpha = 0.86f),
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
    )

    // Arrowhead aligned to end tangent
    val angle = atan2(eDirY.toDouble(), eDirX.toDouble())
    val headLen = 11.dp.toPx()
    val spread = Math.toRadians(26.0)
    val pLeft = Offset(
        trimEnd.x - (headLen * cos(angle - spread)).toFloat(),
        trimEnd.y - (headLen * sin(angle - spread)).toFloat()
    )
    val pRight = Offset(
        trimEnd.x - (headLen * cos(angle + spread)).toFloat(),
        trimEnd.y - (headLen * sin(angle + spread)).toFloat()
    )
    val headPath = Path().apply {
        moveTo(trimEnd.x, trimEnd.y)
        lineTo(pLeft.x, pLeft.y)
        lineTo(pRight.x, pRight.y)
        close()
    }
    drawPath(path = headPath, color = color)
}
