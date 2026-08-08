package service

import com.github.codingravenclaw.csv_to_pain_converter.services.IbanService.isValidIban
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assertions.assertFalse

class IbanServiceTest {

    @ParameterizedTest
    @ValueSource(
        strings = [
            "DE02120300000000202051",
            "de02120300000000202051",
            "DE02 1203 0000 0000 2020 51",
            "DE02-1203.0000_0000/2020:51",
            "DE02500105170137075030"
        ]
    )

    fun `returns true for valid German IBANs`(iban: String) {
        assertTrue(isValidIban(iban))
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "",
            "DE12345",
            "DE89370400440532013000123",
            "DE0000000000000000000"
        ]
    )
    fun `returns false when IBAN length is invalid`(iban: String) {
        assertFalse(isValidIban(iban))
    }

    @Test
    fun `returns false when checksum is invalid`() {
        val invalidChecksumIban = "DE00370400440532013000"
        assertFalse(isValidIban(invalidChecksumIban))
    }

    @Test
    fun `returns false for foreign IBAN length mismatch`() {
        val frenchIban = "FR7630006000011234567890189"
        assertFalse(isValidIban(frenchIban))
    }
}