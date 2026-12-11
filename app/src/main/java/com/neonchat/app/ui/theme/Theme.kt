package com.neonchat.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val PureBlack = Color(0xFF111B21)
val PureWhite = Color(0xFFFFFFFF)
val WhatsAppGreen = Color(0xFF00A884)
val WhatsAppDarkGreen = Color(0xFF008069)
val LightSentBubble = Color(0xFFDCF8C6)
val LightReceivedBubble = Color(0xFFFFFFFF)
val DarkSentBubble = Color(0xFF005C4B)
val DarkReceivedBubble = Color(0xFF202C33)
val LightWallpaperBg = Color(0xFFE5DDD5)
val DarkWallpaperBg = Color(0xFF0B141A)
val VerifiedBlue = Color(0xFF34B7F1)
val MutedTickGray = Color(0xFF667781)
val MutedDarkTickGray = Color(0xFF8696A0)
val BlockedLightBg = Color(0xFFFFFFFF)
val BlockedDarkBg = Color(0xFF1F2C34)
val DangerRed = Color(0xFFD93025)
val EmeraldAccent = Color(0xFF25D366)

val LocalIsLightTheme = staticCompositionLocalOf { true }

data class NeonChatPalette(
    val sentBubble: Color,
    val receivedBubble: Color,
    val sentText: Color,
    val receivedText: Color,
    val secondaryText: Color,
    val wallpaperBackground: Color,
    val doodleStroke: Color,
    val iconTint: Color,
    val verifiedBlue: Color,
    val tickMuted: Color,
    val blockedStripBg: Color,
    val callBannerBg: Color,
    val topBarActionBg: Color
)

val LocalNeonChatPalette = staticCompositionLocalOf {
    NeonChatPalette(
        sentBubble = LightSentBubble,
        receivedBubble = LightReceivedBubble,
        sentText = PureBlack,
        receivedText = PureBlack,
        secondaryText = MutedTickGray,
        wallpaperBackground = LightWallpaperBg,
        doodleStroke = Color(0xFFCBBFB2),
        iconTint = Color(0xFF000000),
        verifiedBlue = VerifiedBlue,
        tickMuted = MutedTickGray,
        blockedStripBg = BlockedLightBg,
        callBannerBg = Color(0xFFF0F2F5),
        topBarActionBg = Color(0xFFE9EDEF)
    )
}

private val LightColorScheme = lightColorScheme(
    primary = WhatsAppDarkGreen,
    onPrimary = PureWhite,
    primaryContainer = LightSentBubble,
    onPrimaryContainer = PureBlack,
    secondary = WhatsAppGreen,
    onSecondary = PureWhite,
    background = Color(0xFFF7F8FA),
    onBackground = PureBlack,
    surface = PureWhite,
    onSurface = PureBlack,
    surfaceVariant = Color(0xFFF0F2F5),
    onSurfaceVariant = MutedTickGray,
    outline = Color(0xFFD1D7DB),
    error = DangerRed,
    onError = PureWhite
)

private val DarkColorScheme = darkColorScheme(
    primary = WhatsAppGreen,
    onPrimary = PureBlack,
    primaryContainer = DarkSentBubble,
    onPrimaryContainer = PureWhite,
    secondary = EmeraldAccent,
    onSecondary = PureBlack,
    background = DarkWallpaperBg,
    onBackground = PureWhite,
    surface = Color(0xFF111B21),
    onSurface = PureWhite,
    surfaceVariant = Color(0xFF202C33),
    onSurfaceVariant = MutedDarkTickGray,
    outline = Color(0xFF2A3942),
    error = DangerRed,
    onError = PureWhite
)

private val NeonTypography = Typography(
    headlineSmall = TextStyle(
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 20.sp
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 19.sp
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.Normal
    )
)

@Composable
fun NeonChatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val isLight = !darkTheme
    val colorScheme = if (isLight) LightColorScheme else DarkColorScheme
    val palette = if (isLight) {
        NeonChatPalette(
            sentBubble = LightSentBubble,
            receivedBubble = LightReceivedBubble,
            sentText = PureBlack,
            receivedText = PureBlack,
            secondaryText = MutedTickGray,
            wallpaperBackground = LightWallpaperBg,
            doodleStroke = Color(0xFFC5B7A8),
            iconTint = Color(0xFF000000),
            verifiedBlue = VerifiedBlue,
            tickMuted = MutedTickGray,
            blockedStripBg = BlockedLightBg,
            callBannerBg = Color(0xFFF0F2F5),
            topBarActionBg = Color(0xFFE9EDEF)
        )
    } else {
        NeonChatPalette(
            sentBubble = DarkSentBubble,
            receivedBubble = DarkReceivedBubble,
            sentText = PureWhite,
            receivedText = PureWhite,
            secondaryText = MutedDarkTickGray,
            wallpaperBackground = DarkWallpaperBg,
            doodleStroke = Color(0xFF1B2B34),
            iconTint = PureWhite,
            verifiedBlue = VerifiedBlue,
            tickMuted = MutedDarkTickGray,
            blockedStripBg = BlockedDarkBg,
            callBannerBg = Color(0xFF182229),
            topBarActionBg = Color(0xFF202C33)
        )
    }

    CompositionLocalProvider(
        LocalIsLightTheme provides isLight,
        LocalNeonChatPalette provides palette
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NeonTypography,
            content = content
        )
    }
}
