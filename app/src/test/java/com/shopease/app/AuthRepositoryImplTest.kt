package com.shopease.app

import android.graphics.ColorSpace.match
import androidx.compose.ui.graphics.colorspace.ColorSpaces.match
import com.shopease.app.data.local.CartDao
import com.shopease.app.data.local.ChatDao
import com.shopease.app.data.local.SessionManager
import com.shopease.app.data.local.UserDao
import com.shopease.app.data.local.UserEntity
import com.shopease.app.data.model.User
import com.shopease.app.data.remote.ProductApiService
import com.shopease.app.data.repository.AuthRepositoryImpl
import com.shopease.app.data.repository.EmailAlreadyRegisteredException
import com.shopease.app.data.repository.InvalidCredentialsException
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class AuthRepositoryImplTest {

    // Fakes: no real database, network or DataStore
    private val api: ProductApiService = mockk(relaxed = true)
    private val userDao: UserDao = mockk(relaxed = true)
    private val cartDao: CartDao = mockk(relaxed = true)
    private val sessionManager: SessionManager = mockk(relaxed = true)
    private val chatDao: ChatDao = mockk(relaxed = true)

    // The repository reads currentUser when it is created, so set it first
    private fun createRepository(loggedInUser: User? = null): AuthRepositoryImpl {
        every { sessionManager.currentUser } returns flowOf(loggedInUser)
        return AuthRepositoryImpl(api, userDao, cartDao, sessionManager, chatDao)
    }

    @Test
    fun `login with an unknown email fails and saves no session`() = runTest {
        coEvery { userDao.findByEmail("irfan@test.com") } returns null

        val result = createRepository().login("  Irfan@Test.com ", "Secret@123")

        assertTrue(result.exceptionOrNull() is InvalidCredentialsException)
        coVerify(exactly = 0) { sessionManager.saveUser(any()) }
    }

    @Test
    fun `wrong demo password from the API becomes invalid credentials`() = runTest {
        coEvery { api.login(any()) } throws
                HttpException(Response.error<Any>(401, "".toResponseBody(null)))

        val result = createRepository().login("emilys", "wrong")

        assertTrue(result.exceptionOrNull() is InvalidCredentialsException)
    }

    @Test
    fun `register with an existing email fails and inserts nothing`() = runTest {
        coEvery { userDao.findByEmail("irfan@test.com") } returns mockk<UserEntity>()

        val result = createRepository().register("Irfan", "irfan@test.com", "Secret@123")

        assertTrue(result.exceptionOrNull() is EmailAlreadyRegisteredException)
        coVerify(exactly = 0) { userDao.insert(any()) }
    }

    @Test
    fun `register saves a clean email and never the plain password`() = runTest {
        coEvery { userDao.findByEmail(any()) } returns null

        val result = createRepository().register("  Irfan  ", " Irfan@Test.com ", "Secret@123")

        assertTrue(result.isSuccess)
        coVerify {
            userDao.insert(match {
                it.email == "irfan@test.com" &&
                        it.fullName == "Irfan" &&
                        it.passwordHash != "Secret@123"   // stored as a hash, not plain text
            })
        }
    }

    @Test
    fun `logout clears session, cart and chat history`() = runTest {
        createRepository().logout()

        coVerify {
            sessionManager.clear()
            cartDao.clear()
            chatDao.clearAll()
        }
    }

    @Test
    fun `demo account name cannot be edited`() = runTest {
        val demoUser = mockk<User> { every { isLocalAccount } returns false }

        val result = createRepository(loggedInUser = demoUser).updateFullName("New Name")

        assertTrue(result.isFailure)
        coVerify(exactly = 0) { userDao.updateFullName(any(), any()) }
    }
}