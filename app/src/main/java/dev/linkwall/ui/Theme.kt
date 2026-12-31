package dev.linkwall.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF14213D)
private val Paper = Color(0xFFF4F1EA)
private val Vermilion = Color(0xFFC23F1B)
private val SoftVermilion = Color(0xFFFFB59F)

/** 정하지 않은 색은 Material 기본 연보라로 채워지므로, 화면에 쓰이는 역할을 모두 정한다. */
private val LightColors = lightColorScheme(
    primary = Vermilion,
    onPrimary = Color.White,
    secondaryContainer = Color(0xFFF3D8CC),
    onSecondaryContainer = Navy,
    background = Paper,
    onBackground = Navy,
    surface = Paper,
    onSurface = Navy,
    surfaceVariant = Color(0xFFE9E4D9),
    onSurfaceVariant = Color(0xFF565C6B),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFCFAF6),
    surfaceContainer = Color(0xFFFCFAF6),
    surfaceContainerHigh = Color(0xFFFCFAF6),
    surfaceContainerHighest = Color(0xFFE9E4D9),
    outline = Color(0xFF85837E),
    outlineVariant = Color(0xFFDAD5C9),
    inverseSurface = Navy,
    inverseOnSurface = Paper,
    inversePrimary = SoftVermilion,
    tertiaryContainer = Color(0xFFF3D8CC),
    onTertiaryContainer = Navy,
    primaryContainer = Color(0xFFF3D8CC),
    onPrimaryContainer = Navy,
)
private val DarkColors = darkColorScheme(
    primary = SoftVermilion,
    onPrimary = Navy,
    secondaryContainer = Color(0xFF5A3A36),
    onSecondaryContainer = Paper,
    background = Color(0xFF10151F),
    onBackground = Paper,
    surface = Color(0xFF10151F),
    onSurface = Paper,
    surfaceVariant = Color(0xFF2A303C),
    onSurfaceVariant = Color(0xFFB4B6BC),
    surfaceContainerLowest = Color(0xFF0B0F17),
    surfaceContainerLow = Color(0xFF1A202B),
    surfaceContainer = Color(0xFF1A202B),
    surfaceContainerHigh = Color(0xFF1F2632),
    surfaceContainerHighest = Color(0xFF2A303C),
    outline = Color(0xFF8B8E96),
    outlineVariant = Color(0xFF343B48),
    inverseSurface = Paper,
    inverseOnSurface = Navy,
    inversePrimary = Vermilion,
    tertiaryContainer = Color(0xFF5A3A36),
    onTertiaryContainer = Paper,
    primaryContainer = Color(0xFF5A3A36),
    onPrimaryContainer = Paper,
)

private val WordKeepingLineBreak = LineBreak.Paragraph.copy(wordBreak = LineBreak.WordBreak.Phrase)

/** 휴대폰 언어와 상관없이 한국어 규칙으로, 되도록 단어 사이에서 줄을 바꾼다. */
private fun koreanStyle(size: TextUnit, lineHeight: TextUnit, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontSize = size,
    lineHeight = lineHeight,
    fontWeight = weight,
    lineBreak = WordKeepingLineBreak,
    localeList = LocaleList("ko-KR"),
)

/** 한글은 획이 빽빽해 제목은 굵게, 본문은 줄 간격을 넉넉하게 둔다. */
private val KoreanTypography = Typography(
    headlineMedium = koreanStyle(28.sp, 36.sp, FontWeight.Bold),
    headlineSmall = koreanStyle(24.sp, 32.sp, FontWeight.Medium),
    titleLarge = koreanStyle(20.sp, 28.sp, FontWeight.Bold),
    titleMedium = koreanStyle(16.sp, 24.sp, FontWeight.Bold),
    bodyLarge = koreanStyle(16.sp, 24.sp),
    bodyMedium = koreanStyle(14.sp, 22.sp),
    bodySmall = koreanStyle(13.sp, 20.sp),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

@Composable
fun LinkWallTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        typography = KoreanTypography,
        shapes = AppShapes,
        content = content,
    )
}
