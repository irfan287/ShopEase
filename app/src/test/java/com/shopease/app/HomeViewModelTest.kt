package com.shopease.app

import com.shopease.app.data.model.Product
import com.shopease.app.data.repository.CartRepository
import com.shopease.app.data.repository.ProductRepository
import com.shopease.app.ui.home.HomeUiState
import com.shopease.app.ui.home.HomeViewModel
import io.mockk.coEvery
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

    private val products = listOf(
        product(id = 1, title = "Essence Mascara", category = "beauty", brand = "Essence"),
        product(id = 2, title = "iPhone 13 Pro", category = "smartphones", brand = "Apple"),
        product(id = 3, title = "MacBook Pro", category = "laptops", brand = "Apple")
    )

    @Before
    fun setUp() {
        every { cartRepository.cartItems } returns flowOf(emptyList())
    }

    private fun createViewModel() = HomeViewModel(productRepository, cartRepository)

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

    private fun product(id: Int, title: String, category: String, brand: String) = Product(
        id = id,
        title = title,
        description = "",
        category = category,
        price = 100.0,
        mrp = 120.0,
        discountPercentage = 10.0,
        rating = 4.5,
        stock = 10,
        brand = brand,
        thumbnail = "",
        images = emptyList()
    )
}
