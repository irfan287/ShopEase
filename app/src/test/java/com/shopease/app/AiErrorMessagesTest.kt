package com.shopease.app

import com.shopease.app.data.repository.EmptyAiReplyException
import com.shopease.app.data.repository.toAiErrorMessage
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException

class AiErrorMessagesTest {

    private val noInternet = "No internet connection. Please check your network and try again."
    private val unavailable = "The AI is unavailable right now. Please try again later."
    private val busy = "The AI is very busy right now. Please try again in a minute."

    private fun httpError(code: Int) =
        HttpException(Response.error<Any>(code, "".toResponseBody(null)))

    @Test
    fun `timeout shows the taking too long message`() {
        assertEquals(
            "The AI is taking too long to respond. Please try again.",
            SocketTimeoutException().toAiErrorMessage()
        )
    }

    @Test
    fun `certificate error shows the secure connection message, not no internet`() {
        val message = SSLHandshakeException("certificate not trusted").toAiErrorMessage()
        assertEquals("A secure connection to the AI service couldn't be made on this network.", message)
        assertNotEquals(noInternet, message)
    }

    @Test
    fun `unknown host shows no internet`() {
        assertEquals(noInternet, UnknownHostException().toAiErrorMessage())
    }

    @Test
    fun `503 shows the busy message`() {
        assertEquals(busy, httpError(503).toAiErrorMessage())
    }

    @Test
    fun `429 shows the busy message`() {
        assertEquals(busy, httpError(429).toAiErrorMessage())
    }

    @Test
    fun `401 shows the unavailable message`() {
        assertEquals(unavailable, httpError(401).toAiErrorMessage())
    }

    @Test
    fun `empty AI reply asks the user to rephrase`() {
        assertEquals(
            "Sorry, I couldn't get an answer for that. Please try asking in a different way.",
            EmptyAiReplyException().toAiErrorMessage()
        )
    }

    @Test
    fun `any other error shows the unavailable message`() {
        assertEquals(unavailable, IllegalStateException("boom").toAiErrorMessage())
    }
}
