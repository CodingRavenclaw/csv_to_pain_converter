package service

import io.mockk.every
import io.mockk.mockkConstructor
import io.mockk.slot
import io.mockk.unmockkAll
import io.mockk.verify
import com.github.codingravenclaw.csv_to_pain_converter.services.FilePickerService.pickCsvFile
import com.github.codingravenclaw.csv_to_pain_converter.services.FilePickerService.saveXmlFile
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.awt.FileDialog
import java.io.File
import java.io.FilenameFilter

class FilePickerServiceTest {

    @BeforeEach
    fun setUp() {
        mockkConstructor(FileDialog::class)
        every { anyConstructed<FileDialog>().isVisible = true } returns Unit
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `pickCsvFile returns File when directory and file are selected`() {
        every { anyConstructed<FileDialog>().directory } returns "/path/to/dir/"
        every { anyConstructed<FileDialog>().file } returns "data.csv"

        val result: File? = pickCsvFile()

        assertNotNull(result)
        assertEquals("/path/to/dir/data.csv", result?.path?.replace('\\', '/'))
    }

    @Test
    fun `pickCsvFile returns null when dialog is canceled by user`() {
        every { anyConstructed<FileDialog>().directory } returns null
        every { anyConstructed<FileDialog>().file } returns null

        val result: File? = pickCsvFile()

        assertNull(result)
    }

    @Test
    fun `pickCsvFile sets correct filenameFilter for csv extension`() {
        val filterSlot = slot<FilenameFilter>()
        every { anyConstructed<FileDialog>().filenameFilter = capture(filterSlot) } answers { callOriginal() }

        every { anyConstructed<FileDialog>().directory } returns "/path/"
        every { anyConstructed<FileDialog>().file } returns "test.csv"

        pickCsvFile()

        assertTrue(filterSlot.isCaptured)
        val filter = filterSlot.captured
        assertTrue(filter.accept(null, "document.csv"))
        assertTrue(filter.accept(null, "DOCUMENT.CSV"))
        org.junit.jupiter.api.Assertions.assertFalse(filter.accept(null, "document.txt"))
    }

    @Test
    fun `saveXmlFile returns File with xml extension when user includes extension`() {
        every { anyConstructed<FileDialog>().directory } returns "/export/path/"
        every { anyConstructed<FileDialog>().file } returns "my_sepa.xml"

        val result: File? = saveXmlFile("default.xml")

        assertNotNull(result)
        assertEquals("/export/path/my_sepa.xml", result?.path?.replace('\\', '/'))
    }

    @Test
    fun `saveXmlFile automatically appends xml extension when user omits it`() {
        every { anyConstructed<FileDialog>().directory } returns "/export/path/"
        every { anyConstructed<FileDialog>().file } returns "my_sepa_without_ext"

        val result: File? = saveXmlFile()

        assertNotNull(result)
        assertEquals("/export/path/my_sepa_without_ext.xml", result?.path?.replace('\\', '/'))
    }

    @Test
    fun `saveXmlFile passes custom defaultFileName to dialog`() {
        val customName = "Custom_Export.xml"

        every { anyConstructed<FileDialog>().directory } returns "/export/"
        every { anyConstructed<FileDialog>().file } returns customName

        saveXmlFile(customName)

        verify { anyConstructed<FileDialog>().file = customName }
    }

    @Test
    fun `saveXmlFile returns null when user cancels save dialog`() {
        every { anyConstructed<FileDialog>().directory } returns null
        every { anyConstructed<FileDialog>().file } returns null

        val result: File? = saveXmlFile()

        assertNull(result)
    }

}