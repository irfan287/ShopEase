package com.shopease.app

import com.shopease.app.data.model.Product
import com.shopease.app.data.repository.CartRepository
import com.shopease.app.data.repository.OrderRepository
import com.shopease.app.data.repository.ProductRepository
import com.shopease.app.data.repository.WishlistRepository
import com.shopease.app.ui.home.HomeUiState
import com.shopease.app.ui.home.HomeViewModel
import com.shopease.app.ui.home.SortOption
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // Fake repositories: no internet, no database
    private val productRepository: ProductRepository = mockk()
    private val cartRepository: CartRepository = mockk()

    private val wishlistRepository: WishlistRepository = mockk(relaxed = true)

    private val orderRepository: OrderRepository = mockk()


    private val products = listOf(
        product(
            id = 1,
            title = "Essence Mascara",
            category = "beauty",
            brand = "Essence",
            price = 500.0,
            rating = 4.0
        ),
        product(
            id = 2,
            title = "iPhone 13 Pro",
            category = "smartphones",
            brand = "Apple",
            price = 80000.0,
            rating = 4.8
        ),
        product(
            id = 3,
            title = "MacBook Pro",
            category = "laptops",
            brand = "Apple",
            price = 120000.0,
            rating = 4.5
        )
    )

    @Before
    fun setUp() {
        every { cartRepository.cartItems } returns flowOf(emptyList())
        every { wishlistRepository.wishlistIds } returns flowOf(emptySet())
        every { orderRepository.orders } returns flowOf(emptyList())
    }

    private fun createViewModel() =
        HomeViewModel(productRepository, cartRepository, wishlistRepository, orderRepository)

    @Test
    fun `products load into success state with featured categories first`() = runTest {
        coEvery { productRepository.getProducts() } returns Result.success(products)

        val state = createViewModel().uiState.value

        assertTrue(state is HomeUiState.Success)
        state as HomeUiState.Success
        assertEquals(3, state.products.size)
        assertEquals("smartphones", state.products.first().category)
    }

    @Test
    fun `network failure shows error state`() = runTest {
        coEvery { productRepository.getProducts() } returns Result.failure(IOException("No internet"))

        val state = createViewModel().uiState.value

        assertTrue(state is HomeUiState.Error)
    }

    @Test
    fun `selecting a category shows only that category`() = runTest {
        coEvery { productRepository.getProducts() } returns Result.success(products)
        val viewModel = createViewModel()

        viewModel.onCategorySelected("laptops")

        val state = viewModel.uiState.value as HomeUiState.Success
        assertEquals(1, state.products.size)
        assertTrue(state.products.all { it.category == "laptops" })
        assertEquals("laptops", state.selectedCategory)
    }

    @Test
    fun `search shows only matching products`() = runTest {
        coEvery { productRepository.getProducts() } returns Result.success(products)
        val viewModel = createViewModel()

        viewModel.onSearchQueryChange("iphone")

        val state = viewModel.uiState.value as HomeUiState.Success
        assertEquals(1, state.products.size)
        assertEquals("iPhone 13 Pro", state.products.first().title)
    }

    @Test
    fun `sort by price low to high orders cheapest first`() = runTest {
        coEvery { productRepository.getProducts() } returns Result.success(products)
        val viewModel = createViewModel()

        viewModel.onSortSelected(SortOption.PRICE_LOW_TO_HIGH)

        val state = viewModel.uiState.value as HomeUiState.Success
        assertEquals(listOf(500.0, 80000.0, 120000.0), state.products.map { it.price })
        assertEquals(SortOption.PRICE_LOW_TO_HIGH, state.sortOption)
    }

    @Test
    fun `sort by rating orders highest rated first`() = runTest {
        coEvery { productRepository.getProducts() } returns Result.success(products)
        val viewModel = createViewModel()

        viewModel.onSortSelected(SortOption.RATING)

        val state = viewModel.uiState.value as HomeUiState.Success
        assertEquals(
            listOf("iPhone 13 Pro", "MacBook Pro", "Essence Mascara"),
            state.products.map { it.title })
    }

    @Test
    fun `tapping the heart toggles the product in the wishlist`() = runTest {
        coEvery { productRepository.getProducts() } returns Result.success(products)
        val viewModel = createViewModel()

        viewModel.toggleWishlist(products[1])

        coVerify { wishlistRepository.toggle(products[1]) }
    }

    private fun product(
        id: Int,
        title: String,
        category: String,
        brand: String,
        price: Double = 100.0,
        rating: Double = 4.5
    ) = Product(
        id = id,
        title = title,
        description = "",
        category = category,
        price = price,
        mrp = price * 1.2,
        discountPercentage = 10.0,
        rating = rating,
        stock = 10,
        brand = brand,
        thumbnail = "",
        images = emptyList()
    )
}
