package com.denzelchiu.expense_tracker.feature.settings

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.denzelchiu.expense_tracker.R
import com.denzelchiu.expense_tracker.ui.components.DetailScreen
import com.denzelchiu.expense_tracker.ui.components.PlaceholderCard
import com.denzelchiu.expense_tracker.ui.theme.ExpenseTheme

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    DetailScreen(
        navigationIcon = Icons.AutoMirrored.Outlined.ArrowBack,
        navigationDescription = stringResource(R.string.action_back),
        onNavigate = onBack,
        titleRegular = stringResource(R.string.heading_app),
        titleBold = stringResource(R.string.heading_settings),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 4.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Shield,
                contentDescription = null,
                tint = ExpenseTheme.colors.textSecondary,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.privacy_note),
                style = MaterialTheme.typography.bodySmall,
                color = ExpenseTheme.colors.textSecondary,
            )
        }
        PlaceholderCard(
            icon = Icons.Outlined.Settings,
            title = stringResource(R.string.placeholder_settings_title),
            body = stringResource(R.string.placeholder_settings_body),
        )
    }
}
