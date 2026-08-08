package com.github.codingravenclaw.csv_to_pain_converter.services

import java.awt.FileDialog
import java.awt.Frame
import java.io.File

object FilePickerService {

    /**
     * Opens a native system file picker dialog filtered for CSV files.
     *
     * Displays a modal AWT [FileDialog] configured to only accept `.csv` files.
     * If the user selects a file and confirms, a [File] object representing the selected path is returned.
     *
     * @return The selected CSV [File], or `null` if the user canceled the dialog or closed the window.
     */
    fun pickCsvFile(): File? {
        val dialog = FileDialog(
            null as Frame?,
            "CSV-Datei auswählen",
            FileDialog.LOAD
        ).apply {
            filenameFilter = { _, name -> name.lowercase().endsWith(".csv") }
            isVisible = true
        }

        val directory: String? = dialog.directory
        val file: String? = dialog.file

        return if (directory != null && file != null) {
            File(directory, file)
        } else {
            null
        }
    }

    /**
     * Opens a native system "Save As" file picker dialog for saving the generated XML file.
     *
     * Displays a modal AWT [FileDialog] in save mode pre-filled with [defaultFileName].
     * Ensures that the returned file path always has a `.xml` extension, appending it automatically
     * if the user omits it during file creation.
     *
     * @param defaultFileName The initial file name presented in the save dialog. Defaults to "SEPA_Lastschrift.xml".
     * @return The target [File] location chosen by the user, or `null` if the operation was canceled.
     */
    fun saveXmlFile(defaultFileName: String = "SEPA_Lastschrift.xml"): File? {
        val dialog = FileDialog(null as Frame?, "PAIN.008 XML-Datei speichern", FileDialog.SAVE).apply {
            file = defaultFileName
            filenameFilter = { _, name -> name.lowercase().endsWith(".xml") }
            isVisible = true
        }

        val directory: String? = dialog.directory
        val file: String? = dialog.file

        return if (directory != null && file != null) {
            val finalName: String = if (file.lowercase().endsWith(".xml")) file else "$file.xml"
            File(directory, finalName)
        } else {
            null
        }
    }
}