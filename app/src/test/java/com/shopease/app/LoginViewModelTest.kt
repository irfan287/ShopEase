package com.shopease.app

import com.shopease.app.data.model.User
import com.shopease.app.data.repository.AuthRepository
import com.shopease.app.data.repository.InvalidCredentialsException
import com.shopease.app.ui.login.LoginViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import java.io.IOException
import kotlin.Result.Companion.success

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val authRepository: AuthRepository = mockk(relaxed = true)
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())   // fake Main thread for viewModelScope
        viewModel = LoginViewModel(authRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `empty fields show an error and never call the repository`() = runTest {
        viewModel.login()

        assertNotNull(viewModel.uiState.value.errorMessage)
        coVerify(exactly = 0) { authRepository.login(any(), any()) }
    }

    @Test
    fun `wrong password shows the invalid credentials message`() = runTest {
        coEvery { authRepository.login(any(), any()) } returns Result.failure(
            InvalidCredentialsException()
        )

        viewModel.useDemoAccount()
        viewModel.login()

        assertEquals("Invalid email/username or password.", viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `network problem shows the internet message`() = runTest {
        coEvery { authRepository.login(any(), any()) } returns Result.failure(IOException())

        viewModel.useDemoAccount()
        viewModel.login()

        assertEquals(
            "Could not connect. Please check your internet connection.",
            viewModel.uiState.value.errorMessage
        )
    }

    @Test
    fun `successful login sends one navigation event`() = runTest {
        coEvery { authRepository.login(any(), any()) } returns success(mockk<User>(relaxed = true))
        var events = 0
        // Listen to the one-time event, like the Login screen does
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.loginSuccess.collect { events++ }
        }

        viewModel.useDemoAccount()
        viewModel.login()

        assertEquals(1, events)
        assertFalse(viewModel.uiState.value.isLoading)
    }
}
