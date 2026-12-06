package com.example.emptyandroidproject.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.emptyandroidproject.R

/** A rounded tile holding a tinted icon, as used for starter cards and the logo. */
@Composable
fun IconTile(
  @DrawableRes icon: Int,
  modifier: Modifier = Modifier,
  size: Dp = 36.dp,
  iconSize: Dp = 18.dp,
  container: Color = MaterialTheme.colorScheme.primaryContainer,
  content: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
  Box(
    modifier = modifier
      .size(size)
      .background(container, RoundedCornerShape(size / 3)),
    contentAlignment = Alignment.Center,
  ) {
    Icon(painterResource(icon), contentDescription = null, tint = content, modifier = Modifier.size(iconSize))
  }
}

/** Plain top bar on the page ground, with an optional back button. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
  title: @Composable () -> Unit,
  onBack: (() -> Unit)? = null,
) {
  TopAppBar(
    title = title,
    navigationIcon = {
      if (onBack != null) {
        IconButton(onClick = onBack) {
          Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "Back")
        }
      }
    },
    colors = TopAppBarDefaults.topAppBarColors(
      containerColor = MaterialTheme.colorScheme.background,
      scrolledContainerColor = MaterialTheme.colorScheme.background,
    ),
  )
}

/** Small muted heading above a field or section ("Prompt", "Reply"). */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
  Text(
    text = text,
    style = MaterialTheme.typography.labelLarge,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier = modifier,
  )
}

/** A pulsing grey bar used as a loading placeholder. */
@Composable
fun SkeletonLine(fraction: Float, modifier: Modifier = Modifier, height: Dp = 12.dp) {
  val transition = rememberInfiniteTransition(label = "skeleton")
  val alpha by transition.animateFloat(
    initialValue = 1f,
    targetValue = 0.45f,
    animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
    label = "skeletonAlpha",
  )
  Box(
    modifier = modifier
      .fillMaxWidth(fraction)
      .height(height)
      .alpha(alpha)
      .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(height / 2)),
  )
}
