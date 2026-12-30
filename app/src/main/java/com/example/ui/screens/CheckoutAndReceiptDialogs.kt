package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.CompletedOrder
import com.example.model.PaymentMethod
import com.example.model.PosUiState
import com.example.model.formatMoney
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
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.SurfaceWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

@Composable
fun CheckoutDialog(
    state: PosUiState,
    onSelectMethod: (PaymentMethod) -> Unit,
    onCashInputChange: (String) -> Unit,
    onQuickCashSelect: (Double) -> Unit,
    onConfirmPayment: () -> Unit,
    onDismiss: () -> Unit,
) {
    val canConfirm = when (state.selectedPaymentMethod) {
        PaymentMethod.CASH -> state.isCashSufficient
        PaymentMethod.UPI, PaymentMethod.CARD -> state.cartItems.isNotEmpty()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        val shape = RoundedCornerShape(22.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .widthIn(max = 520.dp)
                .padding(end = 5.dp, bottom = 5.dp)
                .sharpOffsetShadow(cornerRadius = 22.dp, offsetX = 5.dp, offsetY = 5.dp)
                .clip(shape)
                .background(SurfaceWhite, shape)
                .border(2.dp, InkPrimary, shape),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = "Checkout",
                            style = MaterialTheme.typography.headlineMedium,
                            color = InkPrimary,
                        )
                        Text(
                            text = "Order #${state.currentOrderNumber}  •  ${state.totalItemCount} items",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                        )
                    }
                    TactileIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = "Close checkout",
                        onClick = onDismiss,
                        visualSize = 40.dp,
                        tag = "close_checkout_button",
                    )
                }

                Spacer(Modifier.height(16.dp))

                // Final Payable Amount Banner
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(AmberSoft)
                        .border(1.8.dp, InkPrimary, RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.total_payable),
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary,
                        )
                        Text(
                            text = "Incl. ${state.gstPercent.toInt()}% GST",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                        )
                    }
                    Text(
                        text = formatMoney(state.totalPayable),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = InkPrimary,
                        modifier = Modifier.testTag("checkout_final_amount"),
                    )
                }

                Spacer(Modifier.height(18.dp))

                // Payment Methods
                Text(
                    text = "Select Payment Method",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary,
                )
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PaymentMethodTile(
                        label = stringResource(R.string.payment_cash),
                        icon = Icons.Rounded.Payments,
                        selected = state.selectedPaymentMethod == PaymentMethod.CASH,
                        onClick = { onSelectMethod(PaymentMethod.CASH) },
                        modifier = Modifier.weight(1f),
                        tag = "payment_method_cash",
                    )
                    PaymentMethodTile(
                        label = stringResource(R.string.payment_upi),
                        icon = Icons.Rounded.QrCode2,
                        selected = state.selectedPaymentMethod == PaymentMethod.UPI,
                        onClick = { onSelectMethod(PaymentMethod.UPI) },
                        modifier = Modifier.weight(1f),
                        tag = "payment_method_upi",
                    )
                    PaymentMethodTile(
                        label = stringResource(R.string.payment_card),
                        icon = Icons.Rounded.CreditCard,
                        selected = state.selectedPaymentMethod == PaymentMethod.CARD,
                        onClick = { onSelectMethod(PaymentMethod.CARD) },
                        modifier = Modifier.weight(1f),
                        tag = "payment_method_card",
                    )
                }

                Spacer(Modifier.height(18.dp))

                // Method-specific details
                when (state.selectedPaymentMethod) {
                    PaymentMethod.CASH -> CashPaymentSection(
                        state = state,
                        onCashInputChange = onCashInputChange,
                        onQuickCashSelect = onQuickCashSelect,
                    )
                    PaymentMethod.UPI -> UpiPaymentSection(totalPayable = state.totalPayable)
                    PaymentMethod.CARD -> CardPaymentSection(totalPayable = state.totalPayable)
                }

                Spacer(Modifier.height(20.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    TactileButton(
                        text = "Cancel",
                        onClick = onDismiss,
                        containerColor = SurfaceWhite,
                        contentColor = InkPrimary,
                        minHeight = 52.dp,
                        modifier = Modifier.weight(0.38f),
                        tag = "cancel_checkout_button",
                    )
                    TactileButton(
                        text = stringResource(R.string.confirm_payment),
                        leadingIcon = Icons.Rounded.CheckCircle,
                        onClick = onConfirmPayment,
                        enabled = canConfirm,
                        containerColor = AmberPrimary,
                        contentColor = SurfaceWhite,
                        shadowOffset = 4.dp,
                        minHeight = 52.dp,
                        modifier = Modifier.weight(0.62f),
                        tag = "confirm_payment_button",
                    )
                }
            }
        }
    }
}

@Composable
private fun PaymentMethodTile(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String,
) {
    val shape = RoundedCornerShape(14.dp)
    val shadowOffset = if (selected) 3.dp else 1.5.dp
    Box(
        modifier = modifier
            .testTag(tag)
            .padding(end = shadowOffset, bottom = shadowOffset)
            .sharpOffsetShadow(
                cornerRadius = 14.dp,
                offsetX = shadowOffset,
                offsetY = shadowOffset,
                shadowColor = if (selected) InkPrimary else InkPrimary.copy(alpha = 0.35f),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 76.dp)
                .clip(shape)
                .background(if (selected) LimeAccent else SurfaceWhite, shape)
                .border(1.8.dp, InkPrimary, shape)
                .clickable(onClick = onClick)
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = InkPrimary,
                modifier = Modifier.size(26.dp),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                ),
                color = InkPrimary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun CashPaymentSection(
    state: PosUiState,
    onCashInputChange: (String) -> Unit,
    onQuickCashSelect: (Double) -> Unit,
) {
    val roundedTotal = ceil(state.totalPayable)
    val presetAmounts = remember(state.totalPayable) {
        val bases = listOf(100.0, 200.0, 500.0, 1000.0, 2000.0)
        val filtered = bases.filter { it >= roundedTotal }.take(3)
        val nextHundred = (ceil(roundedTotal / 100.0) * 100.0).takeIf { it > roundedTotal }
        buildList {
            if (nextHundred != null && nextHundred !in filtered) add(nextHundred)
            addAll(filtered)
        }.distinct().take(4)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.amount_received),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = InkPrimary,
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = state.cashReceivedInput,
            onValueChange = onCashInputChange,
            prefix = {
                Text(
                    text = "₹ ",
                    style = MaterialTheme.typography.headlineSmall,
                    color = InkPrimary,
                )
            },
            placeholder = { Text("0.00") },
            singleLine = true,
            textStyle = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = InkPrimary,
                unfocusedBorderColor = InkPrimary,
                focusedContainerColor = SurfaceWhite,
                unfocusedContainerColor = SurfaceWhite,
                cursorColor = AmberPrimary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cash_received_input"),
        )

        Spacer(Modifier.height(10.dp))

        // Quick Cash Presets
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QuickCashChip(
                label = "Exact",
                onClick = { onQuickCashSelect(state.totalPayable) },
                highlight = true,
                tag = "quick_cash_exact",
            )
            presetAmounts.forEach { amt ->
                QuickCashChip(
                    label = "₹${amt.toInt()}",
                    onClick = { onQuickCashSelect(amt) },
                    highlight = false,
                    tag = "quick_cash_${amt.toInt()}",
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Auto Change Due Banner
        val sufficient = state.isCashSufficient
        val bannerBg = if (sufficient) SuccessSoft else DangerSoft
        val bannerFg = if (sufficient) SuccessGreen else DangerRed
        val shortAmount = (state.totalPayable - state.parsedCashReceived).coerceAtLeast(0.0)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(bannerBg)
                .border(1.5.dp, bannerFg.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (sufficient) Icons.Rounded.AccountBalanceWallet else Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = bannerFg,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (sufficient) stringResource(R.string.change_due) else "Short by",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = bannerFg,
                )
            }
            Text(
                text = formatMoney(if (sufficient) state.cashChangeDue else shortAmount),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = bannerFg,
                modifier = Modifier.testTag("cash_change_due"),
            )
        }
    }
}

@Composable
private fun QuickCashChip(
    label: String,
    onClick: () -> Unit,
    highlight: Boolean,
    tag: String,
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .testTag(tag)
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(if (highlight) LimeSoft else NeutralPill, shape)
            .border(1.4.dp, InkPrimary, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = InkPrimary,
        )
    }
}

@Composable
private fun UpiPaymentSection(totalPayable: Double) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(LimeSoft.copy(alpha = 0.55f))
            .border(1.6.dp, InkPrimary, RoundedCornerShape(16.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(136.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(SurfaceWhite)
                .border(1.8.dp, InkPrimary, RoundedCornerShape(14.dp))
                .padding(12.dp),
        ) {
            StylizedQrCanvas(modifier = Modifier.fillMaxWidth().height(112.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Scan with any UPI app to pay ${formatMoney(totalPayable)}",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = InkPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        TactileBadge(
            text = "UPI ID: freshmart@upi",
            backgroundColor = SurfaceWhite,
            contentColor = InkPrimary,
        )
    }
}

@Composable
private fun StylizedQrCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cells = 11
        val cellW = size.width / cells
        val cellH = size.height / cells
        val pattern = listOf(
            "11110101111",
            "10010001001",
            "10110101101",
            "10010111001",
            "11110011111",
            "00001100010",
            "11110101101",
            "10010110011",
            "10110011101",
            "10010100110",
            "11110111011",
        )
        for (r in 0 until cells) {
            for (c in 0 until cells) {
                if (pattern[r][c] == '1') {
                    val isCorner = (r < 4 && c < 4) || (r < 4 && c >= 7) || (r >= 7 && c < 4)
                    drawRect(
                        color = if (isCorner && ((r == 1 || r == 2 || r == 8 || r == 9) && (c == 1 || c == 2 || c == 8 || c == 9))) {
                            AmberPrimary
                        } else {
                            InkPrimary
                        },
                        topLeft = Offset(c * cellW, r * cellH),
                        size = Size(cellW * 0.90f, cellH * 0.90f),
                    )
                }
            }
        }
    }
}

@Composable
private fun CardPaymentSection(totalPayable: Double) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(NeutralPill.copy(alpha = 0.7f))
            .border(1.6.dp, InkPrimary, RoundedCornerShape(16.dp))
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(AmberSoft)
                .border(1.8.dp, InkPrimary, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.CreditCard,
                contentDescription = null,
                tint = AmberPrimary,
                modifier = Modifier.size(30.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Tap, Insert, or Swipe Card",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = InkPrimary,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Charge ${formatMoney(totalPayable)} on the connected card terminal, then confirm below.",
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TactileBadge("VISA", SurfaceWhite, InkPrimary)
            TactileBadge("Mastercard", SurfaceWhite, InkPrimary)
            TactileBadge("RuPay", SurfaceWhite, InkPrimary)
        }
    }
}

@Composable
fun ReceiptDialog(
    order: CompletedOrder,
    onPrintReceipt: () -> Unit,
    onNewOrder: () -> Unit,
) {
    val dateFormatted = remember(order.timestampMillis) {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(order.timestampMillis))
    }

    Dialog(
        onDismissRequest = onNewOrder,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp)
                .widthIn(max = 460.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Success Header Badge
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(LimeAccent)
                    .border(1.8.dp, InkPrimary, RoundedCornerShape(999.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = InkPrimary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Payment Successful",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary,
                )
            }

            Spacer(Modifier.height(12.dp))

            // Authentic Serrated Thermal Receipt Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 5.dp, bottom = 5.dp)
                    .sharpOffsetShadow(cornerRadius = 6.dp, offsetX = 5.dp, offsetY = 5.dp)
                    .background(SurfaceWhite)
                    .border(1.8.dp, InkPrimary),
            ) {
                ReceiptZigZagEdge(isTop = true)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                ) {
                    // Store Heading
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = order.storeName.uppercase(Locale.getDefault()),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = InkPrimary,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.store_address),
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "${stringResource(R.string.store_gstin)} • ${stringResource(R.string.store_phone)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    ReceiptDashedLine()
                    Spacer(Modifier.height(10.dp))

                    // Meta Info
                    ReceiptMetaRow("Order No", "#${order.orderNumber}")
                    ReceiptMetaRow("Date", dateFormatted)
                    ReceiptMetaRow("Cashier", order.cashierName)
                    ReceiptMetaRow("Payment", order.paymentMethod.label)

                    Spacer(Modifier.height(10.dp))
                    ReceiptDashedLine()
                    Spacer(Modifier.height(10.dp))

                    // Table Header
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "ITEM",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "QTY",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(36.dp),
                        )
                        Text(
                            text = "AMOUNT",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(78.dp),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    HorizontalDivider(color = DividerGrey, thickness = 1.dp)
                    Spacer(Modifier.height(6.dp))

                    // Line Items
                    order.items.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.product.name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${formatMoney(item.product.price)} ea",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary,
                                )
                            }
                            Text(
                                text = "×${item.quantity}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = InkPrimary,
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(36.dp),
                            )
                            Text(
                                text = formatMoney(item.lineTotal),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = InkPrimary,
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(78.dp),
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    ReceiptDashedLine()
                    Spacer(Modifier.height(8.dp))

                    // Totals
                    ReceiptMetaRow("Subtotal", formatMoney(order.subtotal))
                    if (order.discountAmount > 0.0) {
                        ReceiptMetaRow(
                            label = "Discount (${order.discountLabel})",
                            value = "-${formatMoney(order.discountAmount)}",
                            valueColor = LimeDeep,
                        )
                    }
                    ReceiptMetaRow(
                        label = "GST (${order.gstPercent.toInt()}%)",
                        value = formatMoney(order.gstAmount),
                    )

                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(LimeSoft)
                            .border(1.4.dp, InkPrimary, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "TOTAL PAID",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary,
                        )
                        Text(
                            text = formatMoney(order.total),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary,
                            modifier = Modifier.testTag("receipt_total_amount"),
                        )
                    }

                    if (order.paymentMethod == PaymentMethod.CASH) {
                        Spacer(Modifier.height(8.dp))
                        ReceiptMetaRow("Cash Received", formatMoney(order.amountReceived))
                        ReceiptMetaRow("Change Due", formatMoney(order.changeDue), valueColor = SuccessGreen)
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Thank you for shopping at ${order.storeName}!",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                ReceiptZigZagEdge(isTop = false)
            }

            Spacer(Modifier.height(16.dp))

            // Print + New Order Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TactileButton(
                    text = stringResource(R.string.print_receipt),
                    leadingIcon = Icons.Outlined.Print,
                    onClick = onPrintReceipt,
                    containerColor = SurfaceWhite,
                    contentColor = InkPrimary,
                    minHeight = 52.dp,
                    modifier = Modifier.weight(1f),
                    tag = "print_receipt_button",
                )
                TactileButton(
                    text = stringResource(R.string.new_order),
                    leadingIcon = Icons.Rounded.Refresh,
                    onClick = onNewOrder,
                    containerColor = AmberPrimary,
                    contentColor = SurfaceWhite,
                    shadowOffset = 4.dp,
                    minHeight = 52.dp,
                    modifier = Modifier.weight(1f),
                    tag = "new_order_button",
                )
            }
        }
    }
}

@Composable
private fun ReceiptMetaRow(
    label: String,
    value: String,
    valueColor: Color = InkPrimary,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = valueColor,
        )
    }
}

@Composable
private fun ReceiptDashedLine() {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(2.dp),
    ) {
        drawLine(
            color = InkPrimary.copy(alpha = 0.35f),
            start = Offset(0f, 1f),
            end = Offset(size.width, 1f),
            strokeWidth = 2.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
        )
    }
}

@Composable
private fun ReceiptZigZagEdge(isTop: Boolean) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp),
    ) {
        val teeth = 24
        val step = size.width / teeth
        val path = Path()
        if (isTop) {
            path.moveTo(0f, size.height)
            for (i in 0 until teeth) {
                path.lineTo(i * step + step / 2f, 0f)
                path.lineTo((i + 1) * step, size.height)
            }
        } else {
            path.moveTo(0f, 0f)
            for (i in 0 until teeth) {
                path.lineTo(i * step + step / 2f, size.height)
                path.lineTo((i + 1) * step, 0f)
            }
        }
        path.close()
        drawPath(path, color = AmberSoft.copy(alpha = 0.6f))
    }
}

@Composable
fun SettingsDialog(
    currentStoreName: String,
    currentCashierName: String,
    currentGstPercent: Double,
    onSave: (String, String, Double) -> Unit,
    onDismiss: () -> Unit,
) {
    var storeName by remember(currentStoreName) { mutableStateOf(currentStoreName) }
    var cashierName by remember(currentCashierName) { mutableStateOf(currentCashierName) }
    var gstPercent by remember(currentGstPercent) { mutableDoubleStateOf(currentGstPercent) }

    Dialog(onDismissRequest = onDismiss) {
        val shape = RoundedCornerShape(22.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 5.dp, bottom = 5.dp)
                .sharpOffsetShadow(cornerRadius = 22.dp, offsetX = 5.dp, offsetY = 5.dp)
                .clip(shape)
                .background(SurfaceWhite, shape)
                .border(2.dp, InkPrimary, shape),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(AmberSoft)
                                .border(1.5.dp, InkPrimary, RoundedCornerShape(11.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Storefront,
                                contentDescription = null,
                                tint = AmberPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "POS Settings",
                            style = MaterialTheme.typography.headlineSmall,
                            color = InkPrimary,
                        )
                    }
                    TactileIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = "Close settings",
                        onClick = onDismiss,
                        visualSize = 38.dp,
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text("Store Name", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = storeName,
                    onValueChange = { storeName = it },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = InkPrimary,
                        unfocusedBorderColor = InkPrimary,
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("settings_store_input"),
                )

                Spacer(Modifier.height(12.dp))

                Text("Cashier Name", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = cashierName,
                    onValueChange = { cashierName = it },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = InkPrimary,
                        unfocusedBorderColor = InkPrimary,
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("settings_cashier_input"),
                )

                Spacer(Modifier.height(14.dp))

                Text("Default GST Rate", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(0.0, 5.0, 12.0, 18.0).forEach { rate ->
                        val selected = gstPercent == rate
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) LimeAccent else NeutralPill)
                                .border(1.6.dp, InkPrimary, RoundedCornerShape(12.dp))
                                .clickable { gstPercent = rate }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${rate.toInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = InkPrimary,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                TactileButton(
                    text = "Save Settings",
                    onClick = { onSave(storeName, cashierName, gstPercent) },
                    containerColor = AmberPrimary,
                    contentColor = SurfaceWhite,
                    minHeight = 50.dp,
                    modifier = Modifier.fillMaxWidth(),
                    tag = "save_settings_button",
                )
            }
        }
    }
}
