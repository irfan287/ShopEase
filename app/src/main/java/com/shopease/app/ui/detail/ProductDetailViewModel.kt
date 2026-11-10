package com.shopease.app.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shopease.app.data.model.Product
import com.shopease.app.data.repository.AiRepository
import com.shopease.app.data.repository.CartRepository
import com.shopease.app.data.repository.ProductRepository
import com.shopease.app.data.repository.WishlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject
import kotlin.math.roundToInt

// State of the "AI summary" card on Product Detail
sealed interface AiSummaryState {
    data object Idle : AiSummaryState                       // button not tapped yet
    data object Loading : AiSummaryState                    // waiting for Gemini
    data class Ready(val text: String) : AiSummaryState     // summary received
    data class Error(val message: String) : AiSummaryState  // failed, can try again
}

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ProductRepository,
    private val cartRepository: CartRepository,
    private val aiRepository: AiRepository,
    private val wishlistRepository: WishlistRepository
) : ViewModel() {

    private val productId: Int = checkNotNull(savedStateHandle["productId"])

    private val _uiState = MutableStateFlow<ProductDetailUiState>(ProductDetailUiState.Loading)
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    private val _aiSummary = MutableStateFlow<AiSummaryState>(AiSummaryState.Idle)
    val aiSummary: StateFlow<AiSummaryState> = _aiSummary.asStateFlow()

    // Other products from the same category (empty if they can't be loaded)
    private val _similarProducts = MutableStateFlow<List<Product>>(emptyList())
    val similarProducts: StateFlow<List<Product>> = _similarProducts.asStateFlow()

    // true when this product is in the logged-in user's wishlist (heart filled)
    val isInWishlist: StateFlow<Boolean> = wishlistRepository.wishlistIds
        .map { ids -> productId in ids }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    init {
        loadProduct()
    }

    fun loadProduct() {
        _uiState.value = ProductDetailUiState.Loading
        viewModelScope.launch {
            repository.getProductById(productId)
                .onSuccess { product ->
                    _uiState.value = ProductDetailUiState.Success(product)
                    loadSimilarProducts(product)
                }
                .onFailure {
                    _uiState.value = ProductDetailUiState.Error(
                        "Could not load product details. Please check your internet connection."
                    )
                }
        }
    }

    // A failure here is not shown as an error: the section is simply hidden
    private fun loadSimilarProducts(product: Product) {
        viewModelScope.launch {
            repository.getProductsByCategory(product.category).onSuccess { products ->
                _similarProducts.value = products
                    .filter { it.id != product.id }   // not the product we are looking at
                    .sortedByDescending { it.rating }
                    .take(MAX_SIMILAR)
            }
        }
    }

    fun addToCart(product: Product) {
        viewModelScope.launch {
            cartRepository.addToCart(product)
        }
    }

    fun toggleWishlist(product: Product) {
        viewModelScope.launch { wishlistRepository.toggle(product) }
    }

    // Called only when the user taps the button, so Gemini is not used on every product view
    fun generateAiSummary(product: Product) {
        if (_aiSummary.value is AiSummaryState.Loading) return
        _aiSummary.value = AiSummaryState.Loading
        viewModelScope.launch {
            _aiSummary.value = aiRepository.askGemini(buildSummaryPrompt(product)).fold(
                onSuccess = { text -> AiSummaryState.Ready(text) },
                onFailure = { error ->
                    AiSummaryState.Error(
                        when (error) {
                            is SocketTimeoutException -> "The AI is taking too long to respond. Please try again."
                            is IOException -> "No internet connection. Please try again."
                            else -> "AI summary is unavailable right now. Please try again later."
                        }
                    )
                }
            )
        }
    }

    private fun buildSummaryPrompt(product: Product): String = """
        You are a shopping assistant in an Indian online shopping app.
        Write a short summary of this product for a buyer, using only the details below.
        Answer in plain text, no markdown, exactly 3 lines:
        Best for: <who should buy it, one short phrase>
        Pros: <two short points>
        Keep in mind: <one short point>
 
        Product: ${product.title}
        Brand: ${product.brand}
        Category: ${product.category}
        Price: ₹${product.price.roundToInt()} (MRP ₹${product.mrp.roundToInt()})
        Rating: ${product.rating} out of 5
        In stock: ${product.stock}
        Warranty: ${product.warranty}
        Return policy: ${product.returnPolicy}
        Description: ${product.description}
    """.trimIndent()

    companion object {
        private const val MAX_SIMILAR = 6
    }
}
