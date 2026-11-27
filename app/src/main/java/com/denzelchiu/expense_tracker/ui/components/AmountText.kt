package com.denzelchiu.expense_tracker.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import com.denzelchiu.expense_tracker.core.money.AppCurrency
import com.denzelchiu.expense_tracker.core.money.MoneyFormatter
import com.denzelchiu.expense_tracker.ui.theme.ExpenseTheme

/**
 * An amount such as "−150,000 RWF", with the currency code smaller and greyer, as in the mockups.
 * Pass a negative [minor] for money out.
 */
@Composable
fun AmountText(
    minor: Long,
    currency: AppCurrency,
    modifier: Modifier = Modifier,
    style: TextStyle = ExpenseTheme.textStyles.amountRow,
    color: Color = ExpenseTheme.colors.textPrimary,
    codeColor: Color = ExpenseTheme.colors.textSecondary,
    showPlus: Boolean = false,
    showCode: Boolean = true,
    textAlign: TextAlign? = null,
) {
    Text(
        text = buildAnnotatedString {
            append(MoneyFormatter.format(minor, currency, showPlus = showPlus))
            if (showCode) {
                withStyle(
                    SpanStyle(
                        fontSize = style.fontSize * 0.72f,
                        fontWeight = FontWeight.Medium,
                        color = codeColor,
                    ),
                ) { append(" ${currency.code}") }
            }
        },
        modifier = modifier,
        style = style,
        color = color,
        maxLines = 1,
        textAlign = textAlign,
    )
}
