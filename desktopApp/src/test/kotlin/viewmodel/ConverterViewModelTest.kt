package viewmodel

import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import com.github.codingravenclaw.csv_to_pain_converter.model.DirectDebitTransaction
import com.github.codingravenclaw.csv_to_pain_converter.services.BicService
import com.github.codingravenclaw.csv_to_pain_converter.services.FilePickerService
import com.github.codingravenclaw.csv_to_pain_converter.services.IbanService
import com.github.codingravenclaw.csv_to_pain_converter.services.Pain008XmlGeneratorService
import com.github.codingravenclaw.csv_to_pain_converter.services.ParserService
import com.github.codingravenclaw.csv_to_pain_converter.viewmodels.ConverterViewModel
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.File
import java.math.BigDecimal

@OptIn(ExperimentalCoroutinesApi::class)
class ConverterViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: ConverterViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        mockkObject(IbanService)
        mockkObject(BicService)
        mockkObject(ParserService)
        mockkObject(FilePickerService)
        mockkObject(Pain008XmlGeneratorService)

        mockkStatic("kotlin.io.FilesKt__FileReadWriteKt")

        viewModel = ConverterViewModel()
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun `goToStep updates currentStep in uiState`() {
        viewModel.goToStep(2)
        assertEquals(2, viewModel.uiState.currentStep)
    }

    @Test
    fun `text fields update uiState directly`() {
        viewModel.updateCreditorName("SV Muster e.V.")
        viewModel.updateCreditorBic("GENODEF1S10")
        viewModel.updateCreditorId("DE98ZZZ00000012345")

        assertEquals("SV Muster e.V.", viewModel.uiState.creditorName)
        assertEquals("GENODEF1S10", viewModel.uiState.creditorBic)
        assertEquals("DE98ZZZ00000012345", viewModel.uiState.creditorId)
    }

    @Test
    fun `onNextFromStep1Clicked advances to step 2 when form is valid`() {
        every { IbanService.isValidIban(any()) } returns true

        viewModel.updateCreditorName("Club Name")
        viewModel.updateCreditorBic("GENODEF1S10")
        viewModel.updateCreditorId("DE98ZZZ00000012345")
        viewModel.updateCreditorIban("DE89370400440532013000")

        viewModel.onNextFromStep1Clicked()

        assertFalse(viewModel.uiState.showValidationErrors)
        assertEquals(2, viewModel.uiState.currentStep)
    }

    @Test
    fun `onNextFromStep1Clicked shows validation errors when IBAN or fields are invalid`() {
        every { IbanService.isValidIban(any()) } returns false

        viewModel.updateCreditorName("Club Name")
        viewModel.updateCreditorIban("INVALID_IBAN")

        viewModel.onNextFromStep1Clicked()

        assertTrue(viewModel.uiState.showValidationErrors)
        assertEquals(1, viewModel.uiState.currentStep)
    }

    @Test
    fun `updateCreditorIban sanitizes input and fetches BIC asynchronously if valid`() = runTest {
        val rawIban = "de89 3704 0044 0532 0130 00"
        val cleanIban = "DE89370400440532013000"

        every { IbanService.isValidIban(cleanIban) } returns true
        coEvery { BicService.fetchBicForIban(cleanIban) } returns "GENODEF1S10"

        viewModel.updateCreditorIban(rawIban)

        assertEquals(cleanIban, viewModel.uiState.creditorIban)

        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("GENODEF1S10", viewModel.uiState.creditorBic)
    }

    @Test
    fun `selectCsvFile parses selected CSV and updates uiState`() {
        val mockFile = mockk<File>()
        every { mockFile.name } returns "members.csv"
        every { FilePickerService.pickCsvFile() } returns mockFile

        val dummyTransactions = listOf(createDummyTransaction())
        every { ParserService.parseCsv(mockFile) } returns dummyTransactions

        viewModel.selectCsvFile()

        assertEquals(mockFile, viewModel.uiState.selectedFile)
        assertEquals("members.csv", viewModel.uiState.selectedFileName)
        assertEquals(1, viewModel.uiState.parsedTransactions.size)
        assertNull(viewModel.uiState.errorMessage)
    }

    @Test
    fun `onNextFromStep2Clicked displays error if selected CSV is empty`() {
        val mockFile = mockk<File>()
        every { mockFile.exists() } returns true
        every { mockFile.name } returns "test.csv"
        every { ParserService.parseCsv(mockFile) } returns emptyList()

        every { FilePickerService.pickCsvFile() } returns mockFile
        viewModel.selectCsvFile()

        viewModel.onNextFromStep2Clicked()

        assertNotNull(viewModel.uiState.errorMessage)
        assertEquals(1, viewModel.uiState.currentStep)
    }


    @Test
    fun `generateAndSaveXml successfully generates XML and saves file`() = runTest {
        val mockTargetFile = mockk<File>(relaxed = true)
        every { mockTargetFile.name } returns "SEPA_Export.xml"

        val mockFile = mockk<File>()
        every { mockFile.name } returns "test.csv"
        every { FilePickerService.pickCsvFile() } returns mockFile
        every { ParserService.parseCsv(mockFile) } returns listOf(createDummyTransaction())
        viewModel.selectCsvFile()

        coEvery { Pain008XmlGeneratorService.generateXml(any(), any(), any()) } returns "<xml>content</xml>"
        every { FilePickerService.saveXmlFile(any()) } returns mockTargetFile
        every { mockTargetFile.writeText(any(), any()) } returns Unit

        viewModel.generateAndSaveXml()

        testDispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.isProcessing)
        assertNotNull(viewModel.uiState.successMessage)
        assertNull(viewModel.uiState.errorMessage)

        verify { mockTargetFile.writeText("<xml>content</xml>", Charsets.UTF_8) }
    }

    @Test
    fun `generateAndSaveXml sets errorMessage when XML generation throws exception`() = runTest {
        val mockFile = mockk<File>()
        every { mockFile.name } returns "test.csv"
        every { FilePickerService.pickCsvFile() } returns mockFile
        every { ParserService.parseCsv(mockFile) } returns listOf(createDummyTransaction())
        viewModel.selectCsvFile()

        coEvery {
            Pain008XmlGeneratorService.generateXml(any(), any(), any())
        } throws RuntimeException("XML Error")

        viewModel.generateAndSaveXml()

        testDispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.isProcessing)
        assertNull(viewModel.uiState.successMessage)
        assertTrue(viewModel.uiState.errorMessage?.contains("XML Error") == true)
    }

    private fun createDummyTransaction() = DirectDebitTransaction(
        amount = BigDecimal("10.00"),
        endToEndId = "E2E-1",
        mandateId = "M1",
        mandateSignatureDate = "2025-01-01",
        debtorBic = "GENODEF1S10",
        debtorName = "Max Mustermann",
        debtorIban = "DE12345678901234567890",
        remittanceInfo = "Beitrag"
    )
}