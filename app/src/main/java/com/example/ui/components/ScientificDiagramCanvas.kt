package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DiagramType
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalScienceColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ScientificDiagramCard(
    diagramType: DiagramType,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    if (diagramType == DiagramType.NONE) return
    val textMeasurer = rememberTextMeasurer()
    val scienceColors = LocalScienceColors.current
    val surfaceColor = MaterialTheme.colorScheme.surface
    val onSurface = MaterialTheme.colorScheme.onSurface
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = surfaceColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoGraph,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Scientific Diagram: ${diagramType.displayName}",
                    style = MaterialTheme.typography.titleSmall,
                    color = onSurface,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            ) {
                val labelStyle = TextStyle(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = onSurface,
                )
                when (diagramType) {
                    DiagramType.EUKARYOTIC_CELL -> drawEukaryoticCell(
                        accent = scienceColors.biology.accent,
                        secondary = scienceColors.chemistry.accent,
                        tertiary = scienceColors.physics.accent,
                        textMeasurer = textMeasurer,
                        labelStyle = labelStyle,
                    )
                    DiagramType.DNA_HELIX -> drawDnaHelix(
                        strandA = scienceColors.biology.accent,
                        strandB = scienceColors.chemistry.accent,
                        baseColors = listOf(
                            scienceColors.biology.accent,
                            scienceColors.physics.accent,
                            scienceColors.favoriteRose,
                            scienceColors.chemistry.accent,
                        ),
                        textMeasurer = textMeasurer,
                        labelStyle = labelStyle,
                    )
                    DiagramType.BOHR_ATOM -> drawBohrAtom(
                        accent = scienceColors.chemistry.accent,
                        protonColor = scienceColors.favoriteRose,
                        muted = mutedColor,
                        textMeasurer = textMeasurer,
                        labelStyle = labelStyle,
                    )
                    DiagramType.BONDING_COVALENT -> drawCovalentWater(
                        oxygenColor = scienceColors.chemistry.accent,
                        hydrogenColor = scienceColors.biology.accent,
                        electronColor = accentColor,
                        textMeasurer = textMeasurer,
                        labelStyle = labelStyle,
                    )
                    DiagramType.PH_SCALE -> drawPhScale(
                        textMeasurer = textMeasurer,
                        labelStyle = labelStyle,
                        muted = mutedColor,
                    )
                    DiagramType.NEWTON_FORCES -> drawNewtonForces(
                        blockColor = scienceColors.physics.container,
                        strokeColor = scienceColors.physics.accent,
                        forceColors = listOf(
                            scienceColors.biology.accent,
                            scienceColors.chemistry.accent,
                            scienceColors.favoriteRose,
                        ),
                        textMeasurer = textMeasurer,
                        labelStyle = labelStyle,
                    )
                    DiagramType.OHM_CIRCUIT -> drawOhmCircuit(
                        wireColor = onSurface,
                        accent = scienceColors.physics.accent,
                        resistorColor = scienceColors.chemistry.accent,
                        textMeasurer = textMeasurer,
                        labelStyle = labelStyle,
                    )
                    DiagramType.WAVE_SPECTRUM -> drawWaveAnatomy(
                        waveColor = scienceColors.physics.accent,
                        axisColor = mutedColor,
                        highlight = scienceColors.biology.accent,
                        textMeasurer = textMeasurer,
                        labelStyle = labelStyle,
                    )
                    DiagramType.NONE -> Unit
                }
            }

            if (diagramType.caption.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = diagramType.caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = mutedColor,
                )
            }
        }
    }
}

private fun DrawScope.drawDiagramLabel(
    textMeasurer: TextMeasurer,
    text: String,
    topLeft: Offset,
    style: TextStyle,
) {
    val result = textMeasurer.measure(text, style)
    val clampedX = topLeft.x.coerceIn(0f, (size.width - result.size.width).coerceAtLeast(0f))
    val clampedY = topLeft.y.coerceIn(0f, (size.height - result.size.height).coerceAtLeast(0f))
    drawText(result, topLeft = Offset(clampedX, clampedY))
}

private fun DrawScope.drawEukaryoticCell(
    accent: Color,
    secondary: Color,
    tertiary: Color,
    textMeasurer: TextMeasurer,
    labelStyle: TextStyle,
) {
    val center = Offset(size.width * 0.45f, size.height * 0.52f)
    val rx = size.width * 0.34f
    val ry = size.height * 0.40f

    // Plasma membrane
    drawOval(
        color = accent.copy(alpha = 0.14f),
        topLeft = Offset(center.x - rx, center.y - ry),
        size = Size(rx * 2f, ry * 2f),
    )
    drawOval(
        color = accent,
        topLeft = Offset(center.x - rx, center.y - ry),
        size = Size(rx * 2f, ry * 2f),
        style = Stroke(width = 4f),
    )
    // Nucleus
    val nucCenter = Offset(center.x - rx * 0.2f, center.y - ry * 0.08f)
    drawCircle(color = tertiary.copy(alpha = 0.25f), radius = ry * 0.36f, center = nucCenter)
    drawCircle(color = tertiary, radius = ry * 0.36f, center = nucCenter, style = Stroke(3f))
    drawCircle(color = tertiary, radius = ry * 0.14f, center = nucCenter)

    // Mitochondrion
    val mitoTopLeft = Offset(center.x + rx * 0.25f, center.y + ry * 0.12f)
    drawOval(
        color = secondary.copy(alpha = 0.30f),
        topLeft = mitoTopLeft,
        size = Size(rx * 0.48f, ry * 0.30f),
    )
    drawOval(
        color = secondary,
        topLeft = mitoTopLeft,
        size = Size(rx * 0.48f, ry * 0.30f),
        style = Stroke(2.5f),
    )

    drawDiagramLabel(textMeasurer, "Plasma Membrane", Offset(center.x + rx * 0.55f, 8f), labelStyle)
    drawDiagramLabel(textMeasurer, "Nucleus (DNA)", Offset(8f, 16f), labelStyle)
    drawDiagramLabel(textMeasurer, "Mitochondrion (ATP)", Offset(center.x + rx * 0.15f, size.height - 26f), labelStyle)
}

private fun DrawScope.drawDnaHelix(
    strandA: Color,
    strandB: Color,
    baseColors: List<Color>,
    textMeasurer: TextMeasurer,
    labelStyle: TextStyle,
) {
    val startX = size.width * 0.10f
    val endX = size.width * 0.90f
    val midY = size.height * 0.50f
    val amp = size.height * 0.25f
    val steps = 48

    val path1 = Path()
    val path2 = Path()
    for (i in 0..steps) {
        val t = i / steps.toFloat()
        val x = startX + (endX - startX) * t
        val angle = t * 3f * PI.toFloat()
        val y1 = midY + sin(angle) * amp
        val y2 = midY - sin(angle) * amp
        if (i == 0) {
            path1.moveTo(x, y1)
            path2.moveTo(x, y2)
        } else {
            path1.lineTo(x, y1)
            path2.lineTo(x, y2)
        }
        if (i % 4 == 2) {
            val rungColor = baseColors[(i / 4) % baseColors.size]
            drawLine(
                color = rungColor.copy(alpha = 0.75f),
                start = Offset(x, y1),
                end = Offset(x, (y1 + y2) / 2f),
                strokeWidth = 4f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = baseColors[((i / 4) + 1) % baseColors.size].copy(alpha = 0.75f),
                start = Offset(x, (y1 + y2) / 2f),
                end = Offset(x, y2),
                strokeWidth = 4f,
                cap = StrokeCap.Round,
            )
        }
    }
    drawPath(path1, color = strandA, style = Stroke(width = 5f, cap = StrokeCap.Round))
    drawPath(path2, color = strandB, style = Stroke(width = 5f, cap = StrokeCap.Round))

    drawDiagramLabel(textMeasurer, "5' → 3' Sugar-Phosphate Backbone", Offset(12f, 8f), labelStyle)
    drawDiagramLabel(textMeasurer, "Base Pairs: A=T (2 H-bonds), G≡C (3 H-bonds)", Offset(12f, size.height - 26f), labelStyle)
}

private fun DrawScope.drawBohrAtom(
    accent: Color,
    protonColor: Color,
    muted: Color,
    textMeasurer: TextMeasurer,
    labelStyle: TextStyle,
) {
    val center = Offset(size.width * 0.40f, size.height * 0.50f)
    val r1 = size.height * 0.22f
    val r2 = size.height * 0.40f

    drawCircle(
        color = muted.copy(alpha = 0.55f),
        radius = r1,
        center = center,
        style = Stroke(width = 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))),
    )
    drawCircle(
        color = muted.copy(alpha = 0.55f),
        radius = r2,
        center = center,
        style = Stroke(width = 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))),
    )
    // Nucleus
    drawCircle(color = protonColor.copy(alpha = 0.28f), radius = 18f, center = center)
    drawCircle(color = protonColor, radius = 6f, center = center + Offset(-5f, -3f))
    drawCircle(color = protonColor, radius = 6f, center = center + Offset(5f, 3f))
    drawCircle(color = muted, radius = 6f, center = center + Offset(4f, -4f))

    // Electrons on K shell (2) and L shell (4 for Carbon)
    val kAngles = listOf(0.0, PI)
    kAngles.forEach { a ->
        drawCircle(
            color = accent,
            radius = 7f,
            center = Offset(center.x + r1 * cos(a).toFloat(), center.y + r1 * sin(a).toFloat()),
        )
    }
    val lAngles = listOf(0.4, 1.9, 3.5, 5.0)
    lAngles.forEach { a ->
        drawCircle(
            color = accent,
            radius = 7f,
            center = Offset(center.x + r2 * cos(a).toFloat(), center.y + r2 * sin(a).toFloat()),
        )
    }

    drawDiagramLabel(textMeasurer, "Carbon (Z=6)", Offset(size.width * 0.66f, 16f), labelStyle)
    drawDiagramLabel(textMeasurer, "n=1 (K): 2 e⁻", Offset(size.width * 0.66f, 44f), labelStyle)
    drawDiagramLabel(textMeasurer, "n=2 (L): 4 valence e⁻", Offset(size.width * 0.66f, 70f), labelStyle)
    drawDiagramLabel(textMeasurer, "Nucleus: 6p⁺, 6n⁰", Offset(size.width * 0.66f, 96f), labelStyle)
}

private fun DrawScope.drawCovalentWater(
    oxygenColor: Color,
    hydrogenColor: Color,
    electronColor: Color,
    textMeasurer: TextMeasurer,
    labelStyle: TextStyle,
) {
    val oCenter = Offset(size.width * 0.50f, size.height * 0.42f)
    val h1 = Offset(size.width * 0.30f, size.height * 0.70f)
    val h2 = Offset(size.width * 0.70f, size.height * 0.70f)

    drawLine(color = electronColor, start = oCenter, end = h1, strokeWidth = 6f, cap = StrokeCap.Round)
    drawLine(color = electronColor, start = oCenter, end = h2, strokeWidth = 6f, cap = StrokeCap.Round)

    drawCircle(color = oxygenColor.copy(alpha = 0.25f), radius = 34f, center = oCenter)
    drawCircle(color = oxygenColor, radius = 34f, center = oCenter, style = Stroke(3f))
    drawCircle(color = hydrogenColor.copy(alpha = 0.25f), radius = 22f, center = h1)
    drawCircle(color = hydrogenColor, radius = 22f, center = h1, style = Stroke(3f))
    drawCircle(color = hydrogenColor.copy(alpha = 0.25f), radius = 22f, center = h2)
    drawCircle(color = hydrogenColor, radius = 22f, center = h2, style = Stroke(3f))

    drawDiagramLabel(textMeasurer, "O (δ⁻)", Offset(oCenter.x - 18f, oCenter.y - 8f), labelStyle)
    drawDiagramLabel(textMeasurer, "H (δ⁺)", Offset(h1.x - 18f, h1.y - 8f), labelStyle)
    drawDiagramLabel(textMeasurer, "H (δ⁺)", Offset(h2.x - 18f, h2.y - 8f), labelStyle)
    drawDiagramLabel(textMeasurer, "Bent Polar Geometry (~104.5°)", Offset(12f, 10f), labelStyle)
}

private fun DrawScope.drawPhScale(
    textMeasurer: TextMeasurer,
    labelStyle: TextStyle,
    muted: Color,
) {
    val phColors = listOf(
        Color(0xFFDC2626), Color(0xFFEA580C), Color(0xFFF97316), Color(0xFFF59E0B),
        Color(0xFFEAB308), Color(0xFF84CC16), Color(0xFF22C55E), Color(0xFF10B981),
        Color(0xFF14B8A6), Color(0xFF06B6D4), Color(0xFF0EA5E9), Color(0xFF2563EB),
        Color(0xFF4F46E5), Color(0xFF7C3AED), Color(0xFF6D28D9),
    )
    val startX = 12f
    val barWidth = (size.width - 24f) / 15f
    val barTop = size.height * 0.36f
    val barHeight = 46f

    phColors.forEachIndexed { idx, color ->
        drawRoundRect(
            color = color,
            topLeft = Offset(startX + idx * barWidth, barTop),
            size = Size(barWidth - 3f, barHeight),
            cornerRadius = CornerRadius(6f, 6f),
        )
        if (idx % 2 == 0 || idx == 7) {
            drawDiagramLabel(
                textMeasurer,
                "$idx",
                Offset(startX + idx * barWidth + 4f, barTop + barHeight + 8f),
                labelStyle,
            )
        }
    }
    // Neutral marker at 7
    val neutralX = startX + 7 * barWidth + barWidth / 2f
    drawLine(
        color = muted,
        start = Offset(neutralX, barTop - 20f),
        end = Offset(neutralX, barTop),
        strokeWidth = 3f,
    )
    drawDiagramLabel(textMeasurer, "Acidic ([H⁺] > [OH⁻])", Offset(12f, 14f), labelStyle)
    drawDiagramLabel(textMeasurer, "Neutral", Offset(neutralX - 24f, barTop - 42f), labelStyle)
    drawDiagramLabel(textMeasurer, "Basic ([OH⁻] > [H⁺])", Offset(size.width * 0.62f, 14f), labelStyle)
}

private fun DrawScope.drawNewtonForces(
    blockColor: Color,
    strokeColor: Color,
    forceColors: List<Color>,
    textMeasurer: TextMeasurer,
    labelStyle: TextStyle,
) {
    val cx = size.width * 0.50f
    val cy = size.height * 0.54f
    val boxSize = 56f

    // Ground line
    drawLine(
        color = strokeColor.copy(alpha = 0.5f),
        start = Offset(size.width * 0.12f, cy + boxSize / 2f + 2f),
        end = Offset(size.width * 0.88f, cy + boxSize / 2f + 2f),
        strokeWidth = 3f,
    )
    // Block
    drawRoundRect(
        color = blockColor,
        topLeft = Offset(cx - boxSize / 2f, cy - boxSize / 2f),
        size = Size(boxSize, boxSize),
        cornerRadius = CornerRadius(8f, 8f),
    )
    drawRoundRect(
        color = strokeColor,
        topLeft = Offset(cx - boxSize / 2f, cy - boxSize / 2f),
        size = Size(boxSize, boxSize),
        cornerRadius = CornerRadius(8f, 8f),
        style = Stroke(3f),
    )

    // Vectors: Up (Normal), Down (Gravity), Right (Applied), Left (Friction)
    drawArrow(Offset(cx, cy - boxSize / 2f), Offset(cx, 24f), forceColors[0])
    drawArrow(Offset(cx, cy + boxSize / 2f), Offset(cx, size.height - 20f), forceColors[2])
    drawArrow(Offset(cx + boxSize / 2f, cy), Offset(cx + boxSize / 2f + 90f, cy), forceColors[1])
    drawArrow(Offset(cx - boxSize / 2f, cy), Offset(cx - boxSize / 2f - 64f, cy), forceColors[2])

    drawDiagramLabel(textMeasurer, "F_N (Normal)", Offset(cx + 10f, 14f), labelStyle)
    drawDiagramLabel(textMeasurer, "F_g = mg", Offset(cx + 10f, size.height - 32f), labelStyle)
    drawDiagramLabel(textMeasurer, "F_app", Offset(cx + boxSize / 2f + 46f, cy - 24f), labelStyle)
    drawDiagramLabel(textMeasurer, "f_k", Offset(cx - boxSize / 2f - 54f, cy - 24f), labelStyle)
}

private fun DrawScope.drawArrow(start: Offset, end: Offset, color: Color) {
    drawLine(color = color, start = start, end = end, strokeWidth = 5f, cap = StrokeCap.Round)
    val dx = end.x - start.x
    val dy = end.y - start.y
    val len = kotlin.math.hypot(dx, dy).coerceAtLeast(1f)
    val ux = dx / len
    val uy = dy / len
    val arrowSize = 12f
    val left = Offset(end.x - ux * arrowSize - uy * 7f, end.y - uy * arrowSize + ux * 7f)
    val right = Offset(end.x - ux * arrowSize + uy * 7f, end.y - uy * arrowSize - ux * 7f)
    drawLine(color = color, start = end, end = left, strokeWidth = 4f, cap = StrokeCap.Round)
    drawLine(color = color, start = end, end = right, strokeWidth = 4f, cap = StrokeCap.Round)
}

private fun DrawScope.drawOhmCircuit(
    wireColor: Color,
    accent: Color,
    resistorColor: Color,
    textMeasurer: TextMeasurer,
    labelStyle: TextStyle,
) {
    val left = size.width * 0.18f
    val right = size.width * 0.82f
    val top = size.height * 0.28f
    val bottom = size.height * 0.76f

    // Loop wires
    drawRect(
        color = wireColor.copy(alpha = 0.7f),
        topLeft = Offset(left, top),
        size = Size(right - left, bottom - top),
        style = Stroke(width = 4f),
    )

    // Battery on left
    val midY = (top + bottom) / 2f
    drawLine(color = accent, start = Offset(left - 18f, midY - 10f), end = Offset(left + 18f, midY - 10f), strokeWidth = 6f)
    drawLine(color = accent, start = Offset(left - 10f, midY + 10f), end = Offset(left + 10f, midY + 10f), strokeWidth = 4f)

    // Resistor box on right
    drawRoundRect(
        color = resistorColor,
        topLeft = Offset(right - 14f, midY - 26f),
        size = Size(28f, 52f),
        cornerRadius = CornerRadius(6f, 6f),
    )

    // Current arrow along top
    drawArrow(Offset(size.width * 0.40f, top), Offset(size.width * 0.62f, top), accent)

    drawDiagramLabel(textMeasurer, "V (Battery)", Offset(left + 26f, midY - 10f), labelStyle)
    drawDiagramLabel(textMeasurer, "I (Current)", Offset(size.width * 0.42f, top - 24f), labelStyle)
    drawDiagramLabel(textMeasurer, "R (Ω)", Offset(right - 66f, midY - 10f), labelStyle)
    drawDiagramLabel(textMeasurer, "V = I × R", Offset(size.width * 0.42f, bottom + 8f), labelStyle)
}

private fun DrawScope.drawWaveAnatomy(
    waveColor: Color,
    axisColor: Color,
    highlight: Color,
    textMeasurer: TextMeasurer,
    labelStyle: TextStyle,
) {
    val startX = 24f
    val endX = size.width - 24f
    val midY = size.height * 0.54f
    val amp = size.height * 0.28f

    // Equilibrium axis
    drawLine(
        color = axisColor.copy(alpha = 0.6f),
        start = Offset(startX, midY),
        end = Offset(endX, midY),
        strokeWidth = 2f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
    )

    val path = Path()
    val steps = 80
    for (i in 0..steps) {
        val t = i / steps.toFloat()
        val x = startX + (endX - startX) * t
        val y = midY - sin(t * 4f * PI.toFloat()) * amp
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawPath(path, color = waveColor, style = Stroke(width = 5f, cap = StrokeCap.Round))

    // Wavelength marker between two crests (t = 1/8 and t = 5/8)
    val crest1X = startX + (endX - startX) * 0.125f
    val crest2X = startX + (endX - startX) * 0.625f
    val crestY = midY - amp
    drawLine(color = highlight, start = Offset(crest1X, crestY - 12f), end = Offset(crest2X, crestY - 12f), strokeWidth = 3f)

    // Amplitude marker at t = 3/8 (trough or crest)
    val ampX = startX + (endX - startX) * 0.125f
    drawLine(color = highlight, start = Offset(ampX, midY), end = Offset(ampX, crestY), strokeWidth = 3f)

    drawDiagramLabel(textMeasurer, "λ (Wavelength)", Offset((crest1X + crest2X) / 2f - 45f, 8f), labelStyle)
    drawDiagramLabel(textMeasurer, "A", Offset(ampX + 6f, (midY + crestY) / 2f - 8f), labelStyle)
    drawDiagramLabel(textMeasurer, "Equilibrium", Offset(endX - 90f, midY + 6f), labelStyle)
}
