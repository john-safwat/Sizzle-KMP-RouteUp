package com.route.sizzle.features.meals.presentation.composables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.route.sizzle.core.theme.AppColors
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun RouteToast(
    message: String,
    icon: DrawableResource,
    iconTint: Color? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = CircleShape,
        color = AppColors.RouteDeep,
        border = BorderStroke(
            width = 1.dp,
            color = AppColors.FocusHalo.copy(alpha = 0.25f),
        ),
        modifier = modifier
            .height(38.dp)
            .shadow(
                elevation = 10.dp,
                shape = CircleShape,
                ambientColor = AppColors.RouteDeep.copy(alpha = 0.32f),
                spotColor = AppColors.RouteDeep.copy(alpha = 0.32f),
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 16.dp),
        ) {
            Image(
                painter = painterResource(icon),
                contentDescription = null,
                colorFilter = iconTint?.let { ColorFilter.tint(it) },
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 16.sp,
                ),
                color = AppColors.Surface,
                maxLines = 1,
            )
        }
    }
}
