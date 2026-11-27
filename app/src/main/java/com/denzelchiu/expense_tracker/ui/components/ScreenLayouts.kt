package com.denzelchiu.expense_tracker.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.denzelchiu.expense_tracker.ui.theme.Dimens

/**
 * Layout for the four tab screens: a header row (heading and an optional round button)
 * followed by scrollable content that stays clear of the bottom bar.
 */
@Composable
fun TabScreen(
    contentPadding: PaddingValues,
    header: @Composable RowScope.() -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(bottom = contentPadding.calculateBottomPadding())
            .padding(horizontal = Dimens.screenPadding)
            .padding(top = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(Dimens.itemSpacing),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = header,
        )
        content()
    }
}

/**
 * Layout for screens opened on top of the tabs (Settings, New transaction):
 * round back or close button, centered two-part title, scrollable content.
 */
@Composable
fun DetailScreen(
    navigationIcon: ImageVector,
    navigationDescription: String,
    onNavigate: () -> Unit,
    titleRegular: String,
    titleBold: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.screenPadding)
                .padding(top = 12.dp, bottom = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            CircleIconButton(
                icon = navigationIcon,
                contentDescription = navigationDescription,
                onClick = onNavigate,
                modifier = Modifier.align(Alignment.CenterStart),
            )
            TwoPartHeading(
                regular = titleRegular,
                bold = titleBold,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = Dimens.headerButtonSize + 8.dp),
            )
            Spacer(Modifier.size(Dimens.headerButtonSize).align(Alignment.CenterEnd))
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.screenPadding)
                .padding(top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(Dimens.itemSpacing),
        ) {
            content()
            Spacer(Modifier.height(8.dp))
        }
    }
}
