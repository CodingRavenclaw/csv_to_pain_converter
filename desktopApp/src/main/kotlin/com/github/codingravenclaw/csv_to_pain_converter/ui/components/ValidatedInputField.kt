package com.github.codingravenclaw.csv_to_pain_converter.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

/**
 * A reusable, full-width outlined text field with integrated validation error handling.
 *
 * Displays a standard [OutlinedTextField] and automatically renders an error message
 * below the input when [showError] is set to `true` and a non-blank [errorMessage] is provided.
 *
 * @param value The current text content to display in the input field.
 * @param onValueChange Callback triggered when the user edits the input text.
 * @param label The label text displayed inside or above the text field border.
 * @param showError Flag indicating whether the field is currently in an error state.
 * @param errorMessage The error text to display below the field when [showError] is `true`.
 * @param modifier Optional [Modifier] for customizing the root container's layout.
 * @param visualTransformation Transforms the visual representation of the input (e.g.,
 *      [com.github.codingravenclaw.csv_to_pain_converter.ui.transformations.IbanTransformation] or password masking). Defaults
 *      to [VisualTransformation.None].
 */
@Composable
fun ValidatedInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    showError: Boolean,
    errorMessage: String,
    modifier: Modifier = Modifier,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            singleLine = true,
            isError = showError,
            visualTransformation = visualTransformation,
            modifier = Modifier.fillMaxWidth()
        )

        if (showError && errorMessage.isNotBlank()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colors.error,
                style = MaterialTheme.typography.caption,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}