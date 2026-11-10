package com.shopease.app

import com.shopease.app.data.remote.GeminiService
import com.shopease.app.data.repository.AiRepositoryImpl
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class AiRepositoryImplTest {

    // Fake Gemini service: no real request is ever sent
    private val geminiService: GeminiService = mockk()
    private val repository = AiRepositoryImpl(geminiService)

    @Before
    fun requireApiKey() {
        // Without a key the repository stops before calling Gemini, so skip these tests
        assumeTrue(BuildConfig.GEMINI_API_KEY.isNotBlank())
    }

    private fun httpError(code: Int) =
        HttpException(Response.error<Any>(code, "".toResponseBody(null)))

    @Test
    fun `server busy 503 retries once, then tries the backup model`() = runTest {
        coEvery { geminiService.generateContent(any(), any(), any()) } throws httpError(503)

        val result = repository.askGemini("Suggest a phone")

        assertTrue(result.isFailure)
        // 2 models x 2 attempts each
        coVerify(exactly = 4) { geminiService.generateContent(any(), any(), any()) }
        coVerify(exactly = 2) {
            geminiService.generateContent(
                "gemini-2.5-flash-lite",
                any(),
                any()
            )
        }
    }

    @Test
    fun `slow answer retries once but does not try the backup model`() = runTest {
        coEvery {
            geminiService.generateContent(
                any(),
                any(),
                any()
            )
        } throws SocketTimeoutException("timeout")

        repository.askGemini("Suggest a phone")

        coVerify(exactly = 2) { geminiService.generateContent(any(), any(), any()) }
        coVerify(exactly = 0) {
            geminiService.generateContent(
                "gemini-2.5-flash-lite",
                any(),
                any()
            )
        }
    }

    @Test
    fun `no internet fails at once without any retry`() = runTest {
        coEvery { geminiService.generateContent(any(), any(), any()) } throws UnknownHostException()

        repository.askGemini("Suggest a phone")

        coVerify(exactly = 1) { geminiService.generateContent(any(), any(), any()) }
    }
}
