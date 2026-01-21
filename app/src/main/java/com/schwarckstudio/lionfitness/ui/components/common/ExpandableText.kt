package com.schwarckstudio.lionfitness.ui.components.common

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography

@Composable
fun ExpandableText(
    text: String,
    modifier: Modifier = Modifier,
    minimizedMaxLines: Int = 3,
    style: TextStyle = LionTypography.bodyMedium,
    color: Color = LionTheme.colors.TextSecondary
) {
    var expanded by remember { mutableStateOf(false) }
    var hasVisualOverflow by remember { mutableStateOf(false) }
    
    // Only show if there is text
    if (text.isBlank()) return

    Column(
        modifier = modifier.animateContentSize()
    ) {
        Text(
            text = text,
            maxLines = if (expanded) Int.MAX_VALUE else minimizedMaxLines,
            overflow = TextOverflow.Ellipsis,
            style = style,
            color = color,
            onTextLayout = { result ->
                // Update overflow state only when collapsed to detect if we need the button.
                // When expanded, we keep the previous state (or assume clickable if it was overflowing)
                // However, to handle dynamic text changes correctly, we might want to check
                // "if it WOULD overflow". But simpler logic:
                if (!expanded) {
                    hasVisualOverflow = result.hasVisualOverflow
                }
            }
        )

        // Show button if we detected overflow, or if currently expanded (to allow collapsing)
        if (hasVisualOverflow || expanded) {
            Text(
                text = if (expanded) "Ver menos" else "Ver más", // Could use stringResource
                style = LionTypography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = LionTheme.colors.AccentBlue,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .clickable { expanded = !expanded }
            )
        }
    }
}
