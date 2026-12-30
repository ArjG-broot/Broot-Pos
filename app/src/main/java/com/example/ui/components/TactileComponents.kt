package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.NeutralPill
import com.example.ui.theme.SurfaceWhite

/**
 * Draws a crisp, zero-blur bottom-right offset shadow characteristic of tactile retail POS UI.
 */
fun Modifier.sharpOffsetShadow(
    cornerRadius: Dp = 16.dp,
    offsetX: Dp = 3.dp,
    offsetY: Dp = 3.dp,
    shadowColor: Color = InkPrimary,
): Modifier = drawBehind {
    drawRoundRect(
        color = shadowColor,
        topLeft = Offset(offsetX.toPx(), offsetY.toPx()),
        size = size,
        cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx()),
    )
}

/**
 * Non-interactive rounded container with sharp dark ink border and hard offset shadow.
 */
@Composable
fun TactileCard(
    modifier: Modifier = Modifier,
    containerColor: Color = SurfaceWhite,
    borderColor: Color = InkPrimary,
    shadowColor: Color = InkPrimary,
    cornerRadius: Dp = 16.dp,
    borderWidth: Dp = 1.8.dp,
    shadowOffset: Dp = 3.dp,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .padding(end = shadowOffset, bottom = shadowOffset)
            .sharpOffsetShadow(
                cornerRadius = cornerRadius,
                offsetX = shadowOffset,
                offsetY = shadowOffset,
                shadowColor = shadowColor,
            )
            .clip(shape)
            .background(containerColor, shape)
            .border(BorderStroke(borderWidth, borderColor), shape)
            .padding(contentPadding),
        content = content,
    )
}

/**
 * Playful 3D tactile button that physically presses into its sharp offset shadow on tap.
 */
@Composable
fun TactileButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = AmberPrimary,
    contentColor: Color = SurfaceWhite,
    borderColor: Color = InkPrimary,
    shadowColor: Color = InkPrimary,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    cornerRadius: Dp = 14.dp,
    shadowOffset: Dp = 3.dp,
    minHeight: Dp = 48.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    tag: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shift by animateDpAsState(
        targetValue = if (isPressed && enabled) shadowOffset else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "tactile_button_shift",
    )
    val shape: Shape = RoundedCornerShape(cornerRadius)
    val effectiveBg = if (enabled) containerColor else NeutralPill
    val effectiveFg = if (enabled) contentColor else InkSecondary
    val effectiveShadow = if (enabled) shadowColor else InkPrimary.copy(alpha = 0.25f)
    val effectiveBorder = if (enabled) borderColor else InkPrimary.copy(alpha = 0.35f)

    Box(
        modifier = modifier
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .padding(end = shadowOffset, bottom = shadowOffset)
            .sharpOffsetShadow(
                cornerRadius = cornerRadius,
                offsetX = shadowOffset,
                offsetY = shadowOffset,
                shadowColor = effectiveShadow,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = shift, y = shift)
                .heightIn(min = minHeight)
                .clip(shape)
                .background(effectiveBg, shape)
                .border(1.8.dp, effectiveBorder, shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = effectiveFg.copy(alpha = 0.2f)),
                    enabled = enabled,
                    onClick = onClick,
                )
                .padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = effectiveFg,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = effectiveFg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (trailingIcon != null) {
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = effectiveFg,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

/**
 * Tactile rounded icon button enforcing a 48.dp minimum touch target.
 */
@Composable
fun TactileIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = SurfaceWhite,
    iconTint: Color = InkPrimary,
    borderColor: Color = InkPrimary,
    shadowOffset: Dp = 2.5.dp,
    visualSize: Dp = 44.dp,
    iconSize: Dp = 20.dp,
    enabled: Boolean = true,
    cornerRadius: Dp = 12.dp,
    tag: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shift by animateDpAsState(
        targetValue = if (isPressed && enabled) shadowOffset else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "tactile_icon_shift",
    )
    val shape = RoundedCornerShape(cornerRadius)
    val bg = if (enabled) containerColor else NeutralPill
    val fg = if (enabled) iconTint else InkSecondary.copy(alpha = 0.55f)
    val shadowCol = if (enabled) InkPrimary else InkPrimary.copy(alpha = 0.2f)

    Box(
        modifier = modifier
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .padding(end = shadowOffset, bottom = shadowOffset)
                .sharpOffsetShadow(
                    cornerRadius = cornerRadius,
                    offsetX = shadowOffset,
                    offsetY = shadowOffset,
                    shadowColor = shadowCol,
                ),
        ) {
            Box(
                modifier = Modifier
                    .offset(x = shift, y = shift)
                    .size(visualSize)
                    .clip(shape)
                    .background(bg, shape)
                    .border(1.6.dp, if (enabled) borderColor else InkPrimary.copy(alpha = 0.3f), shape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = fg,
                    modifier = Modifier.size(iconSize),
                )
            }
        }
    }
}

/**
 * Tactile horizontal category chip with lime highlight and crisp offset shadow when selected.
 */
@Composable
fun TactileCategoryChip(
    label: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    tag: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shadowOffset = if (selected) 3.dp else 2.dp
    val shift by animateDpAsState(
        targetValue = if (isPressed) shadowOffset else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "chip_shift",
    )
    val bgColor = if (selected) LimeAccent else SurfaceWhite
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .padding(end = shadowOffset, bottom = shadowOffset)
            .sharpOffsetShadow(
                cornerRadius = 14.dp,
                offsetX = shadowOffset,
                offsetY = shadowOffset,
                shadowColor = if (selected) InkPrimary else InkPrimary.copy(alpha = 0.7f),
            ),
    ) {
        Row(
            modifier = Modifier
                .offset(x = shift, y = shift)
                .heightIn(min = 48.dp)
                .clip(shape)
                .background(bgColor, shape)
                .border(1.8.dp, InkPrimary, shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = InkPrimary.copy(alpha = 0.12f)),
                    onClick = onClick,
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = InkPrimary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                ),
                color = InkPrimary,
                maxLines = 1,
            )
            Spacer(Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (selected) InkPrimary else NeutralPill)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) LimeAccent else InkSecondary,
                )
            }
        }
    }
}

/**
 * Tactile pill badge used for order number, stock level, or cashier status.
 */
@Composable
fun TactileBadge(
    text: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    borderColor: Color = InkPrimary,
    showBorder: Boolean = true,
) {
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor, shape)
            .then(if (showBorder) Modifier.border(1.4.dp, borderColor, shape) else Modifier)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
