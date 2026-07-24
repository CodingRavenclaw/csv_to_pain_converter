package org.example.csv_to_pain_converter.util

import java.awt.FileDialog
import java.awt.Frame
import java.io.File

object FilePicker {

    fun pickCsvFile(): File? {
        val dialog = FileDialog(null as Frame?, "CSV-Datei auswählen", FileDialog.LOAD).apply {
            filenameFilter = { _, name -> name.lowercase().endsWith(".csv") }
            isVisible = true
        }

        val directory = dialog.directory
        val file = dialog.file

        return if (directory != null && file != null) {
            File(directory, file)
        } else {
            null
        }
    }
}