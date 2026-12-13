package com.example.emptyandroidproject.ui.roast

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

// The card is always dark, so the shared image looks the same in light and dark mode.
private val Ground = Color(0xFF0B1011)
private val CardColor = Color(0xFF161E20)
private val CodeBg = Color(0xFF0E1415)
private val Ink = Color(0xFFE6EEEE)
private val Muted = Color(0xFF9DB0B2)
private val ScoreRed = Color(0xFFFF5A52)
private val ScoreAmber = Color(0xFFFFB020)
private val ScoreGreen = Color(0xFF3DDC84)

/** Red for 0-4, amber for 5-7, green for 8-10. */
fun scoreColor(score: Int): Color = when {
  score <= 4 -> ScoreRed
  score <= 7 -> ScoreAmber
  else -> ScoreGreen
}

private val mono = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp, lineHeight = 19.sp)

/**
 * The shareable card. [modifier] is applied to an opaque outer frame, so a graphics layer
 * recorded on it captures the whole card with no transparent corners.
 */
@Composable
fun RoastCard(
  code: String,
  result: RoastResult,
  plainReply: String,
  onCountUpFinished: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.background(Ground).padding(12.dp)) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(CardColor, RoundedCornerShape(20.dp))
        .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Text(
        text = code,
        style = mono,
        color = Muted,
        maxLines = 6,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
          .fillMaxWidth()
          .background(CodeBg, RoundedCornerShape(12.dp))
          .padding(12.dp),
      )

      if (result.isEmpty) {
        // No labels found: show the reply as it came.
        Text(plainReply.trim(), color = Ink, fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
      } else {
        result.roast?.let {
          Text(it, color = Ink, fontSize = 24.sp, lineHeight = 31.sp, fontWeight = FontWeight.ExtraBold)
        }
        result.fix?.let {
          Text(
            text = it,
            style = mono,
            color = Ink,
            modifier = Modifier
              .fillMaxWidth()
              .background(CodeBg, RoundedCornerShape(12.dp))
              .padding(12.dp),
          )
        }
      }

      Score(result.score, onCountUpFinished)

      Text(
        "Roasted by my own AI app · #31DaysOfAndroidAI",
        color = Muted,
        fontSize = 11.sp,
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}

/** Huge number that counts up from 0; the colour follows the number as it climbs. */
@Composable
private fun Score(score: Int?, onFinished: () -> Unit) {
  val shown = remember(score) { Animatable(0f) }
  LaunchedEffect(score) {
    if (score != null) shown.animateTo(score.toFloat(), tween(durationMillis = 1200))
    onFinished()
  }
  if (score == null) return
  val value = shown.value.roundToInt()
  Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.fillMaxWidth()) {
    Text(value.toString(), color = scoreColor(value), fontSize = 96.sp, lineHeight = 96.sp, fontWeight = FontWeight.Black)
    Text("/10", color = Muted, fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp, bottom = 12.dp))
  }
}

@Preview
@Composable
private fun RoastCardPreview() {
  RoastCard(
    code = "val name = user!!.profile!!.name!!",
    result = parseRoast(
      "Roast: Three !! in one line. That's not null safety, that's a trust exercise.\n" +
        "Fix: val name = user?.profile?.name ?: \"Guest\"\nScore: 2/10",
    ),
    plainReply = "",
    onCountUpFinished = {},
  )
}
