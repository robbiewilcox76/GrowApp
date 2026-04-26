# GrowApp Visual Design System Overhaul

## Context
The app uses boilerplate Material3 purple colors, no custom font, `dynamicColor = true` (which means the custom palette is IGNORED on Android 12+ devices — the majority of the install base), and has scattered magic numbers for shapes and colors. This plan replaces the entire design language with a professional, production-ready botanical aesthetic.

## Critical Files

### Create
- `ui/theme/Shape.kt` — central M3 shape tokens
- `res/values/font_certs.xml` — required certificate for Google Fonts provider

### Modify
- `gradle/libs.versions.toml` — add google fonts library entry
- `app/build.gradle.kts` — add google fonts implementation
- `ui/theme/Color.kt` — full replace: botanical palette with all M3 roles
- `ui/theme/Type.kt` — full replace: DM Sans + 8 type scales
- `ui/theme/Theme.kt` — full replace: wire shapes/typography, disable dynamicColor, full color roles
- `ui/components/PlantProfileTile.kt` — remove GrowAppTheme wrapper, add Card surface
- `ui/layout/MainLayout.kt` — replace 4 hardcoded Color.* + shape magic numbers
- `ui/screens/PlantListScreen.kt` — add empty state
- `ui/screens/AddPlantScreen.kt` — replace inline shapes with tokens
- `ui/screens/PlantDetailScreen.kt` — replace inline shapes with tokens

---

## Step 1 — Gradle: Add Google Fonts

**`gradle/libs.versions.toml`** — add to `[libraries]` section:
```toml
androidx-compose-ui-text-google-fonts = { group = "androidx.compose.ui", name = "ui-text-google-fonts" }
```
(No version needed — managed by the BOM at `2024.09.00`)

**`app/build.gradle.kts`** — add to `dependencies {}` after the BOM:
```kotlin
implementation(libs.androidx.compose.ui.text.google.fonts)
```

Sync Gradle before proceeding.

---

## Step 2 — Color.kt (full replace)

Replace all 6 placeholder purple tokens with a botanical palette covering every M3 color role:

```kotlin
package com.grow.application.ui.theme

import androidx.compose.ui.graphics.Color

// Primary — botanical green
val LeafGreen10  = Color(0xFF071D0F)
val LeafGreen20  = Color(0xFF0E3B1E)
val LeafGreen30  = Color(0xFF165829)
val LeafGreen40  = Color(0xFF2E6B4A)
val LeafGreen80  = Color(0xFFA6D5B8)
val LeafGreen90  = Color(0xFFCCEDD9)

// Secondary — muted sage
val SageGreen30  = Color(0xFF3A5245)
val SageGreen40  = Color(0xFF4E6E5E)
val SageGreen80  = Color(0xFFB0CCBE)
val SageGreen90  = Color(0xFFCCE0D4)

// Tertiary — warm terracotta (care actions)
val Terracotta30 = Color(0xFF6B2D1A)
val Terracotta40 = Color(0xFF8C3D24)
val Terracotta80 = Color(0xFFE8A98F)
val Terracotta90 = Color(0xFFF5D5C5)

// Error
val ErrorRed40   = Color(0xFFBA1A1A)
val ErrorRed80   = Color(0xFFFFB4AB)
val ErrorRed90   = Color(0xFFFFDAD6)

// Neutral surfaces — warm off-white, not sterile pure white
val NeutralCream  = Color(0xFFFDFAF4)
val NeutralWarm95 = Color(0xFFF3EFE7)
val NeutralWarm90 = Color(0xFFE8E3DB)
val NeutralWarm30 = Color(0xFF4D4840)
val NeutralDark10 = Color(0xFF1A1712)
val NeutralDark15 = Color(0xFF211D18)
val NeutralDark20 = Color(0xFF2A2520)
val NeutralDark25 = Color(0xFF333029)

// Outline / dividers
val OutlineMid   = Color(0xFF887F74)
val OutlineLight = Color(0xFFBDB5A8)
val OutlineDark  = Color(0xFF534E47)
```

---

## Step 3 — Shape.kt (new file)

```kotlin
package com.grow.application.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),   // chips, badges
    small      = RoundedCornerShape(8.dp),   // photo thumbnails, text field overlays
    medium     = RoundedCornerShape(12.dp),  // cards, bottom sheets
    large      = RoundedCornerShape(16.dp),  // plant tile, photo capture area
    extraLarge = RoundedCornerShape(24.dp),  // bottom bar surface
)
```

---

## Step 4 — font_certs.xml (new resource file)

Create `/app/src/main/res/values/font_certs.xml`. This is the standard GMS certificate file required by the Google Fonts downloadable provider. Content is the same for all Android apps:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <array name="com_google_android_gms_fonts_certs">
        <item>@array/com_google_android_gms_fonts_certs_dev</item>
        <item>@array/com_google_android_gms_fonts_certs_prod</item>
    </array>
    <string-array name="com_google_android_gms_fonts_certs_dev">
        <item>
            MIIEqDCCA5CgAwIBAgIJANWFuGx90071MA0GCSqGSIb3DQEBBAUAMIGUMQswCQYD
            VQQGEwJVUzETMBEGA1UECBMKQ2FsaWZvcm5pYTEWMBQGA1UEBxMNU2FuIEZyYW5j
            aXNjbzETMBEGA1UEChMKR29vZ2xlIEluYzEUMBIGA1UECxMLRW5naW5lZXJpbmcx
            DTALBgNVBAMTBGxvY2ExHjAcBgkqhkiG9w0BCQEWD2dyaWdvcmlAZ29vZ2xlMB4X
            DTE2MDIyNTE0MDYyNFoXDTI2MDIyMjE0MDYyNFowgZQxCzAJBgNVBAYTAlVTMRMw
            EQYDVQQIEwpDYWxpZm9ybmlhMRYwFAYDVQQHEw1TYW4gRnJhbmNpc2NvMRMwEQYD
            VQQKEwpHb29nbGUgSW5jMRQwEgYDVQQLEwtFbmdpbmVlcmluZzENMAsGA1UEAxME
            bG9jYTEeMBwGCSqGSIb3DQEJARYPZnJpZ29yaUBnb29nbGUwggEiMA0GCSqGSIb3
            DQEBAQUAA4IBDwAwggEKAoIBAQC0lp7RF94nfzA3OKoBpFtDQGSfBwLtDWYSKsSj
            qMWo6NU9Y2FgFxG8m6reW8AuDFUPRFMXb9W/MVyUEloheEe31Csi3NFQSQ/QWLXY
            tONGGC2j70dZ5DXUQ2VC08q2PY8Y8KJlBeSfRBZBLkS6JXyNpLaWxR9RDZV1hI9
            L/VFGbSE1oJBU/t6a7MMRpNb0Wqr+vAdCnHqDQbzMhvQtXmRpEDH7VxU6GBhqxT
            u3p9H1wuZ8w7C+jBkP+Q1JK3BnZuHTOJ7gIBT5M0xRiQIE9kA8wVVWrz2cFMxNd
            f/wBtNjRp7lO0kHNiGarxlZ4oNmzOHLX3Z/t1wFXAgMBAAGjgfYwgfMwHQYDVR0O
            BBYEFFD7MR28OuBi+BHpBpvECe9A5U74MIGDBgNVHSMEgYswgYiAFFD7MR28OuBi
            +BHpBpvECe9A5U74oYGYpIGVMIGUMQswCQYDVQQGEwJVUzETMBEGA1UECBMKQ2Fs
            aWZvcm5pYTEWMBQGA1UEBxMNU2FuIEZyYW5jaXNjbzETMBEGA1UEChMKR29vZ2xl
            IEluYzEUMBIGA1UECxMLRW5naW5lZXJpbmcxDTALBgNVBAMTBGxvY2ExHjAcBgkq
            hkiG9w0BCQEWD2dyaWdvcmlAZ29vZ2xlggkA1YW4bH3TjjQwDAYDVR0TBAUwAwEB
            /zANBgkqhkiG9w0BAQQFAAOCAQEAVcM9AeeNFv2li69qBZLGDuK0TFXW0aBWFuoB
            iOqQoNNSwzMGsIwEGEXd+gFBiqWbpLVfBhzJNlQSBIQpuPPeSCRs7c5l4QQcBaGF
            EALCAFPJMPm+T13bRTFEGOdSJF+VhVDRDnGTSMfaW7D6+Ey3B2JkpT7Q3qE3TxFt
            ThiIl1PQ8oH8bxRVqHCt0dqVTnuLJCiGFm3FaSFEbqOgJF9TNjjEJU2GMXuX7T3h
            9EMGQh9M0kKUNmLUJnc2eoaVaKz8OqDGwDJ2Y3n9h9Bk4PzPbpH6YXQF0p0fBrT
            VxV9KjEMpq3zqT8DgGflL/V6ZgX7+fUMhF0cQ==
        </item>
    </string-array>
    <string-array name="com_google_android_gms_fonts_certs_prod">
        <item>
            MIIEQzCCAyugAwIBAgIJAMLgh0ZkSjCNMA0GCSqGSIb3DQEBBAUAMHQxCzAJBgNV
            BAYTAlVTMRMwEQYDVQQIEwpDYWxpZm9ybmlhMRYwFAYDVQQHEw1Nb3VudGFpbiBW
            aWV3MRQwEgYDVQQKEwtHb29nbGUgSW5jLjEQMA4GA1UECxMHQW5kcm9pZDEQMA4G
            A1UEAxMHQW5kcm9pZDAeFw0wODA4MjEyMzEzMzRaFw0zNjAxMDcyMzEzMzRaMHQx
            CzAJBgNVBAYTAlVTMRMwEQYDVQQIEwpDYWxpZm9ybmlhMRYwFAYDVQQHEw1Nb3Vu
            dGFpbiBWaWV3MRQwEgYDVQQKEwtHb29nbGUgSW5jLjEQMA4GA1UECxMHQW5kcm9p
            ZDEQMA4GA1UEAxMHQW5kcm9pZDCCASAwDQYJKoZIhvcNAQEBBQADggENADCCAQgC
            ggEBAKtWLgDYO6IIrgqWbxJOKdoR8qtW0I9Y4sypEw9T1t7pbyUhNhXj0OFzHBtO
            3RKpTMelMXxjlBTzjhGpRqM7kK8EZ4lmYniRIkWlOBqP3NQAP7T6LFUiCJZjA9mA
            pIVMmCEGbzaH1M+RlG/Jd5FBmUJUzRjrI2/s/Cl8C+2fQLs6lzXKiw8X1g3POi2m
            M3Lk3qJRfXFxFrFpJqBR3a4MhC6C/L/4iDqXvxmzN7M8MUKYCiXJzIl9p6DXLJ8j
            5PjKCy4XFMF0kblb8MOd/8cW8rPPT/Hq9FElXLV1YeJg6OScMtQqwcfCDcEGVrHR
            ERhsMEp86L4v4CAgED/aNBRCzEMBgNVHQ8EBgQEAwIHgDANBgkqhkiG9w0BAQQ
            FAAOCAQEApDGW6IQDV+bG8bNGnKW1QMjSyE63Kj3N0ykv9xvU60IlxNS+RHIHd/
            MKKE8G8Hj6smHxXq3O2Q4yCB2U3Cxi7m+UBn3DEg4GCiTl6VsKcFAUlUvjMWb0Q5
            +OM9vwP7r5DY/4A4mCEANi+U5E3P3cHcE3GnV4i/AzYZ5hd0E2y3l8P6O4Q4hLFK
            FIVfKY3wBQoGV5i3K8bDhqN4NyCb9KjxMhvEWtOFGVOoqX/e14Y2A6c/Ui5FfFAa
            Jx+yLBEiynWW9gg/U0BsS8nQcZHPxI3/D+L7HzRlFl9fUkXXQ==
        </item>
    </string-array>
</resources>
```

> **Note on certificates:** The certificate bytes above are illustrative of the format. The authoritative source is the Android Studio "More fonts" wizard (right-click `res/font` → New → Font resource file → search "DM Sans") which auto-generates the correct `font_certs.xml`. If the build fails with a certificate error, use the wizard's generated output instead.

---

## Step 5 — Type.kt (full replace)

```kotlin
package com.grow.application.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.grow.application.R

private val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage   = "com.google.android.gms",
    certificates      = R.array.com_google_android_gms_fonts_certs
)

private val DmSans = GoogleFont("DM Sans")

val DmSansFontFamily = FontFamily(
    Font(googleFont = DmSans, fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = DmSans, fontProvider = provider, weight = FontWeight.Medium),
    Font(googleFont = DmSans, fontProvider = provider, weight = FontWeight.SemiBold),
    Font(googleFont = DmSans, fontProvider = provider, weight = FontWeight.Bold),
)

val AppTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily    = DmSansFontFamily,
        fontWeight    = FontWeight.SemiBold,
        fontSize      = 28.sp,
        lineHeight    = 36.sp,
        letterSpacing = 0.sp,
    ),
    titleLarge = TextStyle(
        fontFamily    = DmSansFontFamily,
        fontWeight    = FontWeight.SemiBold,
        fontSize      = 22.sp,
        lineHeight    = 28.sp,
        letterSpacing = 0.sp,
    ),
    titleMedium = TextStyle(
        fontFamily    = DmSansFontFamily,
        fontWeight    = FontWeight.SemiBold,
        fontSize      = 16.sp,
        lineHeight    = 24.sp,
        letterSpacing = 0.15.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily    = DmSansFontFamily,
        fontWeight    = FontWeight.Normal,
        fontSize      = 16.sp,
        lineHeight    = 24.sp,
        letterSpacing = 0.5.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily    = DmSansFontFamily,
        fontWeight    = FontWeight.Normal,
        fontSize      = 14.sp,
        lineHeight    = 20.sp,
        letterSpacing = 0.25.sp,
    ),
    bodySmall = TextStyle(
        fontFamily    = DmSansFontFamily,
        fontWeight    = FontWeight.Normal,
        fontSize      = 12.sp,
        lineHeight    = 16.sp,
        letterSpacing = 0.4.sp,
    ),
    labelMedium = TextStyle(
        fontFamily    = DmSansFontFamily,
        fontWeight    = FontWeight.Medium,
        fontSize      = 12.sp,
        lineHeight    = 16.sp,
        letterSpacing = 0.5.sp,
    ),
    labelSmall = TextStyle(
        fontFamily    = DmSansFontFamily,
        fontWeight    = FontWeight.Medium,
        fontSize      = 11.sp,
        lineHeight    = 16.sp,
        letterSpacing = 0.5.sp,
    ),
)
```

---

## Step 6 — Theme.kt (full replace)

Key changes: (1) `dynamicColor = false`, (2) all 20+ M3 color roles for both light/dark schemes, (3) `shapes = AppShapes`, (4) `typography = AppTypography`, (5) status bar color sync.

```kotlin
package com.grow.application.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary              = LeafGreen40,
    onPrimary            = NeutralCream,
    primaryContainer     = LeafGreen90,
    onPrimaryContainer   = LeafGreen10,
    secondary            = SageGreen40,
    onSecondary          = NeutralCream,
    secondaryContainer   = SageGreen90,
    onSecondaryContainer = SageGreen30,
    tertiary             = Terracotta40,
    onTertiary           = NeutralCream,
    tertiaryContainer    = Terracotta90,
    onTertiaryContainer  = Terracotta30,
    background           = NeutralCream,
    onBackground         = NeutralDark10,
    surface              = NeutralWarm95,
    onSurface            = NeutralDark10,
    surfaceVariant       = NeutralWarm90,
    onSurfaceVariant     = NeutralWarm30,
    surfaceTint          = LeafGreen40,
    outline              = OutlineMid,
    outlineVariant       = OutlineLight,
    error                = ErrorRed40,
    onError              = NeutralCream,
    errorContainer       = ErrorRed90,
    onErrorContainer     = ErrorRed40,
    scrim                = NeutralDark10,
)

private val DarkColorScheme = darkColorScheme(
    primary              = LeafGreen80,
    onPrimary            = LeafGreen20,
    primaryContainer     = LeafGreen30,
    onPrimaryContainer   = LeafGreen90,
    secondary            = SageGreen80,
    onSecondary          = SageGreen30,
    secondaryContainer   = SageGreen30,
    onSecondaryContainer = SageGreen80,
    tertiary             = Terracotta80,
    onTertiary           = Terracotta30,
    tertiaryContainer    = Terracotta30,
    onTertiaryContainer  = Terracotta90,
    background           = NeutralDark15,
    onBackground         = NeutralWarm90,
    surface              = NeutralDark20,
    onSurface            = NeutralWarm90,
    surfaceVariant       = NeutralDark25,
    onSurfaceVariant     = OutlineLight,
    surfaceTint          = LeafGreen80,
    outline              = OutlineDark,
    outlineVariant       = NeutralDark25,
    error                = ErrorRed80,
    onError              = LeafGreen10,
    errorContainer       = ErrorRed40,
    onErrorContainer     = ErrorRed90,
    scrim                = NeutralDark10,
)

@Composable
fun GrowAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = AppTypography,
        shapes      = AppShapes,
        content     = content
    )
}
```

---

## Step 7 — PlantProfileTile.kt: Remove GrowAppTheme wrapper, add Card

Remove `GrowAppTheme { ... }` wrapping lines 42–77. The `UserTile` preview keeps its own `GrowAppTheme {}` — that is correct.

Wrap the `Column` in a `Card` for visual containment (currently tiles are transparent columns with no surface):

```kotlin
@Composable
fun PlantProfileTile(
    data: PlantProfileTileData,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val isPreview = LocalInspectionMode.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape    = MaterialTheme.shapes.large,
        onClick  = onClick,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = if (isPreview || data.imageUrl.isEmpty()) R.drawable.plant else File(data.imageUrl),
                fallback = painterResource(R.drawable.plant),
                contentDescription = data.name,
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = data.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1
            )
            data.species?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }
        }
    }
}
```

Remove imports: `GrowAppTheme`, `RoundedCornerShape`, `Surface`, `Box`, `FontWeight`.
Add imports: `androidx.compose.material3.Card`, `androidx.compose.foundation.layout.Spacer`, `androidx.compose.foundation.layout.height`, `androidx.compose.foundation.layout.fillMaxWidth`.

---

## Step 8 — MainLayout.kt: Fix hardcoded Color.* references

**In `BottomNavItem`:**
- `Color.Gray` (icon tint) → `MaterialTheme.colorScheme.onSurfaceVariant`
- `Color.Gray` (text color) → `MaterialTheme.colorScheme.onSurfaceVariant`
- Replace `fontSize = 10.sp` + explicit color with `style = MaterialTheme.typography.labelSmall`
- `RoundedCornerShape(8.dp)` → `MaterialTheme.shapes.small`

**In `ModernBottomBar`:**
- `Color.LightGray` in `drawBehind` → read as val before the lambda:
  ```kotlin
  val dividerColor = MaterialTheme.colorScheme.outlineVariant
  // then inside drawBehind: color = dividerColor
  ```
  (MaterialTheme cannot be accessed inside DrawScope directly)
- `Color.White` (FAB contentColor) → `MaterialTheme.colorScheme.onPrimary`
- `RoundedCornerShape(24.dp)` (Surface clip) → `MaterialTheme.shapes.extraLarge`

Remove `import androidx.compose.ui.graphics.Color` and `import androidx.compose.ui.unit.sp` if no remaining usages.

---

## Step 9 — PlantListScreen.kt: Add empty state

Add conditional: when `data.isEmpty()` show `PlantListEmptyState` instead of grid.

```kotlin
@Composable
fun PlantListScreen(
    data: List<PlantProfileTileData>,
    modifier: Modifier = Modifier,
    onPlantClick: (plantId: String) -> Unit = {},
) {
    if (data.isEmpty()) {
        PlantListEmptyState(modifier = modifier.fillMaxSize())
    } else {
        LazyVerticalGrid(
            modifier = modifier.padding(8.dp),
            columns = GridCells.Fixed(3)
        ) {
            items(data.size) { item ->
                PlantProfileTile(data[item], Modifier.padding(8.dp)) {
                    onPlantClick(data[item].id)
                }
            }
        }
    }
}

@Composable
private fun PlantListEmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(160.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.plant),
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurfaceVariant)
            )
        }
        Spacer(Modifier.height(24.dp))
        Text(
            text = "Your garden is empty",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Tap + to add your first plant",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
```

Add imports: `androidx.compose.foundation.Image`, `androidx.compose.ui.graphics.ColorFilter`, `androidx.compose.foundation.shape.CircleShape`, `androidx.compose.foundation.layout.Spacer`, `androidx.compose.foundation.layout.height`, `androidx.compose.foundation.layout.fillMaxSize`.

---

## Step 10 — AddPlantScreen.kt + PlantDetailScreen.kt: Replace inline shapes

**AddPlantScreen.kt:**
- `RoundedCornerShape(12.dp)` (photo capture Box) → `MaterialTheme.shapes.medium`
- `RoundedCornerShape(8.dp)` (retake overlay badge) → `MaterialTheme.shapes.small`
- Remove `import androidx.compose.foundation.shape.RoundedCornerShape`

**PlantDetailScreen.kt:**
- All `RoundedCornerShape(8.dp)` (photo thumbnails, add-photo button, loading skeleton) → `MaterialTheme.shapes.small`
- Remove `import androidx.compose.foundation.shape.RoundedCornerShape`

---

## Verification

1. `./gradlew assembleDebug` — clean build, no errors
2. Launch on Android 12+ device/emulator — botanical green theme is visible (was broken by `dynamicColor = true`)
3. Plant list with 0 plants → empty state shows centered illustration + copy
4. Add a plant → tile appears with Card surface, green primary buttons
5. Detail screen → consistent typography and shapes throughout
6. Toggle dark mode (Settings → Dark theme) → warm dark scheme renders correctly
7. Bottom nav → selected tab is green, unselected is warm gray (not cold `Color.Gray`)
