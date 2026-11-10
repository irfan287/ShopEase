package com.shopease.app.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.shopease.app.data.model.Product
import com.shopease.app.ui.components.ErrorContent
import com.shopease.app.ui.util.formatInr
import com.shopease.app.ui.util.toDisplayName
import kotlin.math.roundToInt

private val DiscountGreen = Color(0xFF2E7D32)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    onBackClick: () -> Unit,
    onAddToCartClick: () -> Unit,
    onProductClick: (Int) -> Unit,
    viewModel: ProductDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val aiSummary by viewModel.aiSummary.collectAsStateWithLifecycle()
    val similarProducts by viewModel.similarProducts.collectAsStateWithLifecycle()
    val isInWishlist by viewModel.isInWishlist.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Product Details") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    val state = uiState
                    if (state is ProductDetailUiState.Success) {
                        IconButton(onClick = { viewModel.toggleWishlist(state.product) }) {
                            Icon(
                                imageVector = if (isInWishlist) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = if (isInWishlist) "Remove from wishlist" else "Add to wishlist",
                                tint = if (isInWishlist) Color(0xFFE53935) else LocalContentColor.current
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            val state = uiState
            if (state is ProductDetailUiState.Success) {
                val inStock = state.product.stock > 0
                Button(
                    onClick = {
                        viewModel.addToCart(state.product)
                        onAddToCartClick()
                    },
                    enabled = inStock,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp)
                        .height(52.dp)
                ) {
                    Icon(Icons.Filled.ShoppingCart, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = if (inStock) "Add to Cart" else "Out of stock")
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val state = uiState) {
                is ProductDetailUiState.Loading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )

                is ProductDetailUiState.Error -> ErrorContent(
                    message = state.message,
                    onRetry = viewModel::loadProduct,
                    modifier = Modifier.align(Alignment.Center)
                )

                is ProductDetailUiState.Success -> ProductDetailContent(
                    product = state.product,
                    aiSummary = aiSummary,
                    onGenerateSummary = { viewModel.generateAiSummary(state.product) },
                    similarProducts = similarProducts,
                    onProductClick = onProductClick
                )
            }
        }
    }
}

@Composable
private fun ProductDetailContent(
    product: Product,
    aiSummary: AiSummaryState,
    onGenerateSummary: () -> Unit,
    similarProducts: List<Product>,
    onProductClick: (Int) -> Unit
) {
    val images = product.images.ifEmpty { listOf(product.thumbnail) }
    val pagerState = rememberPagerState(pageCount = { images.size })

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Box {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            ) { page ->
                AsyncImage(
                    model = images[page],
                    contentDescription = product.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
            if (images.size > 1) {
                Text(
                    text = "${pagerState.currentPage + 1} / ${images.size}",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = product.brand.uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = product.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "⭐ ${product.rating}  •  ${product.category.toDisplayName()}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatInr(product.price),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                if (product.discountPercentage >= 1) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = formatInr(product.mrp),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textDecoration = TextDecoration.LineThrough
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${product.discountPercentage.roundToInt()}% off",
                        style = MaterialTheme.typography.titleMedium,
                        color = DiscountGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Text(
                text = if (product.stock > 0) "In stock" else "Out of stock",
                style = MaterialTheme.typography.bodyMedium,
                color = if (product.stock > 0) DiscountGreen else MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(8.dp))
            AiSummaryCard(state = aiSummary, onGenerateClick = onGenerateSummary)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text(
                text = "Description",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = product.description,
                style = MaterialTheme.typography.bodyMedium
            )
            SpecificationsSection(product = product)
            ReviewsSection(reviews = product.reviews)
            SimilarProductsSection(products = similarProducts, onProductClick = onProductClick)
        }
    }
}
