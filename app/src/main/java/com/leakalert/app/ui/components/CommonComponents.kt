package com.leakalert.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.leakalert.app.data.SensorStatus
import com.leakalert.app.ui.theme.LocalIsDarkTheme
import com.leakalert.app.ui.theme.StatusGray
import com.leakalert.app.ui.theme.StatusGrayBg
import com.leakalert.app.ui.theme.StatusGrayBgDark
import com.leakalert.app.ui.theme.StatusGreen
import com.leakalert.app.ui.theme.StatusGreenBg
import com.leakalert.app.ui.theme.StatusGreenBgDark
import com.leakalert.app.ui.theme.StatusRed
import com.leakalert.app.ui.theme.StatusRedBg
import com.leakalert.app.ui.theme.StatusRedBgDark
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CleanCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    textColor: Color,
    backgroundColor: Color,
    dotColor: Color = textColor
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = backgroundColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = textColor,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun SensorStatusBadge(status: SensorStatus) {
    val isDark = LocalIsDarkTheme.current
    when (status) {
        SensorStatus.ACTIVE -> StatusPill(
            text = "Active",
            textColor = StatusGreen,
            backgroundColor = if (isDark) StatusGreenBgDark else StatusGreenBg
        )
        SensorStatus.INACTIVE -> StatusPill(
            text = "Inactive",
            textColor = if (isDark) Color(0xFFCBD5E1) else StatusGray,
            backgroundColor = if (isDark) StatusGrayBgDark else StatusGrayBg
        )
        SensorStatus.LEAK_DETECTED -> StatusPill(
            text = "Leak Detected",
            textColor = if (isDark) Color(0xFFFCA5A5) else StatusRed,
            backgroundColor = if (isDark) StatusRedBgDark else StatusRedBg,
            dotColor = StatusRed
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (trailing != null) {
            trailing()
        }
    }
}

fun formatTimestamp(millis: Long): String {
    val sdf = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
    return sdf.format(Date(millis))
}

fun formatShortTime(millis: Long): String {
    val sdf = SimpleDateFormat("hh:mm:ss a", Locale.getDefault())
    return sdf.format(Date(millis))
}
