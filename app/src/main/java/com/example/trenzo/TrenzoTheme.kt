package com.example.trenzo

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object TrenzoColors {
  val Bg = Color(0xFFFAF7F2)
  val Surface = Color(0xFFFFFFFF)
  val SurfaceAlt = Color(0xFFF3EDE4)
  val SurfaceWarm = Color(0xFFF8F3EC)
  val Border = Color(0xFFE7DDD0)
  val BorderStrong = Color(0xFFD6C7B4)

  val Ink = Color(0xFF171413)
  val InkSecondary = Color(0xFF57504B)
  val InkMuted = Color(0xFF827971)

  val Maroon = Color(0xFF64101F)
  val MaroonDark = Color(0xFF480A15)
  val MaroonSoft = Color(0xFFF6E9EC)
  val MaroonBorder = Color(0xFFD9B0B8)

  val Gold = Color(0xFFC59D45)
  val GoldDeep = Color(0xFF967323)
  val GoldSoft = Color(0xFFFBF4E4)
  val GoldLight = Color(0xFFE2C67C)

  val Success = Color(0xFF166534)
  val SuccessBg = Color(0xFFEBF7EF)
  val Warning = Color(0xFF9A5A00)
  val WarningBg = Color(0xFFFEF4E2)
  val Danger = Color(0xFFB42318)
  val DangerBg = Color(0xFFFDECEB)
  val Info = Color(0xFF1D4ED8)
  val InfoBg = Color(0xFFEBF2FE)
}

private val TrenzoLightScheme = lightColorScheme(
  primary = TrenzoColors.Maroon,
  onPrimary = Color.White,
  primaryContainer = TrenzoColors.MaroonSoft,
  onPrimaryContainer = TrenzoColors.MaroonDark,
  secondary = TrenzoColors.Gold,
  onSecondary = Color(0xFF1A1205),
  secondaryContainer = TrenzoColors.GoldSoft,
  onSecondaryContainer = Color(0xFF3B2D0F),
  background = TrenzoColors.Bg,
  onBackground = TrenzoColors.Ink,
  surface = TrenzoColors.Surface,
  onSurface = TrenzoColors.Ink,
  surfaceVariant = TrenzoColors.SurfaceAlt,
  onSurfaceVariant = TrenzoColors.InkSecondary,
  outline = TrenzoColors.BorderStrong,
  error = TrenzoColors.Danger,
  errorContainer = TrenzoColors.DangerBg,
  onErrorContainer = TrenzoColors.Danger
)

@Composable
fun TrenzoTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = TrenzoLightScheme,
    content = content
  )
}
