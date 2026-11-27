package com.denzelchiu.expense_tracker.feature.home

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.denzelchiu.expense_tracker.R
import com.denzelchiu.expense_tracker.ui.components.CircleIconButton
import com.denzelchiu.expense_tracker.ui.components.PlaceholderCard
import com.denzelchiu.expense_tracker.ui.components.TabScreen
import com.denzelchiu.expense_tracker.ui.theme.ExpenseTheme
import java.time.LocalTime

@Composable
fun HomeScreen(
    contentPadding: PaddingValues,
    onOpenSettings: () -> Unit,
) {
    val greeting = remember { greetingFor(LocalTime.now()) }
    TabScreen(
        contentPadding = contentPadding,
        header = {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(greeting),
                    style = MaterialTheme.typography.headlineSmall,
                    color = ExpenseTheme.colors.textPrimary,
                )
                Text(
                    text = stringResource(R.string.user_name),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = ExpenseTheme.colors.textPrimary,
                )
            }
            CircleIconButton(
                icon = Icons.Outlined.Tune,
                contentDescription = stringResource(R.string.action_settings),
                onClick = onOpenSettings,
            )
        },
    ) {
        PlaceholderCard(
            icon = Icons.Outlined.Savings,
            title = stringResource(R.string.placeholder_home_title),
            body = stringResource(R.string.placeholder_home_body),
        )
    }
}

@StringRes
private fun greetingFor(time: LocalTime): Int = when (time.hour) {
    in 0..11 -> R.string.greeting_morning
    in 12..16 -> R.string.greeting_afternoon
    else -> R.string.greeting_evening
}
