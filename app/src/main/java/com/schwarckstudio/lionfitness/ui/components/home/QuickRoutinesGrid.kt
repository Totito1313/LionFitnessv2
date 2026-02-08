package com.schwarckstudio.lionfitness.ui.components.home

import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Pool
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme.colors

/**
 * Quick Routines Grid
 * Based on Figma node 4:1248 "Larger chips"
 * Grid of small cards for quick routine access
 */

// Samsung Icon Paths
object SamsungQuickRoutineIcons {
    const val Running = "M9.49358 9.4572C9.87058 9.4392 10.2496 9.49121 10.5636 9.67721L20.6466 16.3622C20.9966 16.5512 21.2346 16.8982 21.2816 17.2912C21.3626 17.9602 20.8846 18.5702 20.2166 18.6502C19.9456 18.6842 19.6786 18.6272 19.4446 18.4852L13.3886 14.4872L12.4146 16.1042L15.0846 16.8192C15.5326 16.9672 15.8586 17.3652 15.9156 17.8332C15.9956 18.5012 15.5166 19.1102 14.8486 19.1912C14.6626 19.2142 14.4766 19.1932 14.2896 19.1282L10.4086 18.0622C9.90158 17.9122 9.52258 17.5512 9.36858 17.0702C9.21458 16.5902 9.31058 16.0742 9.63858 15.6502L11.3166 13.0832L9.89858 12.1232L7.56658 13.7252C7.10258 14.0532 6.82058 14.2472 6.37958 14.3082L6.35258 14.3112C5.91958 14.3632 5.47258 14.2382 5.12158 13.9632L3.32558 12.4562C2.98758 12.1532 2.78758 11.9172 2.71958 11.3782C2.63358 10.6982 3.10158 10.2392 3.68058 10.2422C4.32858 10.2462 4.32758 10.3442 4.74158 10.5382L6.07658 11.6862L8.24858 10.1042C8.76358 9.71421 9.12958 9.4752 9.49358 9.4572ZM13.4701 6.9966C13.8741 6.7466 14.3961 6.7416 14.7631 6.9836C15.1351 7.2276 15.3271 7.67561 15.2661 8.15061L14.7331 10.6736L10.9601 8.3776L13.4701 6.9966ZM7.48948 4.7998C8.59548 4.7998 9.49548 5.7008 9.49548 6.8078C9.49548 7.9118 8.59548 8.8108 7.48948 8.8108C6.38448 8.8108 5.48348 7.9118 5.48348 6.8078C5.48348 5.7008 6.38448 4.7998 7.48948 4.7998Z"
    const val EnergyScore = "M7.45375 13.1029C5.99692 12.3805 5.10809 11.1482 4.16981 10.9136C3.8386 10.8308 3.43636 10.8751 3.23153 11.1482C3.02672 11.4213 3.03578 11.885 3.23154 12.1646C3.77885 12.9465 5.0526 13.9737 6.51548 14.9794C7.60844 15.7308 9.38913 16.6167 9.79396 16.8152C9.84595 16.8407 9.87899 16.8921 9.88117 16.95L10.0283 20.8495C10.0315 20.9335 10.1005 21 10.1846 21H15.0436C15.1278 21 15.1969 20.9333 15.1999 20.8492L15.3477 16.7099C15.3497 16.655 15.3801 16.6052 15.4281 16.5785C15.772 16.3868 17.1871 15.591 18.0875 14.9794C19.6142 13.9425 21.2151 13.1029 21.7624 12.0082C21.9399 11.6532 21.9997 11.31 21.7624 10.9918C21.501 10.6413 20.9717 10.7013 20.5896 10.9136C19.8859 11.3047 18.664 12.5526 17.2274 13.2593C15.5188 14.0998 13.0878 14.5834 12.6186 14.5834C12.1867 14.5867 9.30632 14.0215 7.45375 13.1029ZM14.8817 11.4609C14.8817 12.7132 13.8665 13.7284 12.6142 13.7284C11.3619 13.7284 10.3468 12.7132 10.3468 11.4609C10.3468 10.2086 11.3619 9.19342 12.6142 9.19342C13.8665 9.19342 14.8817 10.2086 14.8817 11.4609ZM11.7542 2.86008C11.7542 2.38507 12.1392 2 12.6142 2C13.0893 2 13.4743 2.38507 13.4743 2.86008V4.26749C13.4743 4.7425 13.0893 5.12757 12.6142 5.12757C12.1392 5.12757 11.7542 4.7425 11.7542 4.26749V2.86008ZM16.4851 3.70282C16.821 3.36694 17.3655 3.36694 17.7014 3.70282C18.0373 4.0387 18.0373 4.58328 17.7014 4.91916L16.7062 5.91435C16.3704 6.25023 15.8258 6.25023 15.4899 5.91435C15.154 5.57847 15.154 5.03389 15.4899 4.69801L16.4851 3.70282ZM8.59695 3.70282C8.26107 3.36694 7.7165 3.36694 7.38061 3.70282C7.04473 4.0387 7.04473 4.58328 7.38061 4.91916L8.3758 5.91435C8.71168 6.25023 9.25626 6.25023 9.59214 5.91435C9.92803 5.57847 9.92803 5.03389 9.59214 4.69801L8.59695 3.70282ZM19.0889 7.3374C19.5478 7.21446 20.0194 7.48675 20.1423 7.94557C20.2653 8.4044 19.993 8.87601 19.5342 8.99895L18.1747 9.36322C17.7159 9.48616 17.2443 9.21387 17.1213 8.75505C16.9984 8.29622 17.2707 7.82461 17.7295 7.70167L19.0889 7.3374ZM5.9931 7.3374C5.53427 7.21446 5.06266 7.48675 4.93972 7.94557C4.81678 8.4044 5.08906 8.87601 5.54789 8.99895L6.90734 9.36322C7.36616 9.48616 7.83778 9.21387 7.96072 8.75505C8.08366 8.29622 7.81138 7.82461 7.35255 7.70167L5.9931 7.3374Z"
    const val FolderRoot = "M20.097 8.99363C20.58 8.99363 20.972 9.38553 20.972 9.86863V16.1835C20.972 18.1826 19.3459 19.8085 17.347 19.8085H7.84095C7.35795 19.8085 6.96595 19.4175 6.96595 18.9335C6.96595 18.4506 7.35795 18.0585 7.84095 18.0585H17.347C18.381 18.0585 19.222 17.2185 19.222 16.1835V9.86863C19.222 9.38553 19.614 8.99363 20.097 8.99363ZM8.20905 4.19153C8.50795 4.19153 8.91795 4.37053 9.12095 4.58943L10.55 5.91343C10.753 6.13253 10.8511 6.18843 11.1501 6.18843H15.456C16.5951 6.18843 17.528 7.12143 17.528 8.26053V14.9135C17.528 15.7374 16.8531 16.4135 16.028 16.4135H5.09905C3.96005 16.4135 3.02795 15.4804 3.02795 14.3414V6.26353C3.02795 5.12343 3.96005 4.19153 5.09905 4.19153H8.20905Z"
}

data class QuickRoutineItem(
    val id: String = "", // Added ID for navigation
    val title: String,
    val iconKey: String? = null, // Added iconKey for correct icon rendering
    val iconPath: String? = null,
    val iconVector: ImageVector? = null,
    val count: Int? = null,
    val color: Color = Color.Unspecified,
    val isRecommendation: Boolean = false
)

@Composable
fun QuickRoutinesGrid(
    items: List<QuickRoutineItem>,
    title: String = "Rutinas favoritas",
    emptyStateText: String = "No tienes rutinas favoritas",
    emptyStateButtonText: String = "Seleccionar",
    onItemClick: (QuickRoutineItem) -> Unit = {},
    onCreateClick: () -> Unit = {},
    onSeeAllClick: () -> Unit = {},
    onEmptyStateClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    


    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Section title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = colors.TextPrimary,
                modifier = Modifier.padding(start = 0.dp)
            )
            
            // Optional: If recommendations are shown, maybe show a "Create" text button here?

        }
        
        // Grid Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = colors.CardBackground, // Blur bg
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(10.dp)
        ) {
            if (items.isEmpty()) {
                // Empty State (True empty, case should be covered by ViewModel returning recommendations)
                // But just in case
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FitnessCenter, 
                        contentDescription = null,
                        tint = colors.TextSecondary.copy(alpha = 0.5f),
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = emptyStateText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.TextSecondary
                    )
                     // Action Buttons Row
                     Row(
                         horizontalArrangement = Arrangement.spacedBy(12.dp),
                         verticalAlignment = Alignment.CenterVertically
                     ) {
                         // Action Button (Filled/Primary Style)
                         Box(
                             modifier = Modifier
                                 .height(36.dp)
                                 .clip(RoundedCornerShape(50))
                                 .background(colors.AccentUser)
                                 .clickable { onEmptyStateClick() }
                                 .padding(horizontal = 16.dp),
                             contentAlignment = Alignment.Center
                         ) {
                              Text(
                                 text = emptyStateButtonText,
                                 style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                 color = Color.White
                              )
                         }
                     }
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    // Recommendation Header Message


                    val chunkedItems = items.chunked(3)
                    chunkedItems.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { item ->
                                QuickRoutineCard(
                                    item = item,
                                    onClick = { onItemClick(item) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            // Fill empty space if row is incomplete
                            repeat(3 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickRoutineCard(
    item: QuickRoutineItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconColor = colors.AccentUser
    Box(
        modifier = modifier
            .height(84.dp)
            .background(colors.Surface, RoundedCornerShape(23.dp))
            .clip(RoundedCornerShape(23.dp))
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        // Icon top left
        // Icon top left
        // Prioritize iconKey lookup
        val iconResId = item.iconKey?.let { com.schwarckstudio.lionfitness.ui.theme.LionIcons.getDrawableResId(it) }
        
        if (iconResId != null) {
             Icon(
                painter = androidx.compose.ui.res.painterResource(id = iconResId),
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier
                    .size(24.dp)
                    .align(Alignment.TopStart)
            )
        } else if (item.iconPath != null) {
            androidx.compose.foundation.Canvas(modifier = Modifier
                .size(24.dp)
                .align(Alignment.TopStart)) {
                scale(size.width / 24f, size.height / 24f, pivot = androidx.compose.ui.geometry.Offset.Zero) {
                    val path = androidx.compose.ui.graphics.vector.PathParser().parsePathString(item.iconPath).toPath()
                    drawPath(path = path, color = iconColor)
                }
            }
        } else if (item.iconVector != null) {
            Icon(
                imageVector = item.iconVector,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier
                    .size(24.dp)
                    .align(Alignment.TopStart)
            )
        }
        
        // Title bottom left
        Text(
            text = item.title,
            fontSize = 13.sp,
            color = colors.TextPrimary,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 2.dp)
        )
        
        // Count bottom right
        if (item.count != null) {
            Text(
                text = item.count.toString(),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = colors.TextPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 2.dp)
            )
        }
    }
}

@Preview
@Composable
private fun PreviewQuickRoutinesGrid() {
    val items = listOf(
        QuickRoutineItem(id = "1", title = "Piernas", iconPath = SamsungQuickRoutineIcons.Running, color = Color(0xFF30A198)),
        QuickRoutineItem(id = "2", title = "Brazos", iconPath = SamsungQuickRoutineIcons.EnergyScore, color = Color(0xFF30A198)),
        QuickRoutineItem(id = "3", title = "Tren Superior", iconPath = SamsungQuickRoutineIcons.EnergyScore, color = Color(0xFF30A198)),
        QuickRoutineItem(id = "4", title = "Abdomen", iconPath = SamsungQuickRoutineIcons.EnergyScore, color = Color(0xFF30A198)),
        QuickRoutineItem(id = "5", title = "Cardio", iconPath = SamsungQuickRoutineIcons.Running, color = Color(0xFF30A198)),
        QuickRoutineItem(id = "all", title = "Rutinas", iconPath = SamsungQuickRoutineIcons.FolderRoot, count = 1, color = Color(0xFF30A198))
    )
    
    LionFitnessTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.Background)
                .padding(16.dp)
        ) {
            QuickRoutinesGrid(items = items)
        }
    }
}
