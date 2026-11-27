package com.denzelchiu.expense_tracker.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import com.denzelchiu.expense_tracker.ui.theme.ExpenseTheme

/**
 * Heading with a regular first part and a bold second part, for example "Your **Activity**".
 */
@Composable
fun TwoPartHeading(
    regular: String,
    bold: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.headlineSmall,
    textAlign: TextAlign? = null,
) {
    Text(
        text = buildAnnotatedString {
            append(regular)
            append(" ")
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(bold) }
        },
        modifier = modifier,
        style = style,
        color = ExpenseTheme.colors.textPrimary,
        textAlign = textAlign,
    )
}
