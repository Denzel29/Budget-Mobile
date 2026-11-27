package com.denzelchiu.expense_tracker.feature.reports

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.denzelchiu.expense_tracker.R
import com.denzelchiu.expense_tracker.ui.components.PlaceholderCard
import com.denzelchiu.expense_tracker.ui.components.TabScreen
import com.denzelchiu.expense_tracker.ui.components.TwoPartHeading

@Composable
fun ReportsScreen(contentPadding: PaddingValues) {
    TabScreen(
        contentPadding = contentPadding,
        header = {
            TwoPartHeading(
                regular = stringResource(R.string.heading_your),
                bold = stringResource(R.string.heading_reports),
                modifier = Modifier.weight(1f),
            )
        },
    ) {
        PlaceholderCard(
            icon = Icons.Outlined.BarChart,
            title = stringResource(R.string.placeholder_reports_title),
            body = stringResource(R.string.placeholder_reports_body),
        )
    }
}
