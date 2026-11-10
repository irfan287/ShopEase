package com.shopease.app

import android.graphics.ColorSpace.match
import android.util.Log
import androidx.compose.ui.graphics.colorspace.ColorSpaces.match
import com.shopease.app.data.model.Product
import com.shopease.app.data.repository.AiRepository
import com.shopease.app.data.repository.AssistantReply
import com.shopease.app.data.repository.ChatRepository
import com.shopease.app.data.repository.ProductRepository
import com.shopease.app.ui.assistant.AssistantViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.net.UnknownHostException

@OptIn(ExperimentalCoroutinesApi::class)
class AssistantViewModelTest {

    private val aiRepository: AiRepository = mockk(relaxed = true)
    private val productRepository: ProductRepository = mockk(relaxed = true)
    private val chatRepository: ChatRepository = mockk(relaxed = true)
    private val phone = mockk<Product>(relaxed = true).also { every { it.id } returns 5 }

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        // Log.w is Android code; in a unit test we replace it with a fake
        mockkStatic(Log::class)
        every { Log.w(any(), any<String>(), any()) } returns 0
        every { chatRepository.messages } returns flowOf(emptyList())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkStatic(Log::class)
    }

    private fun createViewModel(catalogue: List<Product>): AssistantViewModel {
        coEvery { productRepository.getProducts() } returns Result.success(catalogue)
        return AssistantViewModel(aiRepository, productRepository, chatRepository)
    }

    @Test
    fun `blank message is ignored`() = runTest {
        val viewModel = createViewModel(listOf(phone))

        viewModel.sendMessage("   ")

        coVerify(exactly = 0) { chatRepository.add(any()) }
        coVerify(exactly = 0) { aiRepository.chat(any(), any()) }
    }

    @Test
    fun `AI answer is saved with only real catalogue product ids`() = runTest {
        // Gemini suggests product 5 (real) and 999 (made up)
        coEvery { aiRepository.chat(any(), any()) } returns
                Result.success(AssistantReply(text = "Try this phone", productIds = listOf(5, 999)))
        val viewModel = createViewModel(listOf(phone))

        viewModel.sendMessage("Suggest a phone")

        coVerify { chatRepository.add(match { it.fromUser && it.text == "Suggest a phone" }) }
        coVerify { chatRepository.add(match { !it.fromUser && it.productIds == listOf(5) }) }
    }

    @Test
    fun `no internet and no matching products saves a friendly error`() = runTest {
        coEvery { aiRepository.chat(any(), any()) } returns Result.failure(UnknownHostException())
        val viewModel = createViewModel(emptyList())

        viewModel.sendMessage("xyz")

        coVerify { chatRepository.add(match { it.isError && it.text.startsWith("No internet") }) }
    }

    @Test
    fun `clear chat deletes the saved history`() = runTest {
        val viewModel = createViewModel(listOf(phone))

        viewModel.clearChat()

        coVerify { chatRepository.clear() }
    }
}
