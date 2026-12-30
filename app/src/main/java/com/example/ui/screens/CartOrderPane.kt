package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CartItem
import com.example.model.DiscountType
import com.example.model.PosUiState
import com.example.model.formatMoney
import com.example.ui.components.ProductArtwork
import com.example.ui.components.TactileBadge
import com.example.ui.components.TactileButton
import com.example.ui.components.TactileIconButton
import com.example.ui.components.sharpOffsetShadow
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerSoft
import com.example.ui.theme.DividerGrey
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeDeep
import com.example.ui.theme.LimeSoft
import com.example.ui.theme.NeutralPill
import com.example.ui.theme.SurfaceWhite

@Composable
fun CartOrderPane(
    state: PosUiState,
    onIncrement: (String) -> Unit,
    onDecrement: (String) -> Unit,
    onRemove: (String) -> Unit,
    onClearCart: () -> Unit,
    onDiscountSelected: (DiscountType, Double) -> Unit,
    onCheckoutClick: () -> Unit,
    onCloseSheet: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceWhite),
    ) {
        // Order Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AmberSoft)
                    .border(1.6.dp, InkPrimary, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.ReceiptLong,
                    contentDescription = null,
                    tint = AmberPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.current_order),
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                    maxLines = 1,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    TactileBadge(
                        text = "#${state.currentOrderNumber}",
                        backgroundColor = NeutralPill,
                        contentColor = InkPrimary,
                        showBorder = false,
                    )
                    Text(
                        text = "${state.totalItemCount} ${if (state.totalItemCount == 1) "item" else "items"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkSecondary,
                    )
                }
            }

            // Clear Cart Button
            TactileIconButton(
                icon = Icons.Rounded.DeleteSweep,
                contentDescription = stringResource(R.string.clear_cart),
                onClick = onClearCart,
                enabled = state.cartItems.isNotEmpty(),
                containerColor = DangerSoft,
                iconTint = DangerRed,
                visualSize = 40.dp,
                tag = "clear_cart_button",
            )

            if (onCloseSheet != null) {
                TactileIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Close cart",
                    onClick = onCloseSheet,
                    containerColor = SurfaceWhite,
                    iconTint = InkPrimary,
                    visualSize = 40.dp,
                    tag = "close_cart_sheet_button",
                )
            }
        }

        HorizontalDivider(thickness = 1.6.dp, color = InkPrimary)

        // Cart Items List
        if (state.cartItems.isEmpty()) {
            EmptyCartState(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("cart_items_list"),
            ) {
                items(state.cartItems, key = { it.product.id }) { item ->
                    CartItemRow(
                        item = item,
                        onIncrement = { onIncrement(item.product.id) },
                        onDecrement = { onDecrement(item.product.id) },
                        onRemove = { onRemove(item.product.id) },
                    )
                }
            }
        }

        // Billing Summary Footer
        HorizontalDivider(thickness = 1.8.dp, color = InkPrimary)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceWhite)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            // Quick Discount Chips
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalOffer,
                    contentDescription = null,
                    tint = InkSecondary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.discount),
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary,
                )
                Spacer(Modifier.width(8.dp))
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    DiscountPresetChip(
                        label = "None",
                        selected = !state.discount.isActive,
                        onClick = { onDiscountSelected(DiscountType.PERCENT, 0.0) },
                        tag = "discount_none",
                    )
                    DiscountPresetChip(
                        label = "5%",
                        selected = state.discount.type == DiscountType.PERCENT && state.discount.value == 5.0,
                        onClick = { onDiscountSelected(DiscountType.PERCENT, 5.0) },
                        tag = "discount_5pct",
                    )
                    DiscountPresetChip(
                        label = "10%",
                        selected = state.discount.type == DiscountType.PERCENT && state.discount.value == 10.0,
                        onClick = { onDiscountSelected(DiscountType.PERCENT, 10.0) },
                        tag = "discount_10pct",
                    )
                    DiscountPresetChip(
                        label = "15%",
                        selected = state.discount.type == DiscountType.PERCENT && state.discount.value == 15.0,
                        onClick = { onDiscountSelected(DiscountType.PERCENT, 15.0) },
                        tag = "discount_15pct",
                    )
                    DiscountPresetChip(
                        label = "₹50",
                        selected = state.discount.type == DiscountType.FLAT && state.discount.value == 50.0,
                        onClick = { onDiscountSelected(DiscountType.FLAT, 50.0) },
                        tag = "discount_flat_50",
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            DashedRule()
            Spacer(Modifier.height(10.dp))

            SummaryLine(
                label = stringResource(R.string.subtotal),
                value = formatMoney(state.subtotal),
            )
            AnimatedVisibility(visible = state.discountAmount > 0.0) {
                Column {
                    Spacer(Modifier.height(4.dp))
                    SummaryLine(
                        label = "${stringResource(R.string.discount)} (${state.discount.label()})",
                        value = "-${formatMoney(state.discountAmount)}",
                        valueColor = LimeDeep,
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            SummaryLine(
                label = "${stringResource(R.string.gst_tax)} (${state.gstPercent.toInt()}%)",
                value = formatMoney(state.gstAmount),
            )

            Spacer(Modifier.height(12.dp))

            // Prominent Final Payable Box
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(LimeSoft)
                    .border(1.8.dp, InkPrimary, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.total_payable),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary,
                )
                Text(
                    text = formatMoney(state.totalPayable),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = InkPrimary,
                    modifier = Modifier.testTag("total_payable_amount"),
                )
            }

            Spacer(Modifier.height(12.dp))

            // Large Tactile Checkout Button
            TactileButton(
                text = if (state.cartItems.isEmpty()) {
                    stringResource(R.string.checkout_cta)
                } else {
                    "Checkout  •  ${formatMoney(state.totalPayable)}"
                },
                trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                onClick = onCheckoutClick,
                enabled = state.cartItems.isNotEmpty(),
                containerColor = AmberPrimary,
                contentColor = SurfaceWhite,
                cornerRadius = 16.dp,
                shadowOffset = 4.dp,
                minHeight = 56.dp,
                modifier = Modifier.fillMaxWidth(),
                tag = "checkout_button",
            )
        }
    }
}

@Composable
private fun CartItemRow(
    item: CartItem,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SurfaceWhite, shape)
            .border(1.5.dp, InkPrimary.copy(alpha = 0.22f), shape)
            .padding(10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.2.dp, DividerGrey, RoundedCornerShape(10.dp)),
            ) {
                ProductArtwork(
                    art = item.product.art,
                    contentDescription = item.product.name,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Spacer(Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.product.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${formatMoney(item.product.price)} / ${item.product.unitLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.width(6.dp))

            Text(
                text = formatMoney(item.lineTotal),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = InkPrimary,
                maxLines = 1,
            )
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Quantity Stepper keeping 48.dp minimum touch target on interactive controls
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onDecrement,
                    modifier = Modifier.testTag("qty_minus_${item.product.id}"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(NeutralPill)
                            .border(1.4.dp, InkPrimary, RoundedCornerShape(9.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "Decrease quantity of ${item.product.name}",
                            tint = InkPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                Text(
                    text = item.quantity.toString(),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .width(30.dp)
                        .testTag("qty_value_${item.product.id}"),
                )

                IconButton(
                    onClick = onIncrement,
                    modifier = Modifier.testTag("qty_plus_${item.product.id}"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(LimeAccent)
                            .border(1.4.dp, InkPrimary, RoundedCornerShape(9.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Increase quantity of ${item.product.name}",
                            tint = InkPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            IconButton(
                onClick = onRemove,
                modifier = Modifier.testTag("remove_item_${item.product.id}"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Remove ${item.product.name}",
                    tint = DangerRed,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun DiscountPresetChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .testTag(tag)
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(if (selected) LimeAccent else NeutralPill, shape)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) InkPrimary else DividerGrey,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            ),
            color = InkPrimary,
            maxLines = 1,
        )
    }
}

@Composable
private fun SummaryLine(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = InkPrimary,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = valueColor,
            maxLines = 1,
        )
    }
}

@Composable
private fun DashedRule() {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(2.dp),
    ) {
        drawLine(
            color = DividerGrey,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = 3f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
        )
    }
}

@Composable
private fun EmptyCartState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .padding(end = 3.dp, bottom = 3.dp)
                .sharpOffsetShadow(cornerRadius = 20.dp, offsetX = 3.dp, offsetY = 3.dp)
                .size(72.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(AmberSoft)
                .border(1.8.dp, InkPrimary, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.ShoppingCart,
                contentDescription = null,
                tint = AmberPrimary,
                modifier = Modifier.size(34.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.empty_cart_title),
            style = MaterialTheme.typography.titleLarge,
            color = InkPrimary,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.empty_cart_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Floating bottom cart summary bar for portrait tablets and mobile screens.
 */
@Composable
fun FloatingCartBar(
    itemCount: Int,
    totalPayable: Double,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("floating_cart_bar")
            .padding(end = 4.dp, bottom = 4.dp)
            .sharpOffsetShadow(cornerRadius = 18.dp, offsetX = 4.dp, offsetY = 4.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .clip(shape)
                .background(AmberPrimary, shape)
                .border(2.dp, InkPrimary, shape)
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(LimeAccent)
                    .border(1.6.dp, InkPrimary, RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = itemCount.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    color = InkPrimary,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.view_cart),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = SurfaceWhite,
                )
                Text(
                    text = "$itemCount ${if (itemCount == 1) "item" else "items"} ready",
                    style = MaterialTheme.typography.bodySmall,
                    color = SurfaceWhite.copy(alpha = 0.88f),
                )
            }
            Text(
                text = formatMoney(totalPayable),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = SurfaceWhite,
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = SurfaceWhite,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
