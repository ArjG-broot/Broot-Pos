package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.PosUiState
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.formatPriceTile
import com.example.ui.components.ProductArtwork
import com.example.ui.components.TactileBadge
import com.example.ui.components.TactileButton
import com.example.ui.components.TactileCard
import com.example.ui.components.TactileCategoryChip
import com.example.ui.components.TactileIconButton
import com.example.ui.components.sharpOffsetShadow
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.DividerGrey
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeSoft
import com.example.ui.theme.NeutralPill
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningSoft
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProductCatalogPane(
    state: PosUiState,
    isCompactLayout: Boolean,
    onSearchChange: (String) -> Unit,
    onCategorySelected: (ProductCategory) -> Unit,
    onProductClick: (Product) -> Unit,
    onOpenSettings: () -> Unit,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val todayLabel = remember {
        SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).format(Date())
    }
    val filtered = state.filteredProducts
    val bottomGridPadding = if (isCompactLayout && state.totalItemCount > 0) 104.dp else 20.dp

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        Spacer(Modifier.height(12.dp))

        // Top Navigation Bar
        CatalogTopHeader(
            storeName = state.storeName,
            cashierName = state.cashierName,
            todayLabel = todayLabel,
            isCompactLayout = isCompactLayout,
            onOpenSettings = onOpenSettings,
        )

        Spacer(Modifier.height(14.dp))

        // Search Bar
        TactileSearchBar(
            query = state.searchQuery,
            onQueryChange = onSearchChange,
        )

        Spacer(Modifier.height(12.dp))

        // Scrollable Category Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(end = 8.dp, bottom = 2.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(ProductCategory.entries, key = { it.name }) { category ->
                TactileCategoryChip(
                    label = category.displayName,
                    count = state.countForCategory(category),
                    selected = state.selectedCategory == category,
                    leadingIcon = categoryIcon(category),
                    onClick = { onCategorySelected(category) },
                    tag = "category_chip_${category.name.lowercase(Locale.ROOT)}",
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Result count bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = if (state.selectedCategory == ProductCategory.ALL) {
                    "${filtered.size} products ready to bill"
                } else {
                    "${state.selectedCategory.displayName} • ${filtered.size} items"
                },
                style = MaterialTheme.typography.titleSmall,
                color = InkSecondary,
            )
            if (state.totalItemCount > 0 && !isCompactLayout) {
                TactileBadge(
                    text = "${state.totalItemCount} in basket",
                    backgroundColor = LimeSoft,
                    contentColor = InkPrimary,
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Product Grid or Empty Search State
        if (filtered.isEmpty()) {
            EmptyCatalogState(
                query = state.searchQuery,
                onResetFilters = onResetFilters,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = if (isCompactLayout) 152.dp else 168.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = bottomGridPadding),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("product_grid"),
            ) {
                items(filtered, key = { it.id }) { product ->
                    ProductTile(
                        product = product,
                        quantityInCart = state.quantityInCart(product.id),
                        onClick = { onProductClick(product) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CatalogTopHeader(
    storeName: String,
    cashierName: String,
    todayLabel: String,
    isCompactLayout: Boolean,
    onOpenSettings: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Brand Icon Tile
        Box(
            modifier = Modifier
                .padding(end = 3.dp, bottom = 3.dp)
                .sharpOffsetShadow(cornerRadius = 14.dp, offsetX = 3.dp, offsetY = 3.dp)
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(AmberPrimary)
                .border(1.8.dp, InkPrimary, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.ShoppingBasket,
                contentDescription = storeName,
                tint = SurfaceWhite,
                modifier = Modifier.size(26.dp),
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = storeName,
                style = MaterialTheme.typography.headlineMedium,
                color = InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (isCompactLayout) {
                Text(
                    text = "$todayLabel  •  $cashierName",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            } else {
                Text(
                    text = stringResource(R.string.store_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (!isCompactLayout) {
            // Date Pill
            HeaderMetaPill(
                icon = Icons.Outlined.CalendarToday,
                text = todayLabel,
            )
            // Cashier Pill
            HeaderMetaPill(
                icon = Icons.Outlined.Badge,
                text = cashierName,
                highlight = true,
            )
        }

        // Settings Tactile Button
        TactileIconButton(
            icon = Icons.Outlined.Settings,
            contentDescription = stringResource(R.string.settings),
            onClick = onOpenSettings,
            containerColor = SurfaceWhite,
            tag = "settings_button",
        )
    }
}

@Composable
private fun HeaderMetaPill(
    icon: ImageVector,
    text: String,
    highlight: Boolean = false,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (highlight) AmberSoft else SurfaceWhite)
            .border(1.5.dp, InkPrimary, RoundedCornerShape(12.dp))
            .padding(horizontal = 11.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = InkPrimary,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = InkPrimary,
            maxLines = 1,
        )
    }
}

@Composable
private fun TactileSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = 3.dp, bottom = 3.dp)
            .sharpOffsetShadow(cornerRadius = 14.dp, offsetX = 3.dp, offsetY = 3.dp)
            .heightIn(min = 50.dp)
            .clip(shape)
            .background(SurfaceWhite, shape)
            .border(1.8.dp, InkPrimary, shape),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = InkSecondary,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(R.string.search_products_placeholder),
                        style = MaterialTheme.typography.bodyLarge,
                        color = InkSecondary.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = InkPrimary,
                        fontWeight = FontWeight.Medium,
                    ),
                    cursorBrush = SolidColor(AmberPrimary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .testTag("product_search_input"),
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.testTag("search_clear_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = InkPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            } else {
                Spacer(Modifier.width(10.dp))
            }
        }
    }
}

@Composable
private fun ProductTile(
    product: Product,
    quantityInCart: Int,
    onClick: () -> Unit,
) {
    val isInCart = quantityInCart > 0
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shadowOffset = 3.5.dp
    val shift by animateDpAsState(
        targetValue = if (isPressed) shadowOffset else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "product_tile_shift",
    )
    val shape = RoundedCornerShape(16.dp)
    val borderColor = InkPrimary
    val cardBg = SurfaceWhite
    val isLowStock = product.stock <= 10

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}")
            .padding(end = shadowOffset, bottom = shadowOffset)
            .sharpOffsetShadow(
                cornerRadius = 16.dp,
                offsetX = shadowOffset,
                offsetY = shadowOffset,
                shadowColor = if (isInCart) AmberPrimary else InkPrimary,
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = shift, y = shift)
                .clip(shape)
                .background(cardBg, shape)
                .border(width = if (isInCart) 2.2.dp else 1.8.dp, color = borderColor, shape = shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = AmberPrimary.copy(alpha = 0.22f)),
                    onClick = onClick,
                ),
        ) {
            // Product Image Well with Category / Stock / Quantity Badges
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f),
            ) {
                ProductArtwork(
                    art = product.art,
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxSize(),
                )

                // Top-left Stock or Category pill
                TactileBadge(
                    text = if (isLowStock) "Low • ${product.stock}" else product.category.displayName,
                    backgroundColor = if (isLowStock) WarningSoft else SurfaceWhite.copy(alpha = 0.94f),
                    contentColor = if (isLowStock) WarningAmber else InkPrimary,
                    borderColor = InkPrimary.copy(alpha = 0.85f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                )

                // Top-right animated in-cart lime quantity badge
                androidx.compose.animation.AnimatedVisibility(
                    visible = isInCart,
                    enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
                    exit = scaleOut() + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(LimeAccent)
                            .border(1.8.dp, InkPrimary, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "×$quantityInCart",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                            ),
                            color = InkPrimary,
                            maxLines = 1,
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 1.5.dp, color = if (isInCart) InkPrimary else DividerGrey)

            // Product Details
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                    ),
                    color = InkPrimary,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = product.unitLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(8.dp))

                // Price bottom-left + tactile add indicator bottom-right
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = formatPriceTile(product.price),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = InkPrimary,
                        maxLines = 1,
                    )

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isInCart) LimeAccent else AmberPrimary)
                            .border(1.6.dp, InkPrimary, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add ${product.name}",
                            tint = if (isInCart) InkPrimary else SurfaceWhite,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyCatalogState(
    query: String,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        TactileCard(
            containerColor = SurfaceWhite,
            contentPadding = PaddingValues(28.dp),
            modifier = Modifier.padding(24.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(AmberSoft)
                        .border(1.8.dp, InkPrimary, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SearchOff,
                        contentDescription = null,
                        tint = AmberPrimary,
                        modifier = Modifier.size(34.dp),
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "No matching items",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (query.isNotBlank()) {
                        "We couldn't find \"$query\" in this category."
                    } else {
                        "Try another category or reset your filters."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(18.dp))
                TactileButton(
                    text = "Reset Filters",
                    leadingIcon = Icons.Rounded.Refresh,
                    onClick = onResetFilters,
                    containerColor = LimeAccent,
                    contentColor = InkPrimary,
                    modifier = Modifier.width(190.dp),
                    tag = "reset_filters_button",
                )
            }
        }
    }
}

private fun categoryIcon(category: ProductCategory): ImageVector = when (category) {
    ProductCategory.ALL -> Icons.Rounded.GridView
    ProductCategory.GROCERY -> Icons.Rounded.Inventory2
    ProductCategory.DRINKS -> Icons.Rounded.LocalCafe
    ProductCategory.SNACKS -> Icons.Rounded.Cookie
    ProductCategory.DAIRY -> Icons.Rounded.WaterDrop
    ProductCategory.PERSONAL_CARE -> Icons.Rounded.Spa
}
