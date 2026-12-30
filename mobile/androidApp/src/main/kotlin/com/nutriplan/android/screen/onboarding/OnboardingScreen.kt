package com.nutriplan.android.screen.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nutriplan.android.R
import com.nutriplan.android.component.NutriPlanButton
import com.nutriplan.android.component.TonalIconBadge
import kotlinx.coroutines.launch

/**
 * Onboarding screen with multi-step flow.
 */
@Composable
fun OnboardingScreen(
    onGetStarted: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { OnboardingPage.entries.size })
    val scope = rememberCoroutineScope()
    val pagesDescription = stringResource(
        R.string.cd_intro_pages,
        pagerState.currentPage + 1,
        pagerState.pageCount,
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Skip button
            TextButton(
                onClick = onGetStarted,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(stringResource(R.string.intro_skip))
            }

            // Pager content
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    // F13: Add accessibility role and page count for screen readers (WCAG 1.3.1, 4.1.2)
                    .semantics {
                        contentDescription = pagesDescription
                    }
            ) { page ->
                OnboardingPage.entries[page].Content()
            }

            // Page indicator
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                tonalElevation = 1.dp,
                modifier = Modifier.padding(vertical = 20.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    OnboardingPage.entries.forEachIndexed { index, _ ->
                        val pageDescription = stringResource(
                            if (index == pagerState.currentPage) R.string.cd_intro_page_current else R.string.cd_intro_page,
                            index + 1,
                            pagerState.pageCount,
                        )
                        Box(
                            modifier = Modifier
                                .size(
                                    width = if (index == pagerState.currentPage) 24.dp else 8.dp,
                                    height = 8.dp,
                                )
                                .clip(CircleShape)
                                .background(
                                    if (index == pagerState.currentPage)
                                        MaterialTheme.colorScheme.primary
                                    // F3: Raised from 0.2f to 0.38f for WCAG AA non-text contrast ≥3:1
                                    else
                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                                )
                            // F14: Add accessibility label for page dots (WCAG 4.1.2)
                            .semantics {
                                contentDescription = pageDescription
                            }
                        )
                    }
                }
            }

            // Next/Get Started button
            NutriPlanButton(
                onClick = {
                    if (pagerState.currentPage == OnboardingPage.entries.size - 1) {
                        onGetStarted()
                    } else {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    stringResource(
                        if (pagerState.currentPage == OnboardingPage.entries.size - 1) {
                            R.string.intro_get_started
                        } else {
                            R.string.intro_next
                        },
                    ),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

/**
 * Onboarding page content.
 */
@Composable
private fun OnboardingPage.Content() {
    when (this) {
        OnboardingPage.WELCOME -> OnboardingPageContent(
            icon = Icons.Outlined.RestaurantMenu,
            title = stringResource(R.string.intro_welcome_title),
            body = stringResource(R.string.intro_welcome_body),
            illustrationDescription = stringResource(R.string.cd_intro_welcome_illustration),
        )
        OnboardingPage.MEAL_PLANS -> OnboardingPageContent(
            icon = Icons.Outlined.CalendarMonth,
            title = stringResource(R.string.intro_meals_title),
            body = stringResource(R.string.intro_meals_body),
            illustrationDescription = stringResource(R.string.cd_intro_meals_illustration),
        )
        OnboardingPage.TRACKING -> OnboardingPageContent(
            icon = Icons.Outlined.Insights,
            title = stringResource(R.string.intro_tracking_title),
            body = stringResource(R.string.intro_tracking_body),
            illustrationDescription = stringResource(R.string.cd_intro_tracking_illustration),
        )
    }
}

@Composable
private fun OnboardingPageContent(
    icon: ImageVector,
    title: String,
    body: String,
    illustrationDescription: String,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        // F15: Add content description for illustration; F20: Use defaultMinSize instead of fixed size (WCAG 1.4.4)
        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 132.dp, minHeight = 132.dp)
                .semantics { contentDescription = illustrationDescription },
            contentAlignment = Alignment.Center
        ) {
            TonalIconBadge(
                icon = icon,
                size = 128.dp,
                iconSize = 60.dp,
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Onboarding pages enum.
 */
private enum class OnboardingPage {
    WELCOME,
    MEAL_PLANS,
    TRACKING;
}
