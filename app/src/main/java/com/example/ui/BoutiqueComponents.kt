package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentGold
import com.example.ui.theme.BorderLight
import com.example.ui.theme.CreamBg
import com.example.ui.theme.PrimaryForest

/**
 * Signature Element: Subtly used thin gold-green divider line motif
 * inspired by traditional handloom saree borders (Zari work).
 */
@Composable
fun HeritageDivider(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
    ) {
        val width = size.width
        val centerY = size.height / 2

        // Main gold metallic thread line
        drawLine(
            color = AccentGold,
            start = Offset(0f, centerY),
            end = Offset(width, centerY),
            strokeWidth = 2.5f
        )

        // Alternate small embellishments along the border like zari embroidery
        val spacing = 16.dp.toPx()
        var currentX = 8.dp.toPx()
        var toggle = false

        while (currentX < width) {
            if (toggle) {
                // Traditional small green diamond bead
                val path = Path().apply {
                    moveTo(currentX, centerY - 3.5f)
                    lineTo(currentX + 3.5f, centerY)
                    lineTo(currentX, centerY + 3.5f)
                    lineTo(currentX - 3.5f, centerY)
                    close()
                }
                drawPath(path, color = PrimaryForest)
            } else {
                // Traditional tiny gold thread dot
                drawCircle(
                    color = AccentGold,
                    radius = 2.5f,
                    center = Offset(currentX, centerY)
                )
            }
            currentX += spacing
            toggle = !toggle
        }
    }
}

/**
 * Custom-drawn high-end illustrations for products to replace
 * missing image generation capabilities with rich boutique-level artwork.
 */
@Composable
fun ProductArtPlaceholder(
    productId: String,
    category: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(CreamBg)
            .border(1.dp, BorderLight)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. Draw elegant background weave texture (very faint grid lines)
            val gridSpacing = 20f
            var x = 0f
            while (x < w) {
                drawLine(
                    color = Color(0x061F3D2B),
                    start = Offset(x, 0f),
                    end = Offset(x, h),
                    strokeWidth = 1f
                )
                x += gridSpacing
            }
            var y = 0f
            while (y < h) {
                drawLine(
                    color = Color(0x061F3D2B),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1f
                )
                y += gridSpacing
            }

            // 2. Render stylized ethnic fashion illustrations on Canvas
            if (category == "Sarees") {
                // DRAW AN ELEGANT DRAPED SAREE WAVE PATH (TIMELess DRAPES)
                // A central gradient drape flowing gracefully from shoulder
                val drapePath = Path().apply {
                    moveTo(w * 0.2f, 0f)
                    // Flowing folds
                    cubicTo(
                        w * 0.4f, h * 0.3f,
                        w * 0.1f, h * 0.7f,
                        w * 0.5f, h
                    )
                    lineTo(w * 0.85f, h)
                    cubicTo(
                        w * 0.5f, h * 0.7f,
                        w * 0.7f, h * 0.3f,
                        w * 0.5f, 0f
                    )
                    close()
                }

                // Draw solid drape backing with gentle color gradient
                drawPath(
                    path = drapePath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.85f),
                            accentColor.copy(alpha = 0.65f)
                        )
                    )
                )

                // Draw secondary gold-accented pleated folds
                val fold1 = Path().apply {
                    moveTo(w * 0.5f, 0f)
                    quadraticBezierTo(w * 0.45f, h * 0.4f, w * 0.65f, h)
                }
                drawPath(fold1, color = AccentGold, style = Stroke(width = 3f))

                val fold2 = Path().apply {
                    moveTo(w * 0.35f, 0f)
                    quadraticBezierTo(w * 0.3f, h * 0.5f, w * 0.55f, h)
                }
                drawPath(fold2, color = AccentGold, style = Stroke(width = 1.5f))

                // Draw traditional gold border pallu pattern along the main curve
                val borderPath = Path().apply {
                    moveTo(w * 0.2f, 0f)
                    cubicTo(
                        w * 0.4f, h * 0.3f,
                        w * 0.1f, h * 0.7f,
                        w * 0.5f, h
                    )
                }
                drawPath(
                    path = borderPath,
                    color = AccentGold,
                    style = Stroke(width = 7f)
                )

                // Finer contrast border
                drawPath(
                    path = borderPath,
                    color = PrimaryForest,
                    style = Stroke(width = 2f)
                )

                // Decorative golden motifs in negative space
                drawCircle(
                    color = AccentGold.copy(alpha = 0.4f),
                    radius = 8f,
                    center = Offset(w * 0.75f, h * 0.25f)
                )
                drawCircle(
                    color = AccentGold.copy(alpha = 0.4f),
                    radius = 5f,
                    center = Offset(w * 0.25f, h * 0.8f)
                )

            } else {
                // DRAW AN ELEGANT SAGE / TERRACOTTA KURTI SILHOUETTE
                // Hanger outline
                val hanger = Path().apply {
                    moveTo(w * 0.5f, h * 0.12f)
                    quadraticBezierTo(w * 0.5f, h * 0.05f, w * 0.45f, h * 0.08f)
                    moveTo(w * 0.5f, h * 0.12f)
                    lineTo(w * 0.3f, h * 0.18f)
                    lineTo(w * 0.7f, h * 0.18f)
                    close()
                }
                drawPath(hanger, color = AccentGold, style = Stroke(width = 3f))

                // Kurta silhouette: Collar/Neckline yoke and body drapes
                val kurtiBody = Path().apply {
                    moveTo(w * 0.35f, h * 0.18f) // Left shoulder
                    lineTo(w * 0.65f, h * 0.18f) // Right shoulder
                    lineTo(w * 0.68f, h * 0.45f) // Right sleeve cuff
                    lineTo(w * 0.60f, h * 0.45f) // Right armpit
                    lineTo(w * 0.64f, h * 0.95f) // Right hemline
                    lineTo(w * 0.36f, h * 0.95f) // Left hemline
                    lineTo(w * 0.40f, h * 0.45f) // Left armpit
                    lineTo(w * 0.32f, h * 0.45f) // Left sleeve cuff
                    close()
                }

                drawPath(
                    path = kurtiBody,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.9f),
                            accentColor.copy(alpha = 0.7f)
                        )
                    )
                )

                // Elegant hand-embroidered neck yoke (Split V neckline)
                val yoke = Path().apply {
                    moveTo(w * 0.46f, h * 0.18f)
                    lineTo(w * 0.50f, h * 0.32f)
                    lineTo(w * 0.54f, h * 0.18f)
                }
                drawPath(yoke, color = AccentGold, style = Stroke(width = 4f))

                // Detail hand embroidery dots around the neckline
                drawCircle(color = AccentGold, radius = 4f, center = Offset(w * 0.50f, h * 0.36f))
                drawCircle(color = AccentGold, radius = 3f, center = Offset(w * 0.47f, h * 0.30f))
                drawCircle(color = AccentGold, radius = 3f, center = Offset(w * 0.53f, h * 0.30f))

                // Subtle block print floral patterns on the kurti fabric
                val centerOffset = Offset(w * 0.5f, h * 0.6f)
                drawCircle(color = AccentGold.copy(alpha = 0.3f), radius = 12f, center = centerOffset)
                for (angle in 0 until 360 step 60) {
                    val rad = Math.toRadians(angle.toDouble())
                    val petalX = centerOffset.x + (18 * Math.cos(rad)).toFloat()
                    val petalY = centerOffset.y + (18 * Math.sin(rad)).toFloat()
                    drawCircle(color = AccentGold.copy(alpha = 0.3f), radius = 5f, center = Offset(petalX, petalY))
                }
            }
        }
    }
}

/**
 * Shree Collection Custom Brand Logo Component.
 * Faithfully reproduces the user's provided logo with high fidelity:
 * - A golden-yellow circular background
 * - A colorful multi-layered transparent lotus flower
 * - Auspicious double saffron orange vertical bars: || श्री ||
 * - Bold black Devanagari script for "श्री"
 * - Spaced out "C O L L E C T I O N" lettering with small colored dots at the base.
 */
@Composable
fun ShreeCollectionLogo(
    modifier: Modifier = Modifier,
    isCompact: Boolean = false
) {
    val outerSize = if (isCompact) 60.dp else 160.dp
    val yellowBg = Color(0xFFFFEB3B) // Bright vibrant yellow from logo

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(outerSize)
                .clip(CircleShape)
                .background(yellowBg)
                .border(2.dp, Color(0xFFC5A059), CircleShape) // Fine gold rim
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // 1. Draw the colorful overlapping semi-transparent lotus petals at the top
                // Petal center is around (w * 0.5f, h * 0.35f)
                val centerX = w * 0.5f
                val lotusY = if (isCompact) h * 0.28f else h * 0.32f
                val petalWidth = if (isCompact) 7f else 18f
                val petalHeight = if (isCompact) 14f else 36f

                // Overlapping translucent colors: Yellow, Orange, Red, Purple, Blue
                val petalColors = listOf(
                    Color(0xCCFFEB3B), // Yellow
                    Color(0xCCFF9800), // Orange
                    Color(0xCCE91E63), // Red
                    Color(0xCC9C27B0), // Purple
                    Color(0xCC2196F3)  // Blue
                )

                // Draw five petals angled symmetrically
                val angles = listOf(-40f, -20f, 0f, 20f, 40f)
                angles.forEachIndexed { index, angle ->
                    rotate(
                        degrees = angle,
                        pivot = Offset(centerX, lotusY)
                    ) {
                        val path = Path().apply {
                            moveTo(centerX, lotusY - petalHeight)
                            cubicTo(
                                centerX - petalWidth, lotusY - petalHeight * 0.5f,
                                centerX - petalWidth, lotusY,
                                centerX, lotusY
                            )
                            cubicTo(
                                centerX + petalWidth, lotusY,
                                centerX + petalWidth, lotusY - petalHeight * 0.5f,
                                centerX, lotusY - petalHeight
                            )
                            close()
                        }
                        drawPath(path, color = petalColors[index])
                    }
                }

                // 2. Draw Auspicious double saffron orange vertical bars on either side of center
                // Left double bars
                val leftX1 = if (isCompact) w * 0.22f else w * 0.25f
                val leftX2 = if (isCompact) w * 0.29f else w * 0.32f
                // Right double bars
                val rightX1 = if (isCompact) w * 0.71f else w * 0.68f
                val rightX2 = if (isCompact) w * 0.78f else w * 0.75f

                val barTop = if (isCompact) h * 0.42f else h * 0.45f
                val barBottom = if (isCompact) h * 0.72f else h * 0.75f
                val barWidth = if (isCompact) 2.5f else 7f
                val barColor = Color(0xFFFF5722) // Saffron orange

                // Left bars
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(leftX1 - barWidth/2, barTop),
                    size = androidx.compose.ui.geometry.Size(barWidth, barBottom - barTop),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth/2, barWidth/2)
                )
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(leftX2 - barWidth/2, barTop),
                    size = androidx.compose.ui.geometry.Size(barWidth, barBottom - barTop),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth/2, barWidth/2)
                )

                // Right bars
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(rightX1 - barWidth/2, barTop),
                    size = androidx.compose.ui.geometry.Size(barWidth, barBottom - barTop),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth/2, barWidth/2)
                )
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(rightX2 - barWidth/2, barTop),
                    size = androidx.compose.ui.geometry.Size(barWidth, barBottom - barTop),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth/2, barWidth/2)
                )
            }

            // 3. Render Devanagari text "श्री" precisely in the center
            val shreeFontSize = if (isCompact) 18.sp else 46.sp
            val shreeTopPadding = if (isCompact) 12.dp else 24.dp
            Text(
                text = "श्री",
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                fontSize = shreeFontSize,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(top = shreeTopPadding)
                    .align(Alignment.Center)
            )
        }

        if (!isCompact) {
            Spacer(modifier = Modifier.height(10.dp))
            
            // "C O L L E C T I O N" Lettering
            Text(
                text = "C O L L E C T I O N",
                color = Color(0xFF1F3D2B), // Forest Green/Charcoal
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 4.sp,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Five small color dots at the base: Yellow, Orange, Red, Purple, Blue
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                val dotColors = listOf(
                    Color(0xFFFFEB3B), // Yellow
                    Color(0xFFFF9800), // Orange
                    Color(0xFFE91E63), // Red
                    Color(0xCC9C27B0), // Purple
                    Color(0xCC2196F3)  // Blue
                )
                dotColors.forEachIndexed { idx, color ->
                    Canvas(modifier = Modifier.size(10.dp)) {
                        drawCircle(color = color, radius = 4f)
                    }
                    if (idx < dotColors.size - 1) {
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                }
            }
        }
    }
}
