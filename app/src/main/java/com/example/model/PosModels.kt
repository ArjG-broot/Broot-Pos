package com.example.model

import androidx.annotation.DrawableRes
import java.text.NumberFormat
import java.util.Locale

enum class ProductCategory(val displayName: String) {
    ALL("All"),
    GROCERY("Grocery"),
    DRINKS("Drinks"),
    SNACKS("Snacks"),
    DAIRY("Dairy"),
    PERSONAL_CARE("Personal Care"),
}

enum class IllustrationKind {
    HAND_WASH,
    TOOTHPASTE,
    SHAMPOO,
    HONEY_JAR,
    EGGS_CARTON,
    WHEAT_BREAD,
}

sealed interface ProductArt {
    data class PhotoRes(@DrawableRes val resId: Int) : ProductArt
    data class VectorPack(val kind: IllustrationKind) : ProductArt
}

data class Product(
    val id: String,
    val name: String,
    val unitLabel: String,
    val price: Double,
    val category: ProductCategory,
    val stock: Int,
    val sku: String,
    val art: ProductArt,
)

data class CartItem(
    val product: Product,
    val quantity: Int,
) {
    val lineTotal: Double get() = product.price * quantity
}

enum class PaymentMethod(val label: String) {
    CASH("Cash"),
    UPI("UPI"),
    CARD("Card"),
}

enum class DiscountType {
    PERCENT,
    FLAT,
}

data class DiscountConfig(
    val type: DiscountType = DiscountType.PERCENT,
    val value: Double = 0.0,
) {
    val isActive: Boolean get() = value > 0.0

    fun label(): String = when {
        value <= 0.0 -> "No discount"
        type == DiscountType.PERCENT -> "${value.toInt()}% off"
        else -> "₹${value.toInt()} off"
    }

    fun calculate(subtotal: Double): Double {
        if (subtotal <= 0.0 || value <= 0.0) return 0.0
        val raw = when (type) {
            DiscountType.PERCENT -> subtotal * (value / 100.0)
            DiscountType.FLAT -> value
        }
        return raw.coerceIn(0.0, subtotal)
    }
}

data class CompletedOrder(
    val orderNumber: String,
    val timestampMillis: Long,
    val cashierName: String,
    val storeName: String,
    val items: List<CartItem>,
    val subtotal: Double,
    val discountLabel: String,
    val discountAmount: Double,
    val gstPercent: Double,
    val gstAmount: Double,
    val total: Double,
    val paymentMethod: PaymentMethod,
    val amountReceived: Double,
    val changeDue: Double,
)

data class PosUiState(
    val storeName: String = "FreshMart",
    val cashierName: String = "Ananya S.",
    val registerLabel: String = "Register #02",
    val orderSequence: Int = 1042,
    val products: List<Product> = emptyList(),
    val selectedCategory: ProductCategory = ProductCategory.ALL,
    val searchQuery: String = "",
    val cartItems: List<CartItem> = emptyList(),
    val discount: DiscountConfig = DiscountConfig(),
    val gstPercent: Double = 5.0,
    val showCartSheet: Boolean = false,
    val showCheckoutDialog: Boolean = false,
    val showSettingsDialog: Boolean = false,
    val selectedPaymentMethod: PaymentMethod = PaymentMethod.CASH,
    val cashReceivedInput: String = "",
    val upiConfirmed: Boolean = true,
    val cardConfirmed: Boolean = true,
    val completedOrder: CompletedOrder? = null,
    val lastCompletedCount: Int = 0,
    val snackbarMessage: String? = null,
    val lastClearedCart: List<CartItem> = emptyList(),
) {
    val currentOrderNumber: String get() = "FM-$orderSequence"

    val filteredProducts: List<Product>
        get() {
            val q = searchQuery.trim().lowercase(Locale.ROOT)
            return products.filter { product ->
                val matchesCat = selectedCategory == ProductCategory.ALL || product.category == selectedCategory
                val matchesQuery = q.isEmpty() ||
                    product.name.lowercase(Locale.ROOT).contains(q) ||
                    product.sku.lowercase(Locale.ROOT).contains(q) ||
                    product.category.displayName.lowercase(Locale.ROOT).contains(q)
                matchesCat && matchesQuery
            }
        }

    val totalItemCount: Int get() = cartItems.sumOf { it.quantity }
    val subtotal: Double get() = cartItems.sumOf { it.lineTotal }
    val discountAmount: Double get() = discount.calculate(subtotal)
    val taxableAmount: Double get() = (subtotal - discountAmount).coerceAtLeast(0.0)
    val gstAmount: Double get() = taxableAmount * (gstPercent / 100.0)
    val totalPayable: Double get() = taxableAmount + gstAmount

    val parsedCashReceived: Double get() = cashReceivedInput.toDoubleOrNull() ?: 0.0
    val cashChangeDue: Double get() = (parsedCashReceived - totalPayable).coerceAtLeast(0.0)
    val isCashSufficient: Boolean get() = parsedCashReceived + 0.005 >= totalPayable && totalPayable > 0.0

    fun quantityInCart(productId: String): Int =
        cartItems.firstOrNull { it.product.id == productId }?.quantity ?: 0

    fun countForCategory(category: ProductCategory): Int =
        if (category == ProductCategory.ALL) products.size
        else products.count { it.category == category }
}

private val inrFormatWithDecimals: NumberFormat = NumberFormat.getNumberInstance(Locale("en", "IN")).apply {
    minimumFractionDigits = 2
    maximumFractionDigits = 2
}

private val inrFormatCompact: NumberFormat = NumberFormat.getNumberInstance(Locale("en", "IN")).apply {
    minimumFractionDigits = 0
    maximumFractionDigits = 0
}

fun formatMoney(amount: Double): String = "₹${inrFormatWithDecimals.format(amount)}"

fun formatPriceTile(amount: Double): String =
    if (amount % 1.0 == 0.0) "₹${inrFormatCompact.format(amount)}"
    else "₹${inrFormatWithDecimals.format(amount)}"
