package service

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import com.github.codingravenclaw.csv_to_pain_converter.services.BicService.fetchBicForIban
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL

class BicServiceTest {

    private val mockConnection = mockk<HttpURLConnection>(relaxed = true)

    @BeforeEach
    fun setUp() {
        mockkStatic(URI::class)
        val mockUri = mockk<URI>()
        val mockUrl = mockk<URL>()

        every { URI.create(any()) } returns mockUri
        every { mockUri.toURL() } returns mockUrl
        every { mockUrl.openConnection() } returns mockConnection
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `returns null immediately when IBAN is shorter than 15 characters`(): Unit = runTest {
        val result = fetchBicForIban("DE123456789")

        assertNull(result)
        verify(exactly = 0) { URI.create(any()) }
    }

    @Test
    fun `sanitizes input and returns BIC when API response is valid`(): Unit = runTest {
        val jsonResponse = """
            {
                "valid": true,
                "iban": "DE89370400440532013000",
                "bic": "GENODEF1S10"
            }
        """.trimIndent()

        every { mockConnection.responseCode } returns 200
        every { mockConnection.inputStream } returns ByteArrayInputStream(jsonResponse.toByteArray())

        val result = fetchBicForIban("de89 3704 0044 0532 0130 00")

        assertEquals("GENODEF1S10", result)

        verify {
            URI.create("https://openiban.com/validate/DE89370400440532013000?getBIC=true&validateBankCode=true")
        }
    }

    @Test
    fun `returns null when API returns HTTP 200 but IBAN is invalid`(): Unit = runTest {
        val jsonResponse = """
            {
                "valid": false,
                "messages": ["Invalid IBAN checksum"]
            }
        """.trimIndent()

        every { mockConnection.responseCode } returns 200
        every { mockConnection.inputStream } returns ByteArrayInputStream(jsonResponse.toByteArray())

        val result = fetchBicForIban("DE89370400440532013000")

        assertNull(result)
    }

    @Test
    fun `returns null when API response JSON does not contain BIC`(): Unit = runTest {
        val jsonResponse = """
            {
                "valid": true,
                "iban": "DE89370400440532013000"
            }
        """.trimIndent()

        every { mockConnection.responseCode } returns 200
        every { mockConnection.inputStream } returns ByteArrayInputStream(jsonResponse.toByteArray())

        val result = fetchBicForIban("DE89370400440532013000")

        assertNull(result)
    }

    @Test
    fun `returns null when HTTP status code is non-200`() = runTest {
        every { mockConnection.responseCode } returns 404

        val result = fetchBicForIban("DE89370400440532013000")

        assertNull(result)
    }

    @Test
    fun `returns null gracefully when network exception occurs`() = runTest {
        every { mockConnection.responseCode } throws IOException("Connection timeout")

        val result = fetchBicForIban("DE89370400440532013000")

        assertNull(result)
    }

}