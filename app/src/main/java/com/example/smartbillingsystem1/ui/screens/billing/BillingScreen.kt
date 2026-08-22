package com.example.smartbillingsystem1.ui.screens.billing

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartbillingsystem1.domain.model.Product
import com.example.smartbillingsystem1.ui.components.AppleCard
import com.example.smartbillingsystem1.ui.components.AppleSearchBar
import com.example.smartbillingsystem1.ui.components.CategoryFilterRow
import com.example.smartbillingsystem1.ui.components.CurrencyText
import com.example.smartbillingsystem1.ui.components.EmptyState
import com.example.smartbillingsystem1.ui.components.GstBadge
import com.example.smartbillingsystem1.ui.components.StockBadge
import com.example.smartbillingsystem1.ui.components.rememberHaptic
import com.example.smartbillingsystem1.ui.theme.AppleBlue
import com.example.smartbillingsystem1.ui.theme.AppleGreen
import com.example.smartbillingsystem1.ui.theme.AppleOrange
import com.example.smartbillingsystem1.ui.theme.AppleRed
import com.example.smartbillingsystem1.viewmodel.BillingViewModel
import com.example.smartbillingsystem1.viewmodel.ProductViewModel

@Composable
fun BillingScreen(
    billingViewModel: BillingViewModel,
    productViewModel: ProductViewModel,
    onProceedToCheckout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val billingState by billingViewModel.uiState.collectAsState()
    val productState by productViewModel.uiState.collectAsState()
    val haptic = rememberHaptic()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(billingState.errorMessage) {
        billingState.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            billingViewModel.clearError()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Smart POS Billing",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Tap products to quickly add to current bill",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Search Bar
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    AppleSearchBar(
                        query = productState.searchQuery,
                        onQueryChange = { productViewModel.onSearchQueryChange(it) },
                        placeholderText = "Search item or scan barcode..."
                    )
                }

                // Category Filter Pills
                CategoryFilterRow(
                    categories = productState.availableCategories,
                    selectedCategory = productState.selectedCategory,
                    onCategorySelected = { productViewModel.onCategorySelect(it) }
                )

                // POS Product Grid
                if (productState.products.isEmpty()) {
                    EmptyState(
                        icon = Icons.Default.SearchOff,
                        title = "No Products Found",
                        subtitle = "No items match your selected filter.",
                        actionButtonText = "Show All Products",
                        onActionClick = {
                            productViewModel.onSearchQueryChange("")
                            productViewModel.onCategorySelect("All")
                        },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 160.dp),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 140.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(productState.products, key = { it.id }) { product ->
                            val inCartItem = billingState.cartItems.find { it.product.id == product.id }
                            val inCartQty = inCartItem?.quantity ?: 0

                            PosProductCard(
                                product = product,
                                inCartQuantity = inCartQty,
                                onAdd = {
                                    haptic.success()
                                    billingViewModel.addToCart(product)
                                }
                            )
                        }
                    }
                }
            }

            // Floating Active Cart Summary Bar (Spring slide up)
            AnimatedVisibility(
                visible = billingState.cartItems.isNotEmpty(),
                enter = slideInVertically(initialOffsetY = { it }, animationSpec = spring(stiffness = 300f)),
                exit = slideOutVertically(targetOffsetY = { it }),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 76.dp, start = 16.dp, end = 16.dp)
            ) {
                FloatingCartBar(
                    itemsCount = billingState.billSummary.totalItemsCount,
                    finalPayable = billingState.billSummary.finalPayable,
                    onOpenCart = {
                        haptic.click()
                        billingViewModel.setCartSheetOpen(true)
                    }
                )
            }
        }
    }

    // Live Cart Bottom Sheet
    if (billingState.isCartSheetOpen) {
        CartBottomSheet(
            billingViewModel = billingViewModel,
            uiState = billingState,
            onProceedToCheckout = onProceedToCheckout
        )
    }
}

@Composable
fun PosProductCard(
    product: Product,
    inCartQuantity: Int,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = rememberHaptic()
    val isOutOfStock = product.isOutOfStock

    AppleCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        onClick = if (!isOutOfStock) onAdd else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                GstBadge(gstRate = product.gstRate)

                if (inCartQuantity > 0) {
                    Surface(
                        shape = CircleShape,
                        color = AppleBlue,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "$inCartQuantity",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = product.name,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                ),
                maxLines = 2,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = product.category,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    CurrencyText(
                        amount = product.price,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    StockBadge(stockQuantity = product.stockQuantity)
                }

                Surface(
                    shape = CircleShape,
                    color = if (isOutOfStock) MaterialTheme.colorScheme.surfaceVariant else AppleBlue.copy(alpha = 0.12f),
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add",
                            tint = if (isOutOfStock) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f) else AppleBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FloatingCartBar(
    itemsCount: Int,
    finalPayable: Double,
    onOpenCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(22.dp), spotColor = AppleBlue.copy(alpha = 0.3f))
            .clip(RoundedCornerShape(22.dp))
            .clickable { onOpenCart() },
        shape = RoundedCornerShape(22.dp),
        color = AppleBlue,
        contentColor = Color.White
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "$itemsCount ${if (itemsCount == 1) "item" else "items"} in cart",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    CurrencyText(
                        amount = finalPayable,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "View Cart",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
