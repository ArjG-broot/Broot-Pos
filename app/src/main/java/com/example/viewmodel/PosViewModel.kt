package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.SampleCatalog
import com.example.model.CartItem
import com.example.model.CompletedOrder
import com.example.model.DiscountConfig
import com.example.model.DiscountType
import com.example.model.PaymentMethod
import com.example.model.PosUiState
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.formatMoney
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

class PosViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        PosUiState(
            products = SampleCatalog.products,
        ),
    )
    val uiState: StateFlow<PosUiState> = _uiState.asStateFlow()

    fun selectCategory(category: ProductCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun clearFilters() {
        _uiState.update { it.copy(selectedCategory = ProductCategory.ALL, searchQuery = "") }
    }

    fun addProductToCart(product: Product) {
        _uiState.update { state ->
            val existing = state.cartItems.firstOrNull { it.product.id == product.id }
            val updated = if (existing != null) {
                state.cartItems.map { item ->
                    if (item.product.id == product.id) item.copy(quantity = item.quantity + 1) else item
                }
            } else {
                state.cartItems + CartItem(product = product, quantity = 1)
            }
            state.copy(cartItems = updated)
        }
    }

    fun incrementQuantity(productId: String) {
        _uiState.update { state ->
            state.copy(
                cartItems = state.cartItems.map { item ->
                    if (item.product.id == productId) item.copy(quantity = item.quantity + 1) else item
                },
            )
        }
    }

    fun decrementQuantity(productId: String) {
        _uiState.update { state ->
            val updated = state.cartItems.mapNotNull { item ->
                if (item.product.id == productId) {
                    if (item.quantity > 1) item.copy(quantity = item.quantity - 1) else null
                } else {
                    item
                }
            }
            state.copy(cartItems = updated)
        }
    }

    fun removeFromCart(productId: String) {
        _uiState.update { state ->
            val removed = state.cartItems.firstOrNull { it.product.id == productId }
            state.copy(
                cartItems = state.cartItems.filterNot { it.product.id == productId },
                snackbarMessage = removed?.let { "Removed ${it.product.name}" },
            )
        }
    }

    fun clearCart() {
        _uiState.update { state ->
            if (state.cartItems.isEmpty()) return@update state
            state.copy(
                lastClearedCart = state.cartItems,
                cartItems = emptyList(),
                discount = DiscountConfig(),
                snackbarMessage = "Cart cleared",
            )
        }
    }

    fun undoClearCart() {
        _uiState.update { state ->
            if (state.lastClearedCart.isEmpty()) return@update state
            state.copy(
                cartItems = state.lastClearedCart,
                lastClearedCart = emptyList(),
                snackbarMessage = null,
            )
        }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun applyDiscountPreset(type: DiscountType, value: Double) {
        _uiState.update { it.copy(discount = DiscountConfig(type = type, value = value)) }
    }

    fun setGstPercent(percent: Double) {
        _uiState.update { it.copy(gstPercent = percent) }
    }

    fun updateStoreInfo(storeName: String, cashierName: String, gstPercent: Double) {
        _uiState.update { state ->
            state.copy(
                storeName = storeName.trim().ifEmpty { state.storeName },
                cashierName = cashierName.trim().ifEmpty { state.cashierName },
                gstPercent = gstPercent,
                showSettingsDialog = false,
                snackbarMessage = "POS settings updated",
            )
        }
    }

    fun openCartSheet() {
        _uiState.update { it.copy(showCartSheet = true) }
    }

    fun closeCartSheet() {
        _uiState.update { it.copy(showCartSheet = false) }
    }

    fun openSettingsDialog() {
        _uiState.update { it.copy(showSettingsDialog = true) }
    }

    fun closeSettingsDialog() {
        _uiState.update { it.copy(showSettingsDialog = false) }
    }

    fun openCheckout() {
        _uiState.update { state ->
            if (state.cartItems.isEmpty()) return@update state
            val roundedExact = formatInputAmount(state.totalPayable)
            state.copy(
                showCartSheet = false,
                showCheckoutDialog = true,
                selectedPaymentMethod = PaymentMethod.CASH,
                cashReceivedInput = roundedExact,
                upiConfirmed = true,
                cardConfirmed = true,
            )
        }
    }

    fun closeCheckout() {
        _uiState.update { it.copy(showCheckoutDialog = false) }
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        _uiState.update { it.copy(selectedPaymentMethod = method) }
    }

    fun updateCashReceived(rawInput: String) {
        // Keep only digits and a single decimal point (max 2 decimals)
        val filtered = buildString {
            var hasDot = false
            var decimals = 0
            for (ch in rawInput) {
                when {
                    ch.isDigit() -> {
                        if (!hasDot || decimals < 2) {
                            append(ch)
                            if (hasDot) decimals++
                        }
                    }
                    ch == '.' && !hasDot -> {
                        hasDot = true
                        append(ch)
                    }
                }
            }
        }
        _uiState.update { it.copy(cashReceivedInput = filtered) }
    }

    fun setQuickCashAmount(amount: Double) {
        _uiState.update { it.copy(cashReceivedInput = formatInputAmount(amount)) }
    }

    fun confirmPayment() {
        _uiState.update { state ->
            if (state.cartItems.isEmpty()) return@update state
            if (state.selectedPaymentMethod == PaymentMethod.CASH && !state.isCashSufficient) {
                return@update state
            }

            val received = when (state.selectedPaymentMethod) {
                PaymentMethod.CASH -> state.parsedCashReceived
                PaymentMethod.UPI, PaymentMethod.CARD -> state.totalPayable
            }
            val change = (received - state.totalPayable).coerceAtLeast(0.0)

            val receipt = CompletedOrder(
                orderNumber = state.currentOrderNumber,
                timestampMillis = System.currentTimeMillis(),
                cashierName = state.cashierName,
                storeName = state.storeName,
                items = state.cartItems,
                subtotal = state.subtotal,
                discountLabel = state.discount.label(),
                discountAmount = state.discountAmount,
                gstPercent = state.gstPercent,
                gstAmount = state.gstAmount,
                total = state.totalPayable,
                paymentMethod = state.selectedPaymentMethod,
                amountReceived = received,
                changeDue = change,
            )

            state.copy(
                showCheckoutDialog = false,
                completedOrder = receipt,
                cartItems = emptyList(),
                lastClearedCart = emptyList(),
                discount = DiscountConfig(),
                orderSequence = state.orderSequence + 1,
                lastCompletedCount = state.lastCompletedCount + 1,
                cashReceivedInput = "",
            )
        }
    }

    fun startNewOrder() {
        _uiState.update { state ->
            val count = state.lastCompletedCount
            state.copy(
                completedOrder = null,
                snackbarMessage = "Ready for Order #${state.currentOrderNumber} ($count completed today)",
            )
        }
    }

    fun showReceiptPrintedMessage(success: Boolean, orderNumber: String) {
        val msg = if (success) {
            "Sending receipt #$orderNumber to printer…"
        } else {
            "Printing unavailable on this device (Receipt saved on screen)"
        }
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    private fun formatInputAmount(amount: Double): String {
        return if (amount % 1.0 == 0.0) {
            amount.toInt().toString()
        } else {
            String.format(Locale.US, "%.2f", amount)
        }
    }
}
