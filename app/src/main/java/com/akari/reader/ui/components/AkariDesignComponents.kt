package com.akari.reader.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.akari.reader.ui.theme.AkariDesignContract
import com.akari.reader.ui.theme.LocalAkariDesignTokens

data class AkariNavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
    val selected: Boolean,
    val onClick: () -> Unit,
)

@Composable
fun akariCardColors(
    containerColor: Color? = null,
    contentColor: Color? = null,
): CardColors {
    val tokens = LocalAkariDesignTokens.current
    val resolvedBg = containerColor ?: tokens.colors.cardBackground
    val resolvedFg = contentColor ?: tokens.colors.textColor
    return CardDefaults.cardColors(
        containerColor = resolvedBg,
        contentColor = resolvedFg,
    )
}

@Composable
fun akariCardBorder(
    borderColor: Color? = null,
): BorderStroke {
    val tokens = LocalAkariDesignTokens.current
    return BorderStroke(
        width = AkariDesignContract.BorderWidthDp,
        color = borderColor ?: tokens.colors.borderColor,
    )
}

@Composable
fun akariFlatElevation(): CardElevation = CardDefaults.cardElevation(
    defaultElevation = 0.dp,
    pressedElevation = 0.dp,
    focusedElevation = 0.dp,
    hoveredElevation = 0.dp,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun akariTopBarColors(): TopAppBarColors {
    val tokens = LocalAkariDesignTokens.current
    return TopAppBarDefaults.topAppBarColors(
        containerColor = tokens.colors.topBarBackground,
        scrolledContainerColor = tokens.colors.topBarBackground,
        titleContentColor = tokens.colors.textColor,
        navigationIconContentColor = tokens.colors.iconColor,
        actionIconContentColor = tokens.colors.iconColor,
    )
}

@Composable
fun akariButtonColors(): ButtonColors {
    val tokens = LocalAkariDesignTokens.current
    return ButtonDefaults.buttonColors(
        containerColor = tokens.colors.buttonBackground,
        contentColor = tokens.colors.onButton,
    )
}

@Composable
fun AkariSquareCard(
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    borderColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val baseModifier = if (onClick != null) {
        modifier.clickable(onClick = onClick)
    } else {
        modifier
    }
    Card(
        shape = AkariDesignContract.SquareContainerShape,
        colors = akariCardColors(containerColor = containerColor),
        border = akariCardBorder(borderColor = borderColor),
        elevation = akariFlatElevation(),
        modifier = baseModifier,
        content = content,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AkariTopBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
) {
    val tokens = LocalAkariDesignTokens.current
    Column(modifier = modifier.fillMaxWidth()) {
        TopAppBar(
            title = title,
            navigationIcon = navigationIcon,
            actions = actions,
            colors = akariTopBarColors(),
        )
        HorizontalDivider(
            thickness = AkariDesignContract.TopBarDividerDp,
            color = tokens.colors.borderColor,
        )
    }
}

@Composable
fun AkariScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val tokens = LocalAkariDesignTokens.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(tokens.colors.topBarBackground),
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = AkariDesignContract.Spacing.lg, vertical = AkariDesignContract.Spacing.md),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = tokens.colors.textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AkariDesignContract.Spacing.xs),
                content = actions,
            )
        }
        HorizontalDivider(
            thickness = AkariDesignContract.TopBarDividerDp,
            color = tokens.colors.borderColor,
        )
    }
}

@Composable
fun AkariNavigationBar(
    tabs: List<AkariNavTab>,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAkariDesignTokens.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(tokens.colors.navigationBackground)
            .navigationBarsPadding(),
    ) {
        HorizontalDivider(
            thickness = AkariDesignContract.NavBarDividerDp,
            color = tokens.colors.borderColor,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(AkariDesignContract.Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AkariDesignContract.Spacing.sm, vertical = 6.dp),
        ) {
            tabs.forEach { tab ->
                val bg = if (tab.selected) tokens.colors.selectionColor else Color.Transparent
                val borderColor = if (tab.selected) tokens.colors.borderColor else Color.Transparent
                val iconTint = if (tab.selected) tokens.colors.primaryAccent else tokens.colors.iconColor
                val textColor = if (tab.selected) tokens.colors.primaryAccent else tokens.colors.mutedText

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 52.dp)
                        .clip(AkariDesignContract.NavIndicatorShape)
                        .background(bg)
                        .border(
                            width = AkariDesignContract.BorderWidthDp,
                            color = borderColor,
                            shape = AkariDesignContract.NavIndicatorShape,
                        )
                        .semantics { selected = tab.selected }
                        .clickable(role = Role.Tab, onClick = tab.onClick)
                        .padding(horizontal = 4.dp, vertical = 6.dp)
                        .testTag(tab.tag),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = if (tab.selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label,
                            tint = iconTint,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (tab.selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AkariNavigationRail(
    tabs: List<AkariNavTab>,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAkariDesignTokens.current
    Row(
        modifier = modifier
            .fillMaxHeight()
            .background(tokens.colors.navigationBackground),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(AkariDesignContract.Spacing.xs),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .width(84.dp)
                .fillMaxHeight()
                .padding(horizontal = 6.dp, vertical = AkariDesignContract.Spacing.md),
        ) {
            tabs.forEach { tab ->
                val bg = if (tab.selected) tokens.colors.selectionColor else Color.Transparent
                val borderColor = if (tab.selected) tokens.colors.borderColor else Color.Transparent
                val iconTint = if (tab.selected) tokens.colors.primaryAccent else tokens.colors.iconColor
                val textColor = if (tab.selected) tokens.colors.primaryAccent else tokens.colors.mutedText

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .clip(AkariDesignContract.NavIndicatorShape)
                        .background(bg)
                        .border(
                            width = AkariDesignContract.BorderWidthDp,
                            color = borderColor,
                            shape = AkariDesignContract.NavIndicatorShape,
                        )
                        .semantics { selected = tab.selected }
                        .clickable(role = Role.Tab, onClick = tab.onClick)
                        .padding(horizontal = 4.dp, vertical = 8.dp)
                        .testTag(tab.tag),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = if (tab.selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label,
                            tint = iconTint,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (tab.selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
        VerticalDivider(
            thickness = AkariDesignContract.NavBarDividerDp,
            color = tokens.colors.borderColor,
        )
    }
}

@Composable
fun AkariBorderedBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    contentColor: Color? = null,
) {
    val tokens = LocalAkariDesignTokens.current
    Surface(
        color = containerColor ?: tokens.colors.secondarySurface,
        contentColor = contentColor ?: tokens.colors.textColor,
        shape = AkariDesignContract.BadgeShape,
        border = BorderStroke(AkariDesignContract.BorderWidthDp, tokens.colors.borderColor),
        modifier = modifier,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}
