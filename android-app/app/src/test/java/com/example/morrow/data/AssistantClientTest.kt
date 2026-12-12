package com.example.morrow.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.IOException

class AssistantClientTest {
    @Test
    fun chatUrlAddsRouteToHttpsBase() {
        assertEquals(
            "https://assistant.example/v1/chat",
            AssistantClient.chatUrl("https://assistant.example/"),
        )
    }

    @Test
    fun chatUrlRejectsInsecureOrCredentialBearingUrls() {
        listOf(
            "http://assistant.example",
            "https://user:password@assistant.example",
            "https://assistant.example?token=secret",
            "not a URL",
        ).forEach { endpoint ->
            assertThrows(IOException::class.java) {
                AssistantClient.chatUrl(endpoint)
            }
        }
    }
}
