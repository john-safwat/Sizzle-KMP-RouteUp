package com.route.sizzle.features.meals.presentation.composables

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.route.sizzle.core.theme.AppColors
import org.jetbrains.compose.resources.painterResource
import sizzle.shared.generated.resources.Res
import sizzle.shared.generated.resources.ic_route_logo

private val HeaderShape = RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp)
private val RibbonAccentBlue = Color(0xFF3B82F6).copy(alpha = 0.22f)
private val RibbonSoftWhite = Color.White.copy(alpha = 0.06f)

@Composable
fun HeaderCard(
    paddingValues: PaddingValues,
    badgeText: String = "RECIPE FINDER",
    title: String = "What's cooking today?",
    subtitle: String = "Browse handpicked dishes by category",
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(HeaderShape)
            .background(AppColors.HeaderGradient)
            .drawBehind {
                val ribbonHeight = size.height + 140.dp.toPx()
                val ribbonTop = -44.dp.toPx()

                val ribbon1Width = 72.dp.toPx()
                val ribbon1Left = size.width - 42.dp.toPx() - ribbon1Width
                rotate(
                    degrees = 24f,
                    pivot = Offset(ribbon1Left + ribbon1Width / 2f, ribbonTop + ribbonHeight / 2f),
                ) {
                    drawRect(
                        color = RibbonSoftWhite,
                        topLeft = Offset(ribbon1Left, ribbonTop),
                        size = Size(ribbon1Width, ribbonHeight),
                    )
                }

                val ribbon2Width = 44.dp.toPx()
                val ribbon2Left = size.width + 20.dp.toPx() - ribbon2Width
                rotate(
                    degrees = 24f,
                    pivot = Offset(ribbon2Left + ribbon2Width / 2f, ribbonTop + ribbonHeight / 2f),
                ) {
                    drawRect(
                        color = RibbonAccentBlue,
                        topLeft = Offset(ribbon2Left, ribbonTop),
                        size = Size(ribbon2Width, ribbonHeight),
                    )
                }
            }
            .padding(
                top = paddingValues.calculateTopPadding() + 20.dp,
                start = 20.dp,
                end = 20.dp,
                bottom = 20.dp,
            ),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(Res.drawable.ic_route_logo),
                    contentDescription = "ROUTE",
                    modifier = Modifier.height(28.dp),
                    contentScale = ContentScale.FillHeight,
                )

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.22f),
                            shape = CircleShape,
                        )
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            lineHeight = 12.sp,
                        ),
                        color = AppColors.Ice,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 20.sp,
                    lineHeight = 24.sp,
                    letterSpacing = (-0.4).sp,
                ),
                color = AppColors.Surface,
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 18.sp,
                ),
                color = AppColors.HeaderSubtitle,
            )
        }
    }
}
