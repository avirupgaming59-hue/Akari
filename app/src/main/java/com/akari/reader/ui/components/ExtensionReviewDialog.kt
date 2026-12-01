package com.akari.reader.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.akari.reader.localization.LocalAkariStrings
import com.akari.reader.ui.viewmodel.PendingExtensionReview

@Composable
fun ExtensionReviewDialog(
    pending: PendingExtensionReview,
    onApprove: () -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = LocalAkariStrings.current
    val manifest = pending.validation.manifest ?: return

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = com.akari.reader.ui.theme.AkariDesignContract.SquareContainerShape,
        icon = {
            Icon(
                imageVector = Icons.Filled.Security,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        title = {
            Text(
                text = strings.untrustedExtensionTitle,
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = "${manifest.name} v${manifest.version} • ${manifest.author}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = manifest.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                AkariSquareCard(
                    containerColor = com.akari.reader.ui.theme.LocalAkariDesignTokens.current.colors.secondarySurface,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Text(
                            text = "Endpoint: ${manifest.baseUrl}",
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Text(
                            text = "Media: ${manifest.mediaTypes.joinToString(", ")}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = "Declared Permissions:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        manifest.permissions.forEach { perm ->
                            Text(
                                text = "• ${perm.name}: ${perm.riskLabel}",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
                if (pending.validation.warnings.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                        Text(
                            text = pending.validation.warnings.joinToString("\n"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
                Text(
                    text = "AKARI runs declarative HTTPS adapters only—no external executable code is allowed.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onApprove,
                modifier = Modifier.testTag("approve_extension_button"),
            ) {
                Text(strings.approveAndInstall)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_extension_button"),
            ) {
                Text(strings.cancel)
            }
        },
    )
}
