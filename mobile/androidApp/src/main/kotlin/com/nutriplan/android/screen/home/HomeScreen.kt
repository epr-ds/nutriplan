@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.nutriplan.android.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.nutriplan.android.R
import com.nutriplan.android.component.EmptyState
import com.nutriplan.android.component.ErrorState
import com.nutriplan.android.component.TonalIconBadge
import com.nutriplan.android.di.koinInject
import com.nutriplan.android.i18n.messageRes
import com.nutriplan.android.i18n.planStatusLabelRes
import com.nutriplan.android.screen.plans.formatPlanDay
import com.nutriplan.shared.data.model.MealPlanSummary
import com.nutriplan.shared.planning.MealPlanListViewModel
import com.valentinilk.shimmer.shimmer
import kotlinx.coroutines.launch

/**
 * Home screen displaying the user's meal plans.
 */
@Composable
fun HomeScreen(
    onNavigateToMealPlanDetail: (String) -> Unit,
    onNavigateToCreateMealPlan: () -> Unit,
    onNavigateToRecipeSearch: () -> Unit,
    onNavigateToAiRecommendations: () -> Unit,
    onNavigateToMealPlans: () -> Unit = {},
    onNavigateToAnalyzeMeal: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    unreadCount: Int = 0,
    onNavigateToProfile: () -> Unit = {},
) {
    // DPL-501: Home shows the same plans as the full list, from the shared view-model.
    val viewModel = koinInject<MealPlanListViewModel>()
    val state by viewModel.state.collectAsState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(viewModel) { viewModel.load() }

    val isLoading = state.isLoading && state.plans.isEmpty()
    val mealPlans = state.plans
    val errorMessage = state.error
        ?.takeIf { mealPlans.isEmpty() }
        ?.let { stringResource(it.messageRes(hasSavedPlans = false)) }

    val retryAction: () -> Unit = { scope.launch { viewModel.load() } }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        TonalIconBadge(
                            icon = Icons.Outlined.Eco,
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            size = 38.dp,
                            iconSize = 21.dp,
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(R.string.home_tagline),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
                actions = {
                    // NTF-506: the entry point to the in-app notification center, with an unread badge.
                    IconButton(onClick = onNavigateToNotifications) {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge {
                                        Text(text = if (unreadCount > 99) "99+" else unreadCount.toString())
                                    }
                                }
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = stringResource(R.string.notification_center_title),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                    IconButton(onClick = onNavigateToProfile) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = stringResource(R.string.home_open_profile),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToCreateMealPlan,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = MaterialTheme.shapes.large,
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Create Meal Plan",
                )
            }
        }
    ) { paddingValues ->
        if (isLoading) {
            HomeLoadingSkeleton(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            )
        } else if (errorMessage != null) {
            ErrorState(
                message = errorMessage,
                onRetry = retryAction,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            )
        } else if (mealPlans.isEmpty()) {
            EmptyState(
                title = "No Meal Plans",
                description = "Create your first meal plan to get started.",
                actionLabel = "Create Meal Plan",
                onAction = onNavigateToCreateMealPlan,
                modifier = Modifier.padding(paddingValues)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "hero") {
                    HomeHeroCard()
                }

                items(mealPlans, key = { it.id }) { plan ->
                    MealPlanCard(
                        mealPlan = plan,
                        onClick = { onNavigateToMealPlanDetail(plan.id) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))

                    // Quick actions
                    Text(
                        text = stringResource(R.string.home_quick_actions),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Two per row, so the labels fit on a phone.
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionCard(
                            icon = Icons.Outlined.CalendarMonth,
                            label = stringResource(R.string.meal_plans_all),
                            onClick = onNavigateToMealPlans,
                            modifier = Modifier.weight(1f)
                        )

                        QuickActionCard(
                            icon = Icons.Outlined.Search,
                            label = stringResource(R.string.home_action_recipes),
                            onClick = onNavigateToRecipeSearch,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionCard(
                            icon = Icons.Outlined.AutoAwesome,
                            label = stringResource(R.string.home_action_ai_recommendations),
                            onClick = onNavigateToAiRecommendations,
                            modifier = Modifier.weight(1f)
                        )

                        // AIA-607: describe a meal and get its nutrition and warnings.
                        QuickActionCard(
                            icon = Icons.Outlined.Restaurant,
                            label = stringResource(R.string.home_action_analyze_meal),
                            onClick = onNavigateToAnalyzeMeal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

/** A warm, tonal welcome card above the plan list. */
@Composable
private fun HomeHeroCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.meal_plans_title),
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.home_tagline),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            TonalIconBadge(
                icon = Icons.Outlined.AutoAwesome,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                size = 56.dp,
                iconSize = 28.dp,
            )
        }
    }
}

/** Shimmering placeholder cards while the first page of plans loads. */
@Composable
private fun HomeLoadingSkeleton(modifier: Modifier = Modifier) {
    val bone = MaterialTheme.colorScheme.surfaceVariant
    Column(
        modifier = modifier
            .padding(16.dp)
            .semantics {
                contentDescription = "Loading meal plans"
                progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
            }
            .shimmer(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        repeat(3) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .width(140.dp)
                            .height(20.dp)
                            .background(bone, MaterialTheme.shapes.small),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .height(14.dp)
                            .background(bone, MaterialTheme.shapes.small),
                    )
                    Box(
                        modifier = Modifier
                            .width(72.dp)
                            .height(24.dp)
                            .background(bone, MaterialTheme.shapes.small),
                    )
                }
            }
        }
    }
}

/**
 * Meal plan card component.
 */
@Composable
fun MealPlanCard(
    mealPlan: MealPlanSummary,
    onClick: () -> Unit
) {
    val dates = stringResource(
        R.string.plan_detail_dates,
        formatPlanDay(mealPlan.startDate),
        formatPlanDay(mealPlan.endDate),
    )
    val status = planStatusLabelRes(mealPlan.status)?.let { stringResource(it) } ?: mealPlan.status
    Card(
        modifier = Modifier
            .fillMaxWidth()
            // F11: Add accessible name for screen readers (WCAG 4.1.2)
            .semantics { contentDescription = "${mealPlan.name}, $dates, $status" }
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                TonalIconBadge(
                    icon = Icons.Outlined.CalendarMonth,
                    size = 44.dp,
                    iconSize = 22.dp,
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ) {
                    Text(
                        text = status,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = mealPlan.name,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = dates,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Quick action card component.
 */
@Composable
fun QuickActionCard(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            // F12: Add accessible name for screen readers (WCAG 4.1.2)
            // F19: Use defaultMinSize instead of fixed height to prevent text clipping at large dynamic type (WCAG 1.4.4)
            .semantics { contentDescription = label }
            .defaultMinSize(minHeight = 88.dp)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TonalIconBadge(
                icon = icon,
                size = 42.dp,
                iconSize = 22.dp,
            )

            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
