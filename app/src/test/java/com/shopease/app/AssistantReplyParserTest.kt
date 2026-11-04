package com.shopease.app

import com.shopease.app.data.repository.parseAssistantReply
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AssistantReplyParserTest {

    @Test
    fun `ids line is read and removed from the text`() {
        val reply = parseAssistantReply("I recommend these two phones.\n[[IDS: 3, 7]]")

        assertEquals(listOf(3, 7), reply.productIds)
        assertEquals("I recommend these two phones.", reply.text)
    }

    @Test
    fun `reply without ids line gives no products`() {
        val reply = parseAssistantReply("I can only help with shopping.")

        assertTrue(reply.productIds.isEmpty())
        assertEquals("I can only help with shopping.", reply.text)
    }

    @Test
    fun `markdown bold markers are removed`() {
        val reply = parseAssistantReply("The **Realme C35** is a great choice.")

        assertEquals("The Realme C35 is a great choice.", reply.text)
    }

    @Test
    fun `duplicate ids are removed and at most four are kept`() {
        val reply = parseAssistantReply("Options:\n[[IDS: 1, 2, 2, 3, 4, 5, 6]]")

        assertEquals(listOf(1, 2, 3, 4), reply.productIds)
    }
}