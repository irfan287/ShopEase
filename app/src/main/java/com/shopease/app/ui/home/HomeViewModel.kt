package com.shopease.app.ui.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shopease.app.data.model.Product
import com.shopease.app.data.model.ProductRecommender
import com.shopease.app.data.repository.CartRepository
import com.shopease.app.data.repository.OrderRepository
import com.shopease.app.data.repository.ProductRepository
import com.shopease.app.data.repository.WishlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: ProductRepository,
    cartRepository: CartRepository,
    private val wishlistRepository: WishlistRepository,
    orderRepository: OrderRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // Total quantity in the cart, shown as a badge on the cart icon
    val cartCount: StateFlow<Int> = cartRepository.cartItems
        .map { items -> items.sumOf { it.quantity } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0
        )

    // Ids of products in the logged-in user's wishlist, to fill the hearts on the cards
    val wishlistIds: StateFlow<Set<Int>> = wishlistRepository.wishlistIds
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptySet()
        )

    fun toggleWishlist(product: Product) {
        viewModelScope.launch { wishlistRepository.toggle(product) }
    }

    private var allProducts: List<Product> = emptyList()
    private var categories: List<String> = emptyList()
    private var searchQuery: String = ""
    private var selectedCategory: String? = null
    private var sortOption: SortOption = SortOption.RELEVANCE

    // Products the user saved, added to cart or bought, used for recommendations
    private var interestIds: Set<Int> = emptySet()

    init {
        loadProducts()
        viewModelScope.launch {
            combine(
                wishlistRepository.wishlistIds,
                cartRepository.cartItems,
                orderRepository.orders
            ) { wishlist, cart, orders ->
                wishlist + cart.map { it.productId } + orders.flatMap { order -> order.items.map { it.productId } }
            }.collect { ids ->
                interestIds = ids
                if (allProducts.isNotEmpty()) applyFilters() // refresh recommendations
            }
        }
    }

    fun loadProducts() {
        _uiState.value = HomeUiState.Loading
        viewModelScope.launch {
            repository.getProducts()
                .onSuccess { products ->
                    Log.d(TAG, "Loaded ${products.size} products")
                    allProducts = products.sortedBy { categoryRank(it.category) }
                    categories = allProducts.map { it.category }.distinct()
                    applyFilters()
                }
                .onFailure { error ->
                    Log.e(TAG, "Failed to load products: ${error.message}", error)
                    _uiState.value = HomeUiState.Error(
                        "Could not load products. Please check your internet connection."
                    )
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        applyFilters()
    }

    fun onCategorySelected(category: String?) {
        selectedCategory = category
        applyFilters()
    }

    fun onSortSelected(option: SortOption) {
        sortOption = option
        applyFilters()
    }

    // Filter by category and search first, then sort what is left
    private fun applyFilters() {
        val query = searchQuery.trim()
        val filtered = allProducts.filter { product ->
            val matchesCategory = selectedCategory == null || product.category == selectedCategory
            val matchesQuery = query.isEmpty() ||
                    product.title.contains(query, ignoreCase = true) ||
                    product.brand.contains(query, ignoreCase = true) ||
                    product.category.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }
        _uiState.value = HomeUiState.Success(
            products = filtered.applySort(sortOption),
            categories = categories,
            selectedCategory = selectedCategory,
            searchQuery = searchQuery,
            sortOption = sortOption,
            recommended = ProductRecommender.recommend(allProducts, interestIds)
        )
    }

    // Popular categories appear first; anything not listed goes to the end.
    private fun categoryRank(category: String): Int {
        val index = FEATURED_CATEGORIES.indexOf(category)
        return if (index == -1) FEATURED_CATEGORIES.size else index
    }

    companion object {
        private const val TAG = "HomeViewModel"

        private val FEATURED_CATEGORIES = listOf(
            "smartphones", "laptops", "tablets", "mobile-accessories",
            "mens-shirts", "womens-dresses", "tops", "mens-shoes", "womens-shoes",
            "mens-watches", "womens-watches", "sunglasses", "womens-bags", "womens-jewellery",
            "fragrances", "beauty", "skin-care",
            "furniture", "home-decoration", "kitchen-accessories", "groceries",
            "sports-accessories", "motorcycle", "vehicle"
        )
    }
}
