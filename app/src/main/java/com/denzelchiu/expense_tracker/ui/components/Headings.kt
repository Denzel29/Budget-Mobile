package com.denzelchiu.expense_tracker.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.denzelchiu.expense_tracker.ui.theme.ExpenseTheme
import com.denzelchiu.expense_tracker.ui.theme.PillShape

/**
 * Heading with a regular first part and a bold second part, for example "Your **Activity**".
 * Leave [regular] empty for a bold-only heading.
 */
@Composable
fun TwoPartHeading(
    regular: String,
    bold: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.headlineSmall,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
) {
    Text(
        text = buildAnnotatedString {
            if (regular.isNotEmpty()) {
                append(regular)
                append(" ")
            }
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(bold) }
        },
        modifier = modifier,
        style = style,
        color = ExpenseTheme.colors.textPrimary,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}

/** Section heading such as "Your **Accounts**" with an optional text action on the right. */
@Composable
fun SectionHeader(
    regular: String,
    bold: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 4.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TwoPartHeading(
            regular = regular,
            bold = bold,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
        )
        if (action != null && onAction != null) {
            Text(
                text = action,
                style = MaterialTheme.typography.labelMedium,
                color = ExpenseTheme.colors.primary,
                modifier = Modifier
                    .clip(PillShape)
                    .clickable(onClick = onAction)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

/** Small grey label above a form group. */
@Composable
fun FieldLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = ExpenseTheme.colors.textSecondary,
        modifier = modifier.padding(start = 4.dp, top = 4.dp),
    )
}

/** Red helper text under a field. */
@Composable
fun ErrorText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = ExpenseTheme.colors.danger,
        modifier = modifier.padding(start = 4.dp),
    )
}
