package com.nutriplan.android.component

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nutriplan.android.R
import com.valentinilk.shimmer.shimmer

/**
 * Primary button component for the app.
 */
@Composable
fun NutriPlanButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
    isLoading: Boolean = false,
    content: @Composable () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier
            // F21: visible focus indicator for keyboard/switch users (WCAG 2.4.7)
            .semantics {
                role = Role.Button
                contentDescription = "Button"
            }
            .focusable(),
        enabled = isEnabled && !isLoading,
        shape = MaterialTheme.shapes.small,
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 1.dp,
            pressedElevation = 0.dp,
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            // F5: Raised from 0.38f to 0.48f for WCAG AA non-text contrast ≥3:1
            // Updated to 0.6 to meet 3:1 on light backgrounds (0.48 = ~2.6:1 fails)
            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
        )
    ) {
        if (isLoading) {
            // F24: Add contextual accessibility label for loading spinner
            val loadingLabel = stringResource(R.string.cd_loading)
            Box(modifier = Modifier.semantics { contentDescription = loadingLabel }) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }
        content()
    }
}

/**
 * Text field component for the app.
 */
@Composable
fun NutriPlanTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    isPassword: Boolean = false,
    isError: Boolean = false,
    errorMessage: String = ""
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        modifier = modifier
            .semantics {
                // F21: the field must be reachable by keyboard/switch users (WCAG 2.4.7).
                role = Role.Button
                if (isError && errorMessage.isNotEmpty()) this.error(errorMessage)
            }
            .focusable()
            .fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        isError = isError,
        singleLine = true
    )

    if (isError && errorMessage.isNotEmpty()) {
        // F27: live region so the error is announced when it appears (WCAG 3.3.1, 4.1.3)
        Text(
            text = errorMessage,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier
                .padding(start = 16.dp, top = 4.dp)
                .semantics { liveRegion = LiveRegionMode.Polite }
        )
    }
}

/**
 * A compact tonal badge for an icon, used to give screens a friendlier visual anchor.
 * Set [contentDescription] only when the icon itself carries meaning.
 */
@Composable
fun TonalIconBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    size: Dp = 48.dp,
    iconSize: Dp = 24.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .background(containerColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = contentColor,
            modifier = Modifier.size(iconSize),
        )
    }
}

/**
 * Empty state component for screens with no content.
 */
@Composable
fun EmptyState(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = title }
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        TonalIconBadge(
            icon = Icons.Outlined.RestaurantMenu,
            size = 72.dp,
            iconSize = 34.dp,
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        actionLabel?.let { label ->
            Spacer(modifier = Modifier.height(24.dp))
            onAction?.let { action ->
                // F26: Add accessible hint for empty state action button
                Button(
                    onClick = action,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.semantics { contentDescription = "$label — tap to create a new meal plan" },
                ) {
                    Text(label)
                }
            }
        }
    }
}

/**
 * Error state component for screens with a recoverable error.
 *
 * Provides a consistent error display with a retry action across all screens.
 */
@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    actionLabel: String = "Retry"
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        TonalIconBadge(
            icon = Icons.Outlined.ErrorOutline,
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
            size = 72.dp,
            iconSize = 34.dp,
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Something went wrong",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            // NTF-606: the error is a live region so screen readers announce it when it appears.
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onRetry,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.semantics { contentDescription = "$actionLabel — tap to retry" },
        ) {
            Text(actionLabel)
        }
    }
}

/**
 * A single shimmering placeholder shape, used to compose loading skeletons.
 */
@Composable
fun ShimmerBone(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.small,
) {
    Box(modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant, shape))
}

/**
 * A card-shaped shimmer placeholder with an optional thumbnail and one or more text lines.
 */
@Composable
fun ShimmerPlaceholderCard(
    modifier: Modifier = Modifier,
    showLeading: Boolean = true,
    lines: Int = 2,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showLeading) {
                ShimmerBone(
                    modifier = Modifier.size(48.dp),
                    shape = MaterialTheme.shapes.medium,
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                repeat(lines) { index ->
                    ShimmerBone(
                        modifier = Modifier
                            .fillMaxWidth(if (index == 0) 0.65f else 0.4f)
                            .height(if (index == 0) 16.dp else 12.dp),
                    )
                }
            }
        }
    }
}

/**
 * A shimmering list of placeholder cards that announces itself as an indeterminate progress
 * indicator with [description] for screen readers.
 */
@Composable
fun ShimmerLoadingList(
    description: String,
    modifier: Modifier = Modifier,
    count: Int = 4,
    showLeading: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(16.dp),
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = description
                progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
            }
            .padding(contentPadding)
            .shimmer(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        repeat(count) {
            ShimmerPlaceholderCard(showLeading = showLeading)
        }
    }
}
