package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.model.MathGraph

/**
 * Lightweight miniature vector graph preview for Glossary cards and compact diagrams.
 */
@Composable
fun MiniGraphDiagram(
    graph: MathGraph,
    modifier: Modifier = Modifier
) {
    val spec = com.example.ui.theme.LocalMathColors.current.spec
    val edgeColor = spec.ink.copy(alpha = 0.58f)
    val nodeFill = spec.titleGold
    val nodeBorder = spec.paperBg
    val shape = RoundedCornerShape(0.dp)

    Canvas(
        modifier = modifier
            .clip(shape)
            .background(spec.paperBg)
            .border(1.dp, spec.portraitBorder, shape)
    ) {
        val pad = 12.dp.toPx()
        val w = (size.width - 2 * pad).coerceAtLeast(1f)
        val h = (size.height - 2 * pad).coerceAtLeast(1f)

        val pos = graph.vertices.associate { v ->
            v.id to Offset(pad + v.x * w, pad + v.y * h)
        }

        for (e in graph.edges) {
            val a = pos[e.u] ?: continue
            val b = pos[e.v] ?: continue
            drawLine(
                color = edgeColor,
                start = a,
                end = b,
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        val r = if (graph.order >= 8) 3.5.dp.toPx() else 4.5.dp.toPx()
        for (v in graph.vertices) {
            val c = pos[v.id] ?: continue
            drawCircle(color = nodeFill, radius = r, center = c)
            drawCircle(color = nodeBorder, radius = r, center = c, style = Stroke(width = 1.2.dp.toPx()))
        }
    }
}
