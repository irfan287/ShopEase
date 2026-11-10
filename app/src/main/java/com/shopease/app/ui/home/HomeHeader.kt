package com.shopease.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shopease.app.data.model.Product
import com.shopease.app.ui.components.ProductCard
import kotlinx.coroutines.delay

// A promotional banner; tapping one with a category filters Home by that category
private data class PromoBanner(
    val title: String,
    val subtitle: String,
    val category: String?,
    val colors: List<Color>
)

private val BANNERS = listOf(
    PromoBanner(
        "10% off everything", "Use code SHOPEASE10 at checkout · up to ₹500", null,
        listOf(Color(0xFF3949AB), Color(0xFF1E88E5))
    ),
    PromoBanner(
        "Free shipping", "Use code FREESHIP on any order", null,
        listOf(Color(0xFF00897B), Color(0xFF43A047))
    ),
    PromoBanner(
        "New smartphones", "The latest phones at great prices · Shop now", "smartphones",
        listOf(Color(0xFF6A1B9A), Color(0xFFAB47BC))
    ),
    PromoBanner(
        "Top laptops", "Powerful picks for work and study · Shop now", "laptops",
        listOf(Color(0xFFBF360C), Color(0xFFFF8F00))
    )
)

private const val AUTO_SCROLL_MILLIS = 3_500L

@Composable
fun PromoBannerPager(onBannerClick: (String) -> Unit) {
    val pagerState = rememberPagerState(pageCount = { BANNERS.size })

    // Move to the next banner every few seconds, unless the user is swiping
    LaunchedEffect(pagerState) {
        while (true) {
            delay(AUTO_SCROLL_MILLIS)
            if (!pagerState.isScrollInProgress) {
                pagerState.animateScrollToPage((pagerState.currentPage + 1) % BANNERS.size)
            }
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(state = pagerState, pageSpacing = 8.dp) { page ->
            val banner = BANNERS[page]
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.horizontalGradient(banner.colors))
                    .clickable(enabled = banner.category != null) {
                        banner.category?.let(onBannerClick)
                    }
                    .padding(20.dp)
            ) {
                Column(modifier = Modifier.align(Alignment.CenterStart)) {
                    Text(
                        text = banner.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = banner.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        // Page dots
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(BANNERS.size) { index ->
                val selected = index == pagerState.currentPage
                Box(
                    modifier = Modifier
                        .size(if (selected) 10.dp else 8.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                )
            }
        }
    }
}

@Composable
fun RecommendedSection(
    products: List<Product>,
    wishlistIds: Set<Int>,
    onProductClick: (Int) -> Unit,
    onWishlistClick: (Product) -> Unit
) {
    Column {
        Text(
            text = "Recommended for you",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(products, key = { it.id }) { product ->
                ProductCard(
                    product = product,
                    onClick = { onProductClick(product.id) },
                    modifier = Modifier.width(150.dp),
                    isWishlisted = product.id in wishlistIds,
                    onWishlistClick = { onWishlistClick(product) }
                )
            }
        }
    }
}
