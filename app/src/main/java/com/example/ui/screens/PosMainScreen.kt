package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.components.sharpOffsetShadow
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.SurfaceWhite
import com.example.util.ReceiptPrinter
import com.example.viewmodel.PosViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosMainScreen(
    viewModel: PosViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val storeAddress = stringResource(R.string.store_address)
    val storeGstin = stringResource(R.string.store_gstin)
    val storePhone = stringResource(R.string.store_phone)

    // Back button closes modals/sheets cleanly
    BackHandler(
        enabled = state.showCartSheet || state.showCheckoutDialog || state.showSettingsDialog || state.completedOrder != null,
    ) {
        when {
            state.completedOrder != null -> viewModel.startNewOrder()
            state.showCheckoutDialog -> viewModel.closeCheckout()
            state.showSettingsDialog -> viewModel.closeSettingsDialog()
            state.showCartSheet -> viewModel.closeCartSheet()
        }
    }

    // Snackbar feedback (including Undo after Clear Cart)
    LaunchedEffect(state.snackbarMessage) {
        val message = state.snackbarMessage ?: return@LaunchedEffect
        val actionLabel = if (message == "Cart cleared" && state.lastClearedCart.isNotEmpty()) "Undo" else null
        val result = snackbarHostState.showSnackbar(
            message = message,
            actionLabel = actionLabel,
            duration = SnackbarDuration.Short,
        )
        if (result == SnackbarResult.ActionPerformed && actionLabel == "Undo") {
            viewModel.undoClearCart()
        }
        viewModel.consumeSnackbar()
    }

    Scaffold(
        containerColor = CanvasBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    modifier = Modifier.padding(12.dp),
                    containerColor = InkPrimary,
                    contentColor = SurfaceWhite,
                    shape = RoundedCornerShape(14.dp),
                    action = data.visuals.actionLabel?.let { label ->
                        {
                            TextButton(onClick = { data.performAction() }) {
                                Text(text = label, color = LimeAccent)
                            }
                        }
                    },
                ) {
                    Text(text = data.visuals.message)
                }
            }
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            val isTabletSplit = maxWidth >= 720.dp
            val cartPanelWidth = (maxWidth * 0.36f).coerceIn(328.dp, 400.dp)

            if (isTabletSplit) {
                // Landscape / Wide Tablet: Side-by-side Catalogue + Persistent Billing Panel
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(end = 12.dp),
                ) {
                    ProductCatalogPane(
                        state = state,
                        isCompactLayout = false,
                        onSearchChange = viewModel::updateSearchQuery,
                        onCategorySelected = viewModel::selectCategory,
                        onProductClick = viewModel::addProductToCart,
                        onOpenSettings = viewModel::openSettingsDialog,
                        onResetFilters = viewModel::clearFilters,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )

                    Box(
                        modifier = Modifier
                            .width(cartPanelWidth)
                            .fillMaxHeight()
                            .padding(top = 12.dp, bottom = 12.dp, end = 4.dp)
                            .sharpOffsetShadow(cornerRadius = 20.dp, offsetX = 4.dp, offsetY = 4.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .border(2.dp, InkPrimary, RoundedCornerShape(20.dp)),
                    ) {
                        CartOrderPane(
                            state = state,
                            onIncrement = viewModel::incrementQuantity,
                            onDecrement = viewModel::decrementQuantity,
                            onRemove = viewModel::removeFromCart,
                            onClearCart = viewModel::clearCart,
                            onDiscountSelected = viewModel::applyDiscountPreset,
                            onCheckoutClick = viewModel::openCheckout,
                        )
                    }
                }
            } else {
                // Portrait Tablet / Phone: Full Catalogue + Floating Cart Bar opening Bottom Sheet
                Box(modifier = Modifier.fillMaxSize()) {
                    ProductCatalogPane(
                        state = state,
                        isCompactLayout = true,
                        onSearchChange = viewModel::updateSearchQuery,
                        onCategorySelected = viewModel::selectCategory,
                        onProductClick = viewModel::addProductToCart,
                        onOpenSettings = viewModel::openSettingsDialog,
                        onResetFilters = viewModel::clearFilters,
                        modifier = Modifier.fillMaxSize(),
                    )

                    AnimatedVisibility(
                        visible = state.totalItemCount > 0,
                        enter = slideInVertically { it },
                        exit = slideOutVertically { it },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        FloatingCartBar(
                            itemCount = state.totalItemCount,
                            totalPayable = state.totalPayable,
                            onClick = viewModel::openCartSheet,
                        )
                    }
                }

                if (state.showCartSheet) {
                    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                    ModalBottomSheet(
                        onDismissRequest = viewModel::closeCartSheet,
                        sheetState = sheetState,
                        containerColor = SurfaceWhite,
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        dragHandle = null,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(0.88f)
                                .navigationBarsPadding(),
                        ) {
                            CartOrderPane(
                                state = state,
                                onIncrement = viewModel::incrementQuantity,
                                onDecrement = viewModel::decrementQuantity,
                                onRemove = viewModel::removeFromCart,
                                onClearCart = viewModel::clearCart,
                                onDiscountSelected = viewModel::applyDiscountPreset,
                                onCheckoutClick = viewModel::openCheckout,
                                onCloseSheet = viewModel::closeCartSheet,
                            )
                        }
                    }
                }
            }
        }
    }

    // Checkout Modal
    if (state.showCheckoutDialog) {
        CheckoutDialog(
            state = state,
            onSelectMethod = viewModel::selectPaymentMethod,
            onCashInputChange = viewModel::updateCashReceived,
            onQuickCashSelect = viewModel::setQuickCashAmount,
            onConfirmPayment = viewModel::confirmPayment,
            onDismiss = viewModel::closeCheckout,
        )
    }

    // Receipt Modal
    state.completedOrder?.let { order ->
        ReceiptDialog(
            order = order,
            onPrintReceipt = {
                val ok = ReceiptPrinter.printReceipt(
                    context = context,
                    order = order,
                    storeAddress = storeAddress,
                    storeGstin = storeGstin,
                    storePhone = storePhone,
                )
                viewModel.showReceiptPrintedMessage(ok, order.orderNumber)
            },
            onNewOrder = viewModel::startNewOrder,
        )
    }

    // Minimal Settings Modal
    if (state.showSettingsDialog) {
        SettingsDialog(
            currentStoreName = state.storeName,
            currentCashierName = state.cashierName,
            currentGstPercent = state.gstPercent,
            onSave = viewModel::updateStoreInfo,
            onDismiss = viewModel::closeSettingsDialog,
        )
    }
}
