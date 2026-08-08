package com.github.codingravenclaw.csv_to_pain_converter.ui.transformations

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

class IbanTransformation : VisualTransformation {

    /**
     * Formats an IBAN input string into 4-character blocks separated by spaces for improved readability.
     *
     * Sanitizes the raw text by converting characters to uppercase and removing non-alphanumeric symbols.
     * Constructs a dynamic [OffsetMapping] implementation ([ibanOffsetTranslator]) to map cursor positions
     * accurately between the raw unformatted string and the spaced visual output during text editing.
     *
     * @param text The original, unformatted [AnnotatedString] input from the text field.
     * @return A [TransformedText] containing the visually formatted IBAN (e.g., "DE89 3704 0044...")
     *         and the corresponding offset mapping for cursor position sync.
     */
    override fun filter(text: AnnotatedString): TransformedText {
        val trimmed: String = text.text.uppercase().replace(Regex("[^A-Z0-9]"), "")

        val out = StringBuilder()
        for (i in trimmed.indices) {
            out.append(trimmed[i])
            if ((i + 1) % 4 == 0 && i != trimmed.lastIndex) {
                out.append(" ")
            }
        }

        val ibanOffsetTranslator = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                if (offset <= 0) return offset
                val spaces: Int = (offset - 1) / 4
                return (offset + spaces).coerceAtMost(out.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                if (offset <= 0) return offset
                val spaces: Int = offset / 5
                return (offset - spaces).coerceAtMost(trimmed.length)
            }
        }

        return TransformedText(AnnotatedString(out.toString()), ibanOffsetTranslator)
    }
}