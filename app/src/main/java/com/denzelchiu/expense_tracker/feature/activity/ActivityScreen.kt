package com.denzelchiu.expense_tracker.feature.activity

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Search
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.denzelchiu.expense_tracker.R
import com.denzelchiu.expense_tracker.ui.components.CircleIconButton
import com.denzelchiu.expense_tracker.ui.components.PlaceholderCard
import com.denzelchiu.expense_tracker.ui.components.TabScreen
import com.denzelchiu.expense_tracker.ui.components.TwoPartHeading

@Composable
fun ActivityScreen(contentPadding: PaddingValues) {
    TabScreen(
        contentPadding = contentPadding,
        header = {
            TwoPartHeading(
                regular = stringResource(R.string.heading_your),
                bold = stringResource(R.string.heading_activity),
                modifier = Modifier.weight(1f),
            )
            // Search is built in Phase 1.
            CircleIconButton(
                icon = Icons.Outlined.Search,
                contentDescription = stringResource(R.string.action_search),
                onClick = {},
            )
        },
    ) {
        PlaceholderCard(
            icon = Icons.AutoMirrored.Outlined.ReceiptLong,
            title = stringResource(R.string.placeholder_activity_title),
            body = stringResource(R.string.placeholder_activity_body),
        )
    }
}
