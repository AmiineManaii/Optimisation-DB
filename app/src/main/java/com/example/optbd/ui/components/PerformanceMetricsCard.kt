package com.example.optbd.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.optbd.utils.PerformanceMetrics

@Composable
fun PerformanceMetricsCard(
    metrics: PerformanceMetrics?,
    isOptimized: Boolean,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = if (metrics != null) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "progress_animation"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = if (isOptimized) listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                        ) else listOf(
                            MaterialTheme.colorScheme.errorContainer,
                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header with status badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isOptimized)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.error
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = if (isOptimized)
                                    MaterialTheme.colorScheme.onPrimary
                                else
                                    MaterialTheme.colorScheme.onError,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Métriques de Performance",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isOptimized)
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                else
                                    MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isOptimized) "Mode optimisé actif" else "Mode standard actif",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isOptimized)
                                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                else
                                    MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.7f)
                            )
                        }
                    }


                }
                Spacer(modifier = Modifier.height(20.dp))

                StatusBadge(isOptimized = isOptimized)

                if (metrics != null) {
                    Spacer(modifier = Modifier.height(20.dp))

                    // Metrics Grid
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AnimatedMetricRow(
                            icon = Icons.Default.PlayArrow,
                            label = "Temps de chargement",
                            value = "${metrics.loadTimeMs} ms",
                            isOptimized = isOptimized,
                            progress = animatedProgress,
                            delay = 0
                        )

                        AnimatedMetricRow(
                            icon = Icons.Default.Info,
                            label = "Mémoire utilisée",
                            value = String.format("%.2f MB", metrics.memoryUsedMb),
                            isOptimized = isOptimized,
                            progress = animatedProgress,
                            delay = 100
                        )

                        AnimatedMetricRow(
                            icon = Icons.Default.Info,
                            label = "Éléments chargés",
                            value = "${metrics.itemsLoaded}",
                            isOptimized = isOptimized,
                            progress = animatedProgress,
                            delay = 200
                        )
                    }

                    // Performance indicator
                    Spacer(modifier = Modifier.height(16.dp))
                    PerformanceIndicator(
                        loadTime = metrics.loadTimeMs,
                        isOptimized = isOptimized
                    )
                } else {
                    Spacer(modifier = Modifier.height(16.dp))
                    EmptyMetricsState(isOptimized = isOptimized)
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(isOptimized: Boolean) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isOptimized)
            MaterialTheme.colorScheme.primary
        else
            MaterialTheme.colorScheme.error
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isOptimized) "✓" else "✗",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isOptimized)
                    MaterialTheme.colorScheme.onPrimary
                else
                    MaterialTheme.colorScheme.onError
            )
            Text(
                text = if (isOptimized) "OPTIMISÉ" else "NON OPTIMISÉ",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (isOptimized)
                    MaterialTheme.colorScheme.onPrimary
                else
                    MaterialTheme.colorScheme.onError
            )
        }
    }
}

@Composable
private fun AnimatedMetricRow(
    icon: ImageVector,
    label: String,
    value: String,
    isOptimized: Boolean,
    progress: Float,
    delay: Int
) {
    val animatedValue by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(
            durationMillis = 500,
            delayMillis = delay,
            easing = FastOutSlowInEasing
        ),
        label = "metric_animation"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = animatedValue
                translationX = (1f - animatedValue) * 50f
            },
        shape = RoundedCornerShape(16.dp),
        color = if (isOptimized)
            MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
        else
            MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isOptimized)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = if (isOptimized)
                        MaterialTheme.colorScheme.onPrimaryContainer
                    else
                        MaterialTheme.colorScheme.onErrorContainer
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isOptimized)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.error
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isOptimized)
                        MaterialTheme.colorScheme.onPrimary
                    else
                        MaterialTheme.colorScheme.onError,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun PerformanceIndicator(
    loadTime: Long,
    isOptimized: Boolean
) {
    val performanceLevel = when {
        loadTime < 100 -> "Excellent"
        loadTime < 500 -> "Bon"
        loadTime < 1000 -> "Moyen"
        else -> "Lent"
    }

    val indicatorColor = when {
        loadTime < 100 -> Color(0xFF4CAF50)
        loadTime < 500 -> Color(0xFF8BC34A)
        loadTime < 1000 -> Color(0xFFFFC107)
        else -> Color(0xFFF44336)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = indicatorColor.copy(alpha = 0.2f)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(indicatorColor)
            )
            Text(
                text = "Performance: $performanceLevel",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = if (isOptimized)
                    MaterialTheme.colorScheme.onPrimaryContainer
                else
                    MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}

@Composable
private fun EmptyMetricsState(isOptimized: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "📊",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Cliquez sur 'Charger les données' pour voir les métriques",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = if (isOptimized)
                    MaterialTheme.colorScheme.onPrimaryContainer
                else
                    MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}