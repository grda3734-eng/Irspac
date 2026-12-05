package com.reza.irspace.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.reza.irspace.data.settings.AppAppearance

private val darkScheme = darkColorScheme(
    primary=SpaceBlue, onPrimary=Color.White, primaryContainer=Color(0xFF202B4B),
    onPrimaryContainer=SpaceText, secondary=SpaceCyan, background=SpaceBg,
    onBackground=SpaceText, surface=SpaceSurface, onSurface=SpaceText,
    surfaceVariant=SpaceSurface2, onSurfaceVariant=SpaceMuted,
    outline=SpaceOutline, error=SpaceDanger
)
private val lightScheme = lightColorScheme(
    primary=Color(0xFF3659C9), onPrimary=Color.White,
    primaryContainer=Color(0xFFDCE4FF), onPrimaryContainer=Color(0xFF101B45),
    secondary=Color(0xFF365F9D), background=Color(0xFFF7F8FC),
    onBackground=Color(0xFF171923), surface=Color.White,
    onSurface=Color(0xFF171923), surfaceVariant=Color(0xFFEDEFF5),
    onSurfaceVariant=Color(0xFF555B69), outline=Color(0xFFD3D7E0),
    error=Color(0xFFBA1A1A)
)

@Composable
fun IRSpaceTheme(
    appearance: AppAppearance = AppAppearance.SYSTEM,
    content: @Composable () -> Unit
) {
    val dark = when (appearance) {
        AppAppearance.DARK -> true
        AppAppearance.LIGHT -> false
        AppAppearance.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
    }
    MaterialTheme(colorScheme=if (dark) darkScheme else lightScheme, typography=IRSpaceTypography, content=content)
}
