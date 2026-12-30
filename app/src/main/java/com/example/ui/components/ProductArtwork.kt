package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.model.IllustrationKind
import com.example.model.ProductArt
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CardImageWell
import com.example.ui.theme.HoneyAccent
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.MintAccent
import com.example.ui.theme.SoapTealAccent
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TintHoney
import com.example.ui.theme.TintMint
import com.example.ui.theme.TintSky
import com.example.ui.theme.TintSoapTeal
import com.example.ui.theme.TintWheat
import com.example.ui.theme.WheatAccent

@Composable
fun ProductArtwork(
    art: ProductArt,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    when (art) {
        is ProductArt.PhotoRes -> {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(art.resId)
            } else {
                null
            }
            Box(modifier = modifier.background(CardImageWell)) {
                AsyncImage(
                    model = art.resId,
                    contentDescription = contentDescription,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        is ProductArt.VectorPack -> {
            IllustratedProductPack(
                kind = art.kind,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun IllustratedProductPack(
    kind: IllustrationKind,
    modifier: Modifier = Modifier,
) {
    val bgTint = when (kind) {
        IllustrationKind.HAND_WASH -> TintSoapTeal
        IllustrationKind.TOOTHPASTE -> TintSky
        IllustrationKind.SHAMPOO -> TintMint
        IllustrationKind.HONEY_JAR -> TintHoney
        IllustrationKind.WHEAT_BREAD -> AmberSoft
        IllustrationKind.EGGS_CARTON -> TintWheat.copy(alpha = 0.45f)
    }

    Canvas(modifier = modifier.background(bgTint)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val stroke = Stroke(width = (w.coerceAtMost(h) * 0.032f).coerceAtLeast(2.2f), cap = StrokeCap.Round)

        // Subtle studio shadow ellipse
        drawOval(
            color = InkPrimary.copy(alpha = 0.10f),
            topLeft = Offset(cx - w * 0.24f, h * 0.78f),
            size = Size(w * 0.48f, h * 0.10f),
        )

        when (kind) {
            IllustrationKind.HAND_WASH -> {
                val bw = w * 0.34f
                val bh = h * 0.46f
                val bx = cx - bw / 2f
                val by = cy - bh * 0.36f
                // Pump neck & nozzle
                drawRoundRect(
                    color = InkPrimary,
                    topLeft = Offset(cx - bw * 0.16f, by - h * 0.12f),
                    size = Size(bw * 0.32f, h * 0.13f),
                    cornerRadius = CornerRadius(4f, 4f),
                )
                drawRoundRect(
                    color = SurfaceWhite,
                    topLeft = Offset(cx - bw * 0.34f, by - h * 0.17f),
                    size = Size(bw * 0.76f, h * 0.065f),
                    cornerRadius = CornerRadius(12f, 12f),
                )
                drawRoundRect(
                    color = InkPrimary,
                    topLeft = Offset(cx - bw * 0.34f, by - h * 0.17f),
                    size = Size(bw * 0.76f, h * 0.065f),
                    cornerRadius = CornerRadius(12f, 12f),
                    style = stroke,
                )
                // Bottle body
                drawRoundRect(
                    color = SoapTealAccent,
                    topLeft = Offset(bx, by),
                    size = Size(bw, bh),
                    cornerRadius = CornerRadius(bw * 0.30f, bw * 0.30f),
                )
                drawRoundRect(
                    color = InkPrimary,
                    topLeft = Offset(bx, by),
                    size = Size(bw, bh),
                    cornerRadius = CornerRadius(bw * 0.30f, bw * 0.30f),
                    style = stroke,
                )
                // Clean label
                drawRoundRect(
                    color = SurfaceWhite,
                    topLeft = Offset(bx + bw * 0.12f, by + bh * 0.28f),
                    size = Size(bw * 0.76f, bh * 0.44f),
                    cornerRadius = CornerRadius(8f, 8f),
                )
                drawCircle(
                    color = LimeAccent,
                    radius = bw * 0.15f,
                    center = Offset(cx, by + bh * 0.47f),
                )
                drawRect(
                    color = InkPrimary,
                    topLeft = Offset(bx + bw * 0.24f, by + bh * 0.62f),
                    size = Size(bw * 0.52f, bh * 0.05f),
                )
            }

            IllustrationKind.TOOTHPASTE -> {
                val tw = w * 0.56f
                val th = h * 0.28f
                val tx = cx - tw * 0.42f
                val ty = cy - th / 2f
                // Cap on right
                drawRoundRect(
                    color = SurfaceWhite,
                    topLeft = Offset(tx + tw * 0.80f, cy - th * 0.28f),
                    size = Size(tw * 0.16f, th * 0.56f),
                    cornerRadius = CornerRadius(8f, 8f),
                )
                drawRoundRect(
                    color = InkPrimary,
                    topLeft = Offset(tx + tw * 0.80f, cy - th * 0.28f),
                    size = Size(tw * 0.16f, th * 0.56f),
                    cornerRadius = CornerRadius(8f, 8f),
                    style = stroke,
                )
                // Tube polygon
                val tubePath = Path().apply {
                    moveTo(tx, ty)
                    lineTo(tx + tw * 0.82f, ty + th * 0.20f)
                    lineTo(tx + tw * 0.82f, ty + th * 0.80f)
                    lineTo(tx, ty + th)
                    close()
                }
                drawPath(tubePath, color = SurfaceWhite)
                // Mint stripe
                val stripePath = Path().apply {
                    moveTo(tx + tw * 0.18f, ty + th * 0.05f)
                    lineTo(tx + tw * 0.68f, ty + th * 0.17f)
                    lineTo(tx + tw * 0.68f, ty + th * 0.62f)
                    lineTo(tx + tw * 0.18f, ty + th * 0.62f)
                    close()
                }
                drawPath(stripePath, color = MintAccent)
                // Lime accent band
                drawLine(
                    color = LimeAccent,
                    start = Offset(tx + tw * 0.14f, ty + th * 0.72f),
                    end = Offset(tx + tw * 0.72f, ty + th * 0.72f),
                    strokeWidth = th * 0.14f,
                    cap = StrokeCap.Round,
                )
                drawPath(tubePath, color = InkPrimary, style = stroke)
                // Crimp end
                drawLine(
                    color = InkPrimary,
                    start = Offset(tx + tw * 0.06f, ty + th * 0.12f),
                    end = Offset(tx + tw * 0.06f, ty + th * 0.88f),
                    strokeWidth = 3f,
                )
            }

            IllustrationKind.SHAMPOO -> {
                val bw = w * 0.30f
                val bh = h * 0.56f
                val bx = cx - bw / 2f
                val by = cy - bh * 0.42f
                // Flip cap
                drawRoundRect(
                    color = LimeAccent,
                    topLeft = Offset(cx - bw * 0.26f, by - h * 0.10f),
                    size = Size(bw * 0.52f, h * 0.11f),
                    cornerRadius = CornerRadius(8f, 8f),
                )
                drawRoundRect(
                    color = InkPrimary,
                    topLeft = Offset(cx - bw * 0.26f, by - h * 0.10f),
                    size = Size(bw * 0.52f, h * 0.11f),
                    cornerRadius = CornerRadius(8f, 8f),
                    style = stroke,
                )
                // Tall rounded bottle
                drawRoundRect(
                    color = SurfaceWhite,
                    topLeft = Offset(bx, by),
                    size = Size(bw, bh),
                    cornerRadius = CornerRadius(bw * 0.36f, bw * 0.36f),
                )
                drawRoundRect(
                    color = MintAccent,
                    topLeft = Offset(bx + bw * 0.10f, by + bh * 0.22f),
                    size = Size(bw * 0.80f, bh * 0.56f),
                    cornerRadius = CornerRadius(12f, 12f),
                )
                // Leaf motif
                drawOval(
                    color = LimeAccent,
                    topLeft = Offset(cx - bw * 0.16f, by + bh * 0.34f),
                    size = Size(bw * 0.32f, bh * 0.22f),
                )
                drawRoundRect(
                    color = InkPrimary,
                    topLeft = Offset(bx, by),
                    size = Size(bw, bh),
                    cornerRadius = CornerRadius(bw * 0.36f, bw * 0.36f),
                    style = stroke,
                )
            }

            IllustrationKind.HONEY_JAR -> {
                val jw = w * 0.38f
                val jh = h * 0.44f
                val jx = cx - jw / 2f
                val jy = cy - jh * 0.36f
                // Lid
                drawRoundRect(
                    color = AmberPrimary,
                    topLeft = Offset(cx - jw * 0.38f, jy - h * 0.10f),
                    size = Size(jw * 0.76f, h * 0.12f),
                    cornerRadius = CornerRadius(10f, 10f),
                )
                drawRoundRect(
                    color = InkPrimary,
                    topLeft = Offset(cx - jw * 0.38f, jy - h * 0.10f),
                    size = Size(jw * 0.76f, h * 0.12f),
                    cornerRadius = CornerRadius(10f, 10f),
                    style = stroke,
                )
                // Glass jar body filled with golden honey
                drawRoundRect(
                    color = AmberGold,
                    topLeft = Offset(jx, jy),
                    size = Size(jw, jh),
                    cornerRadius = CornerRadius(jw * 0.34f, jw * 0.34f),
                )
                drawRoundRect(
                    color = HoneyAccent.copy(alpha = 0.45f),
                    topLeft = Offset(jx + jw * 0.08f, jy + jh * 0.08f),
                    size = Size(jw * 0.16f, jh * 0.76f),
                    cornerRadius = CornerRadius(10f, 10f),
                )
                // Paper label
                drawRoundRect(
                    color = SurfaceWhite,
                    topLeft = Offset(jx + jw * 0.10f, jy + jh * 0.32f),
                    size = Size(jw * 0.80f, jh * 0.36f),
                    cornerRadius = CornerRadius(8f, 8f),
                )
                drawRoundRect(
                    color = InkPrimary,
                    topLeft = Offset(jx + jw * 0.10f, jy + jh * 0.32f),
                    size = Size(jw * 0.80f, jh * 0.36f),
                    cornerRadius = CornerRadius(8f, 8f),
                    style = Stroke(width = stroke.width * 0.7f),
                )
                // Hex honey mark
                drawCircle(
                    color = AmberPrimary,
                    radius = jw * 0.10f,
                    center = Offset(cx, jy + jh * 0.50f),
                )
                drawRoundRect(
                    color = InkPrimary,
                    topLeft = Offset(jx, jy),
                    size = Size(jw, jh),
                    cornerRadius = CornerRadius(jw * 0.34f, jw * 0.34f),
                    style = stroke,
                )
            }

            IllustrationKind.WHEAT_BREAD -> {
                val lw = w * 0.54f
                val lh = h * 0.42f
                val lx = cx - lw / 2f
                val ly = cy - lh * 0.36f
                // Crust base
                drawRoundRect(
                    color = WheatAccent,
                    topLeft = Offset(lx, ly + lh * 0.25f),
                    size = Size(lw, lh * 0.75f),
                    cornerRadius = CornerRadius(24f, 24f),
                )
                // Crown top
                drawOval(
                    color = AmberGold,
                    topLeft = Offset(lx - lw * 0.04f, ly),
                    size = Size(lw * 1.08f, lh * 0.62f),
                )
                // Front slice highlight
                drawRoundRect(
                    color = Color(0xFFFFF4DC),
                    topLeft = Offset(lx + lw * 0.10f, ly + lh * 0.28f),
                    size = Size(lw * 0.80f, lh * 0.64f),
                    cornerRadius = CornerRadius(18f, 18f),
                )
                // Paper band
                drawRoundRect(
                    color = LimeAccent,
                    topLeft = Offset(lx + lw * 0.22f, ly + lh * 0.18f),
                    size = Size(lw * 0.56f, lh * 0.82f),
                    cornerRadius = CornerRadius(6f, 6f),
                )
                drawRoundRect(
                    color = InkPrimary,
                    topLeft = Offset(lx + lw * 0.22f, ly + lh * 0.18f),
                    size = Size(lw * 0.56f, lh * 0.82f),
                    cornerRadius = CornerRadius(6f, 6f),
                    style = Stroke(width = stroke.width * 0.8f),
                )
                drawRoundRect(
                    color = InkPrimary,
                    topLeft = Offset(lx, ly + lh * 0.12f),
                    size = Size(lw, lh * 0.88f),
                    cornerRadius = CornerRadius(28f, 28f),
                    style = stroke,
                )
            }

            IllustrationKind.EGGS_CARTON -> {
                val cw = w * 0.58f
                val ch = h * 0.36f
                val cxStart = cx - cw / 2f
                val cyStart = cy - ch * 0.22f
                // Three farm eggs peeking out
                val eggPositions = listOf(-0.24f, 0f, 0.24f)
                eggPositions.forEach { dx ->
                    drawOval(
                        color = SurfaceWhite,
                        topLeft = Offset(cx + cw * dx - cw * 0.13f, cyStart - ch * 0.42f),
                        size = Size(cw * 0.26f, ch * 0.78f),
                    )
                    drawOval(
                        color = InkPrimary,
                        topLeft = Offset(cx + cw * dx - cw * 0.13f, cyStart - ch * 0.42f),
                        size = Size(cw * 0.26f, ch * 0.78f),
                        style = stroke,
                    )
                }
                // Kraft carton tray
                drawRoundRect(
                    color = AmberGold.copy(alpha = 0.75f),
                    topLeft = Offset(cxStart, cyStart),
                    size = Size(cw, ch * 0.78f),
                    cornerRadius = CornerRadius(14f, 14f),
                )
                drawRoundRect(
                    color = InkPrimary,
                    topLeft = Offset(cxStart, cyStart),
                    size = Size(cw, ch * 0.78f),
                    cornerRadius = CornerRadius(14f, 14f),
                    style = stroke,
                )
                // Lime label sticker
                drawRoundRect(
                    color = LimeAccent,
                    topLeft = Offset(cx - cw * 0.18f, cyStart + ch * 0.18f),
                    size = Size(cw * 0.36f, ch * 0.40f),
                    cornerRadius = CornerRadius(6f, 6f),
                )
            }
        }
    }
}
