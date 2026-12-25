package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class AuraThemeId(
    val id: String,
    val displayName: String,
    val shortLabel: String,
    val usesDotGrid: Boolean = false,
    val prefersMonoClock: Boolean = false,
) {
    EMERALD_PRISM("emerald-prism", "Emerald Prism Glass", "Prism"),
    LIQUID_GLASS("liquid-glass", "Liquid Sapphire", "Sapphire"),
    OBSIDIAN_FURY("obsidian-fury", "Obsidian Ember", "Ember"),
    AURORA_FROST("aurora-frost", "Aurora Jade", "Aurora"),
    NOTHING_DOT("nothing-dot", "Nothing Dot OLED", "Dot", usesDotGrid = true, prefersMonoClock = true),
}

enum class AuraPerfMode(val id: String, val label: String) {
    ADRENO_308("adreno308", "Adreno 308 • 60 FPS"),
    FLAGSHIP("flagship", "Flagship Optics"),
}

@Immutable
data class AuraPalette(
    val id: AuraThemeId,
    val bgTop: Color,
    val bgMid: Color,
    val bgDeep: Color,
    val orbPrimary: Color,
    val orbSecondary: Color,
    val orbTertiary: Color,
    val bokehWarm: Color,
    val accent: Color,
    val accentSoft: Color,
    val accentGlow: Color,
    val glassBg: Color,
    val glassBgStrong: Color,
    val glassRimTop: Color,
    val glassRimBottom: Color,
    val glassBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val positive: Color,
    val warning: Color,
    val danger: Color,
    val tileScrim: Color,
    val dockScrim: Color,
)

object AuraPalettes {
    /**
     * Signature flagship optical Liquid Glass theme inspired by Moha Lab screenshots:
     * deep moody dusk-amber-forest bokeh behind smoked crystal panes + glowing #10E89F emerald rims.
     */
    val EmeraldPrism = AuraPalette(
        id = AuraThemeId.EMERALD_PRISM,
        bgTop = Color(0xFFB85A1A),       // backlit burnt-amber canopy
        bgMid = Color(0xFF171E12),       // muted olive-umber forest depth
        bgDeep = Color(0xFF0D0A07),      // deep espresso base
        orbPrimary = Color(0xFFB85A1A),  // burnt-amber bokeh bloom
        orbSecondary = Color(0xFFE0983B),// warm honey-gold bloom
        orbTertiary = Color(0xFF171E12), // olive-umber soft depth
        bokehWarm = Color(0xFFFFEECE),   // volumetric sunbeam tint
        accent = Color(0xFF00E096),      // --accent-emerald
        accentSoft = Color(0x4700E096),  // ~28% emerald glass fill
        accentGlow = Color(0xA600E096),  // ~65% --accent-border
        glassBg = Color(0x7A141516),     // --glass-l2-card rgba(20,21,22,0.48)
        glassBgStrong = Color(0xBD121414), // --glass-l4-modal rgba(18,20,20,0.74)
        glassRimTop = Color(0x85FFFFFF), // --rim-highlight rgba(255,255,255,0.52)
        glassRimBottom = Color(0x3DFFFFFF), // bottom Fresnel bounce rgba(255,255,255,0.24)
        glassBorder = Color(0x29FFFFFF), // --rim-mid rgba(255,255,255,0.16)
        textPrimary = Color(0xF5FFFFFF), // --ink-primary 0.96
        textSecondary = Color(0xADECF1EF), // --ink-secondary 0.68
        textTertiary = Color(0x75D7E0DC), // --ink-tertiary 0.46
        positive = Color(0xFF32FFB8),    // --accent-emerald-bright
        warning = Color(0xFFF5A623),     // amber caution
        danger = Color(0xFFFF5A5F),      // crimson error
        tileScrim = Color(0x61101212),   // --glass-l1-tile rgba(16,18,18,0.38)
        dockScrim = Color(0xB30F1111),   // --glass-l3-dock rgba(15,17,17,0.70)
    )

    val LiquidGlass = AuraPalette(
        id = AuraThemeId.LIQUID_GLASS,
        bgTop = Color(0xFF1D4ED8),
        bgMid = Color(0xFF0C152B),
        bgDeep = Color(0xFF040712),
        orbPrimary = Color(0x852563EB),
        orbSecondary = Color(0x6638BDF8),
        orbTertiary = Color(0x4806B6D4),
        bokehWarm = Color(0x3D7DD3FC),
        accent = Color(0xFF38BDF8),
        accentSoft = Color(0x3038BDF8),
        accentGlow = Color(0x6638BDF8),
        glassBg = Color(0x660E182D),
        glassBgStrong = Color(0x99091020),
        glassRimTop = Color(0x8CFFFFFF),
        glassRimBottom = Color(0x5C38BDF8),
        glassBorder = Color(0x36FFFFFF),
        textPrimary = Color(0xFFF8FAFC),
        textSecondary = Color(0xD4E2E8F0),
        textTertiary = Color(0x9CCBD5E1),
        positive = Color(0xFF2EE6A6),
        warning = Color(0xFFFBBF24),
        danger = Color(0xFFFB7185),
        tileScrim = Color(0x5213203A),
        dockScrim = Color(0x940A1224),
    )

    val ObsidianFury = AuraPalette(
        id = AuraThemeId.OBSIDIAN_FURY,
        bgTop = Color(0xFF7C2D12),
        bgMid = Color(0xFF170B0B),
        bgDeep = Color(0xFF060405),
        orbPrimary = Color(0x7FB91C1C),
        orbSecondary = Color(0x5EF59E0B),
        orbTertiary = Color(0x4AEA580C),
        bokehWarm = Color(0x47FB923C),
        accent = Color(0xFFFB923C),
        accentSoft = Color(0x33FB923C),
        accentGlow = Color(0x66FB923C),
        glassBg = Color(0x6B1A0D0E),
        glassBgStrong = Color(0x9E120809),
        glassRimTop = Color(0x82FFE4D0),
        glassRimBottom = Color(0x5EFB923C),
        glassBorder = Color(0x34FFD4B8),
        textPrimary = Color(0xFFFFF7ED),
        textSecondary = Color(0xD4FED7AA),
        textTertiary = Color(0x9CD6D3D1),
        positive = Color(0xFF4ADE80),
        warning = Color(0xFFFBBF24),
        danger = Color(0xFFEF4444),
        tileScrim = Color(0x52211011),
        dockScrim = Color(0x9A14090A),
    )

    val AuroraFrost = AuraPalette(
        id = AuraThemeId.AURORA_FROST,
        bgTop = Color(0xFF0F766E),
        bgMid = Color(0xFF0A1721),
        bgDeep = Color(0xFF040A10),
        orbPrimary = Color(0x750D9488),
        orbSecondary = Color(0x5C34D399),
        orbTertiary = Color(0x420284C7),
        bokehWarm = Color(0x3D6EE7B7),
        accent = Color(0xFF34D399),
        accentSoft = Color(0x3034D399),
        accentGlow = Color(0x6634D399),
        glassBg = Color(0x660B1B22),
        glassBgStrong = Color(0x9906131A),
        glassRimTop = Color(0x85D8FFF5),
        glassRimBottom = Color(0x5C34D399),
        glassBorder = Color(0x34C8FFF0),
        textPrimary = Color(0xFFF0FDFA),
        textSecondary = Color(0xD4C5F6ED),
        textTertiary = Color(0x9C99F6E4),
        positive = Color(0xFF34D399),
        warning = Color(0xFFFBBF24),
        danger = Color(0xFFFB7185),
        tileScrim = Color(0x520D232C),
        dockScrim = Color(0x9607161E),
    )

    val NothingDot = AuraPalette(
        id = AuraThemeId.NOTHING_DOT,
        bgTop = Color(0xFF1A1A1E),
        bgMid = Color(0xFF09090B),
        bgDeep = Color(0xFF000000),
        orbPrimary = Color(0x2E3F3F46),
        orbSecondary = Color(0x24EF4444),
        orbTertiary = Color(0x14FFFFFF),
        bokehWarm = Color(0x1AFFFFFF),
        accent = Color(0xFFEF4444),
        accentSoft = Color(0x33EF4444),
        accentGlow = Color(0x5CEF4444),
        glassBg = Color(0xC8121214),
        glassBgStrong = Color(0xE80A0A0C),
        glassRimTop = Color(0x52FFFFFF),
        glassRimBottom = Color(0x24EF4444),
        glassBorder = Color(0x29FFFFFF),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xD0E4E4E7),
        textTertiary = Color(0x9EA1A1AA),
        positive = Color(0xFF22C55E),
        warning = Color(0xFFEAB308),
        danger = Color(0xFFEF4444),
        tileScrim = Color(0x88161619),
        dockScrim = Color(0xDE0B0B0D),
    )

    fun forId(id: AuraThemeId): AuraPalette = when (id) {
        AuraThemeId.EMERALD_PRISM -> EmeraldPrism
        AuraThemeId.LIQUID_GLASS -> LiquidGlass
        AuraThemeId.OBSIDIAN_FURY -> ObsidianFury
        AuraThemeId.AURORA_FROST -> AuroraFrost
        AuraThemeId.NOTHING_DOT -> NothingDot
    }
}

val LocalAuraPalette = staticCompositionLocalOf { AuraPalettes.EmeraldPrism }
val LocalAuraPerfMode = staticCompositionLocalOf { AuraPerfMode.ADRENO_308 }
