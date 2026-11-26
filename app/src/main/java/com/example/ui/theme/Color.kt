package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class FlatPaletteSpec(
    val id: String,
    val name: String,
    val shortLabel: String,
    val isDark: Boolean,
    val crtScanlines: Boolean,
    val chromaticFringe: Boolean,
    val paperBg: Color,          // Deep void / outer backdrop
    val mistGlow: Color,         // Subtle atmospheric mist behind void
    val sheetBg: Color,          // Pure black / inner window box interior
    val headerBand: Color,       // Subtle recessed strip
    val fieldBg: Color,          // Subtle input / track fill
    val border: Color,           // Fine bone-silver outer frame
    val portraitBorder: Color,   // Crimson inner portrait/sigil frame
    val divider: Color,          // Faint hairline rule
    val ink: Color,              // Bone-ivory readable serif prose
    val inkMuted: Color,         // Dimmed ash / muted crimson-grey metadata
    val titleGold: Color,        // Antiqued gold-ochre for titles & skills (Greed / Aegis)
    val accent: Color,           // Arterial blood crimson for active underline & bars
    val onAccent: Color,
    val accentSoft: Color,       // Deep crimson tint
    val secondary: Color,        // Venomous emerald (fixed points / induced)
    val onSecondary: Color,
    val secondarySoft: Color,
    val exotic: Color,           // Arcane violet (mana bar / non-induced symmetries)
    val exoticSoft: Color,
    val stippleDot: Color,       // Subtle CRT scanline / noise tint
    val orbitPalette: List<Color>
)

enum class AppPalette(val spec: FlatPaletteSpec) {
    /** Exact dark CRT gothic RPG grimoire aesthetic from the reference screenshots. */
    ATER_SANGUIS(
        FlatPaletteSpec(
            id = "ater_sanguis",
            name = "Ater Sanguis",
            shortLabel = "Sanguis",
            isDark = true,
            crtScanlines = true,
            chromaticFringe = true,
            paperBg = Color(0xFF040405),
            mistGlow = Color(0xFF22090D),
            sheetBg = Color(0xFF070709),
            headerBand = Color(0xFF0E0D10),
            fieldBg = Color(0xFF141317),
            border = Color(0xFFA29D92),
            portraitBorder = Color(0xFF9E2634),
            divider = Color(0xFF2B282C),
            ink = Color(0xFFE7E1D4),
            inkMuted = Color(0xFF968684),
            titleGold = Color(0xFFD9BC74),
            accent = Color(0xFFB8202B),
            onAccent = Color(0xFFF5EFE4),
            accentSoft = Color(0xFF2B0E13),
            secondary = Color(0xFF59A358),
            onSecondary = Color(0xFF081409),
            secondarySoft = Color(0xFF122614),
            exotic = Color(0xFF7A5EE0),
            exoticSoft = Color(0xFF1E1736),
            stippleDot = Color(0xFF18191D),
            orbitPalette = listOf(
                Color(0xFFD9BC74), // Antiqued Gold
                Color(0xFFC42B37), // Blood Crimson
                Color(0xFF59A358), // Venom Emerald
                Color(0xFF7A5EE0), // Arcane Violet
                Color(0xFF6B9EC9), // Spectral Blue
                Color(0xFFC97855), // Rust Ochre
                Color(0xFFB86B9E), // Dusk Mauve
                Color(0xFF67A89E)  // Pale Verdigris
            )
        )
    ),

    /** Inspired by the golden Idol of Balance & thorny crown screenshots. */
    IDOL_BALANCE(
        FlatPaletteSpec(
            id = "idol_balance",
            name = "Idol of Balance",
            shortLabel = "Idol",
            isDark = true,
            crtScanlines = true,
            chromaticFringe = true,
            paperBg = Color(0xFF050503),
            mistGlow = Color(0xFF241E0A),
            sheetBg = Color(0xFF080806),
            headerBand = Color(0xFF11100C),
            fieldBg = Color(0xFF171611),
            border = Color(0xFFA89F84),
            portraitBorder = Color(0xFF997A2E),
            divider = Color(0xFF2E2B20),
            ink = Color(0xFFECE6D4),
            inkMuted = Color(0xFF9C9479),
            titleGold = Color(0xFFE0C15A),
            accent = Color(0xFFC43A2B),
            onAccent = Color(0xFFF6F1E3),
            accentSoft = Color(0xFF2E140F),
            secondary = Color(0xFF7AA34B),
            onSecondary = Color(0xFF0D1407),
            secondarySoft = Color(0xFF1B2611),
            exotic = Color(0xFF787BD6),
            exoticSoft = Color(0xFF1D1E38),
            stippleDot = Color(0xFF1C1B14),
            orbitPalette = listOf(
                Color(0xFFE0C15A),
                Color(0xFFC43A2B),
                Color(0xFF7AA34B),
                Color(0xFF787BD6),
                Color(0xFF6BA6B8),
                Color(0xFFD1824D),
                Color(0xFFB56E94),
                Color(0xFF8AA87C)
            )
        )
    ),

    /** Inspired by the cold misty Convict / Asylum corridor screenshot. */
    ASYLUM_MIST(
        FlatPaletteSpec(
            id = "asylum_mist",
            name = "Asylum Mist",
            shortLabel = "Asylum",
            isDark = true,
            crtScanlines = true,
            chromaticFringe = true,
            paperBg = Color(0xFF06080A),
            mistGlow = Color(0xFF182026),
            sheetBg = Color(0xFF090B0E),
            headerBand = Color(0xFF11151A),
            fieldBg = Color(0xFF171C22),
            border = Color(0xFF9CA6AE),
            portraitBorder = Color(0xFF962D3B),
            divider = Color(0xFF273038),
            ink = Color(0xFFE0E6EB),
            inkMuted = Color(0xFF8A96A1),
            titleGold = Color(0xFFC9D4DC),
            accent = Color(0xFFC42B3A),
            onAccent = Color(0xFFF2F5F7),
            accentSoft = Color(0xFF2B1117),
            secondary = Color(0xFF5FA69B),
            onSecondary = Color(0xFF081413),
            secondarySoft = Color(0xFF122624),
            exotic = Color(0xFF8B72DE),
            exoticSoft = Color(0xFF211A38),
            stippleDot = Color(0xFF171D23),
            orbitPalette = listOf(
                Color(0xFFC42B3A),
                Color(0xFF5FA69B),
                Color(0xFF8B72DE),
                Color(0xFFD4B978),
                Color(0xFF6B9ED4),
                Color(0xFFC77B63),
                Color(0xFFB374A8),
                Color(0xFF7CA872)
            )
        )
    ),

    /** Light aged-grimoire edition preserving the exact hairline border & crimson-underline minimalism. */
    FADED_GRIMOIRE(
        FlatPaletteSpec(
            id = "faded_grimoire",
            name = "Faded Grimoire",
            shortLabel = "Vellum",
            isDark = false,
            crtScanlines = false,
            chromaticFringe = false,
            paperBg = Color(0xFFECE7DC),
            mistGlow = Color(0xFFE0D7C5),
            sheetBg = Color(0xFFF6F2E8),
            headerBand = Color(0xFFE6DFD0),
            fieldBg = Color(0xFFE9E2D4),
            border = Color(0xFF3E3832),
            portraitBorder = Color(0xFF94202B),
            divider = Color(0xFFCBC3B3),
            ink = Color(0xFF1B1816),
            inkMuted = Color(0xFF695F56),
            titleGold = Color(0xFF8A6518),
            accent = Color(0xFF9E1F2A),
            onAccent = Color(0xFFF8F4EC),
            accentSoft = Color(0xFFF0D9DB),
            secondary = Color(0xFF296B3E),
            onSecondary = Color(0xFFF8F4EC),
            secondarySoft = Color(0xFFD8EAD9),
            exotic = Color(0xFF5B3FA8),
            exoticSoft = Color(0xFFE6DFF5),
            stippleDot = Color(0xFFD4CCBC),
            orbitPalette = listOf(
                Color(0xFF9E1F2A),
                Color(0xFF8A6518),
                Color(0xFF296B3E),
                Color(0xFF5B3FA8),
                Color(0xFF255B8A),
                Color(0xFFA64B2A),
                Color(0xFF872D6A),
                Color(0xFF1F6E6E)
            )
        )
    );
}
