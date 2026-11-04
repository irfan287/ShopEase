package com.shopease.app.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shopease.app.data.model.Product
import com.shopease.app.data.model.Review
import com.shopease.app.ui.components.ProductCard

private val StarGold = Color(0xFFF5A623)

@Composable
private fun SectionTitle(text: String) {
    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold
    )
}

// ---------- Specifications ----------

@Composable
fun SpecificationsSection(product: Product) {
    // Only rows that have a value
    val specs = listOf(
        "Brand" to product.brand,
        "SKU" to product.sku,
        "Weight" to product.weight,
        "Dimensions" to product.dimensions,
        "Warranty" to product.warranty,
        "Shipping" to product.shipping,
        "Return policy" to product.returnPolicy,
        "Minimum order" to "${product.minimumOrderQuantity} unit" +
                if (product.minimumOrderQuantity > 1) "s" else ""
    ).filter { (_, value) -> value.isNotBlank() }

    if (specs.isEmpty()) return

    SectionTitle("Specifications")
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        specs.forEach { (label, value) ->
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(0.4f)
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(0.6f)
                )
            }
        }
    }
}

// ---------- Customer reviews ----------

@Composable
fun ReviewsSection(reviews: List<Review>) {
    if (reviews.isEmpty()) return

    SectionTitle("Customer reviews (${reviews.size})")
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        reviews.forEach { review -> ReviewItem(review) }
    }
}

@Composable
private fun ReviewItem(review: Review) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = "★".repeat(review.rating) + "☆".repeat(5 - review.rating),
            color = StarGold,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = review.comment,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = listOf(review.reviewerName, review.date)
                .filter { it.isNotBlank() }
                .joinToString(" · "),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ---------- Similar products ----------

@Composable
fun SimilarProductsSection(
    products: List<Product>,
    onProductClick: (Int) -> Unit
) {
    if (products.isEmpty()) return

    SectionTitle("Similar products")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(products, key = { it.id }) { product ->
            ProductCard(
                product = product,
                onClick = { onProductClick(product.id) },
                modifier = Modifier.width(150.dp)
            )
        }
    }
}
