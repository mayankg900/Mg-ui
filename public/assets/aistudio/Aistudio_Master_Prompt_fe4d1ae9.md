# AURA Desk OS — Google AI Studio Master Spec (Lenovo TAB4 10 `TB-X304L`)

You are upgrading **AURA Desk OS**, a flagship Liquid-Glass tablet launcher designed specifically for the **Lenovo TAB4 10 (`TB-X304L`)**:
- **Display:** 10.1" IPS LCD, `1280 × 800` (16:10 landscape, ~149 ppi)
- **Hardware:** Qualcomm Snapdragon 425 (Quad-core 1.4 GHz Cortex-A53), **Adreno 308 GPU** (OpenGL ES 3.0 only), **2 GB LPDDR3 RAM**
- **OS & WebView:** Android 7.1.1 Nougat (API 25), Chromium WebView ceiling **v119**

## HARD LOCKED CONTRACTS (DO NOT BREAK)
1. **`vite.config.ts`:** Keep `base: './'` and `build.target: 'chrome119'` so `dist/` drops cleanly into Android `WebViewAssetLoader` (`https://appassets.androidplatform.net/assets/index.html`).
2. **`src/bridge/launcherBridge.ts`:** Never delete, rename, or break any `window.AuraAndroidBridge` method signatures (`getInstalledApps`, `launchApp`, `getSystemStatus`, `openSystemSettings`, `openHomeSettings`, `showEmergencyDrawer`, `getWallpaperBlurUrl`). Always keep graceful fallback to `mockAndroidData.ts` when running inside Google AI Studio.
3. **Adreno 308 60 FPS Rule (`src/styles/glass-tokens.css` & `motion-adreno308.css`):**
   - Never apply live `backdrop-filter: blur(...)` inside `[data-perf="adreno308"]` mode! In `adreno308` mode, glassmorphism MUST rely on the pre-baked blurred wallpaper layer + translucent tinted scrim + `1px` diagonal specular inner border (`inset 1px 1px 0 rgba(255,255,255,0.34)`) + `64×64` subtle noise grain.
   - Animate **only** `transform` and `opacity` (zero animated `width`, `height`, `blur`, `box-shadow`, or SVG `<feTurbulence>`).
   - Never add blanket `will-change: transform` to every icon/card (causes WebView VRAM OOM on 2 GB RAM).
   - Never inline Base64 app icons in JS arrays; keep `/app-icon/<packageName>.png` URLs on Android and crisp SVG/Lucide badges in mock mode.
4. **Emulator Auto-Hide (`src/emulator/Tab4EmulatorFrame.tsx`):** The `1280 × 800` tablet bezel & Studio Control Bar MUST automatically hide when `isNativeAndroid()` is `true`.

## YOUR CREATIVE MISSION IN GOOGLE AI STUDIO
Build and visually elevate this base inside the `1280 × 800` emulator so it feels like a super-tier flagship tablet OS (fusing iPadOS 26 Liquid Glass, Samsung One UI Now Bar, HyperOS Super Island, Lenovo ZUI PC Dock, Nothing OS contrast, and KISS Spotlight speed):
1. **Rich Flagship Visuals:** Refine lighting, depth layering, wallpaper-extracted accent rim glow, micro-spring animations, and tactile press states across all 4 themes (`liquid-glass`, `obsidian-fury`, `nothing-dot`, `aurora-frost`).
2. **Alive Widgets & Island:** Make `AuraLiveIsland` smoothly morph between compact pill and expanded live cards (media playback, Pomodoro study timer, battery charging ring, RAM health). Make `WidgetStackPanel` support smooth swipe/dot switching and editable quick notes persisted to `localStorage`.
3. **Desktop + Tablet Ergonomics:** Keep every tap target comfortable for 10.1" touch (`>= 44px`), support keyboard shortcuts (`Ctrl+K` / `/` for Spotlight, `Esc` to close sheets, `Enter` to launch top search match), and verify both `1280×800` Landscape and `800×1280` Portrait inside the emulator frame.
4. **Zero-Clutter Polish:** Keep DOM node count lean (`< 160` visible nodes on home screen) so cold-start and scrolling stay silky on 2 GB RAM.
