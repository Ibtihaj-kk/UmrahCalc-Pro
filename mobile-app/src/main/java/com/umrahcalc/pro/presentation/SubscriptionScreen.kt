package com.umrahcalc.pro.presentation

import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.umrahcalc.pro.presentation.viewmodel.SubscriptionViewModel
import com.umrahcalc.pro.data.model.SubscriptionUiState
import com.umrahcalc.pro.data.model.SubscriptionTier
import com.umrahcalc.pro.data.model.SubscriptionStatus

@kotlin.OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionScreen(
    viewModel: SubscriptionViewModel = viewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val subscriptionUiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Subscription") },
                navigationIcon = {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Back",
                        modifier = Modifier.clickable { onNavigateBack() }
                    )
                }
            )
        },
        content = { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                SubscriptionContent(uiState = subscriptionUiState, onTierSelected = { tier ->
                    if (tier != subscriptionUiState.tier) {
                        viewModel.startCheckoutFlow(tier)
                    }
                }, onCancelSubscription = { viewModel.cancelSubscription() }, onNavigateBack = onNavigateBack)
            }
        }
    )
}

@Composable
fun SubscriptionContent(
    uiState: SubscriptionUiState,
    onTierSelected: (SubscriptionTier) -> Unit,
    onCancelSubscription: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val transition = updateTransition(uiState.tier, label = "tierTransition")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return
        }

        if (uiState.status?.isActive != true) {
            SubscriptionWelcomeCard(
                modifier = Modifier.fillMaxWidth(),
                tier = uiState.tier,
                expiresAt = uiState.status?.expiresAt,
                remainingDays = uiState.status?.remainingDays
            )
            Spacer(modifier = Modifier.height(24.dp))
        }

        Text(
            text = "Choose Your Plan",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.padding(bottom = 24.dp)
        )

        SubscriptionTierCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onTierSelected(SubscriptionTier.BASIC) },
            tier = SubscriptionTier.BASIC,
            isSelected = uiState.tier == SubscriptionTier.BASIC,
            isActive = uiState.status?.isActive ?: false,
            transition = transition,
            onTierSelected = onTierSelected
        )

        Spacer(modifier = Modifier.height(16.dp))

        SubscriptionTierCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onTierSelected(SubscriptionTier.PREMIUM) },
            tier = SubscriptionTier.PREMIUM,
            isSelected = uiState.tier == SubscriptionTier.PREMIUM,
            isActive = uiState.status?.isActive ?: false,
            transition = transition,
            onTierSelected = onTierSelected
        )

        Spacer(modifier = Modifier.height(16.dp))

        SubscriptionTierCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onTierSelected(SubscriptionTier.ENTERPRISE) },
            tier = SubscriptionTier.ENTERPRISE,
            isSelected = uiState.tier == SubscriptionTier.ENTERPRISE,
            isActive = uiState.status?.isActive ?: false,
            transition = transition,
            onTierSelected = onTierSelected
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (uiState.error != null) {
            Text(
                text = uiState.error!!,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(16.dp)
            )
        }

        if (uiState.status?.isActive == true) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onCancelSubscription,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Cancel Subscription")
            }
        }
    }
}

@Composable
fun SubscriptionWelcomeCard(
    modifier: Modifier = Modifier,
    tier: SubscriptionTier,
    expiresAt: Long?,
    remainingDays: Int?
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Current Plan: ${tier.name.replace("_", " ")}",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (expiresAt != null && remainingDays != null) {
                Text(
                    text = "Expires in $remainingDays days (${java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(expiresAt)}",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                Text(
                    text = "Your subscription is active!",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun SubscriptionTierCard(
    modifier: Modifier = Modifier,
    tier: SubscriptionTier,
    isSelected: Boolean,
    isActive: Boolean,
    transition: androidx.compose.animation.core.Transition<SubscriptionTier>,
    onTierSelected: (SubscriptionTier) -> Unit
) {
    val cardColor = if (isSelected && !isActive) {
        MaterialTheme.colorScheme.secondaryContainer
    } else if (isActive && tier == SubscriptionTier.FREE) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }

    ElevatedCard(
        modifier = modifier.clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = cardColor)
    ) {
        val isAnimating = transition.currentState != transition.targetState
        val alpha by transition.animateFloat(
            transitionSpec = { tween(durationMillis = 300) },
            label = "alpha"
        ) { if (it == tier) 1f else 0.5f }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clickable { onTierSelected(tier) },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tier.name.replace("_", " "),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = tier.description,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(16.dp))
                if (tier == SubscriptionTier.FREE) {
                    Text(
                        text = "Free",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                } else {
                    Text(
                        text = "$${tier.price}/month",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Billed annually",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Column(
                horizontalAlignment = Alignment.End
            ) {
                if (isActive && tier == SubscriptionTier.FREE) {
                    Text(
                        text = "Current Plan",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else if (isSelected && !isActive) {
                    Text(
                        text = "Upgrade",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tier.features.take(3).forEach { feature ->
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = if (isActive) MaterialTheme.colorScheme.primary else Color.Gray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SubscriptionTiersList(
    modifier: Modifier = Modifier,
    uiState: SubscriptionUiState,
    onTierSelected: (SubscriptionTier) -> Unit
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Available Plans",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(start = 16.dp, bottom = 16.dp)
            )
        }
        items(uiState.availableTiers) { tier ->
            SubscriptionTierCard(
                tier = tier,
                isSelected = uiState.tier == tier,
                isActive = uiState.status?.isActive ?: false,
                transition = updateTransition(uiState.tier, label = "tier"),
                onTierSelected = onTierSelected
            )
        }
    }
}