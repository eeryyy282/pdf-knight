# UI & Design Guidelines: PDF Knight

## 1. Visual Direction
**PDF Knight** blends a warm, royal princess-and-knight companion aesthetic with crisp, modern native Android utility design. The interface should feel personal, calm, and trustworthy, never loud, cartoonish, or visually cluttered.

## 2. Anti-AI Slop & Native Ergonomics Rules (Strict)
- **Avoid**: Purple gradients, neon/glow effects, glossy decorative blobs, excessive pill-shaped badges above headlines, tiny ALL CAPS eyebrow labels, irrelevant emojis in navigation, decorative icon boxes around every icon, bouncing animations, top-heavy webpage cards floating over empty space, and defaulting to the Inter font.
- **Enforce**:
    - Strict **4dp spatial grid** (`4dp`, `8dp`, `12dp`, `16dp`, `24dp`, `32dp`).
    - **One bright accent moment**: Royal Rose (`Primary`) leads the main CTA and active states.
    - **One primary CTA per screen/state**, either integrated inside the single-target hero card (`HomeScreen`) or anchored cleanly on action screens (`maxWidth = 320.dp` for Material button width ergonomics).
    - Functional, scannable native Material 3 tonal surfaces (`TopAppBar`, borderless elevated picker, `WarmSand` tonal cards) containing real information.
    - **WCAG AAA High-Contrast Legibility**: `>= 7.3:1` for text and primary button pairs, and `>= 4.4:1` for gold glyphs on tonal surfaces.
    - Respect system motion settings (`ValueAnimator.areAnimatorsEnabled()` / reduced motion).

## 3. Color Palette (Light Mode Tokens)
Centralize all colors in `ui/theme/Color.kt` so future visual adjustments only require updating tokens.

| Token Name | Hex | Role |
| :--- | :--- | :--- |
| `WarmCream` | `#FAF7F2` | Main app background and top bar surface |
| `SoftIvory` | `#FFFFFF` | Elevated borderless hero picker surface |
| `WarmSand` | `#F2EBE1` | Borderless tonal secondary feature cards (`~13.7:1` charcoal, `~7.3:1` slate, `~4.4:1` gold glyphs) |
| `BlushTint` | `#F6EAEE` | Subtle tinted surface, preset tag fill, and medallion halo backdrop |
| `RoyalRose` | `#942644` | Primary CTA fill, active borders, progress bar (~8.0:1 with white text) |
| `OnRoyalRose` | `#FFFFFF` | Text/icons on primary CTA |
| `BlushContainer` | `#F8E5EA` | Secondary/tonal button container, active chip fill |
| `OnBlushContainer` | `#521527` | Text/icons inside `BlushContainer` (~11.6:1 contrast) |
| `SplashRoyalRose` | `#972844` | Unified OS starting window & Compose splash canvas matching `@color/ic_launcher_background` |
| `SplashGoldCrown` | `#D4AC58` | Antique gold splash crown and accent hairline on `#972844` |
| `SplashChampagneText` | `#FDF4DC` | Soft champagne gold `"Only For Princess"` dedication on `#972844` (~7.0:1 AAA contrast) |
| `RoyalGold` | `#8C661A` | Minimalist emblem crown, hairline accents, feature glyphs (~4.9:1 on `WarmCream`, ~5.2:1 on `SoftIvory`, ~4.4:1 on `WarmSand`) |
| `ChampagneTint` | `#F5EEDB` | Soft gold badge background |
| `OnChampagneTint` | `#4E370B` | Text inside gold badges (~9.7:1 contrast) |
| `DeepCharcoal` | `#231F20` | Primary headlines and body text (~15.3:1 on `WarmCream`) |
| `WarmSlate` | `#524A4C` | Secondary labels, helper text, metadata (~8.0:1 on `WarmCream`, ~8.6:1 on `SoftIvory`, ~7.3:1 on `WarmSand`) |
| `WarmBorder` | `#DCD0C5` | Subtle `1dp` input outlines and optional dividers (primary Home surfaces are borderless) |
| `SageSuccess` | `#19543A` | Compression savings badge and success states (~7.8:1 on `SageTint`) |
| `SageTint` | `#E6F4EC` | Success badge background |
| `AmberWarning` | `#7A4100` | Best-effort over-target warning text/icon (~7.3:1 on `AmberTint`) |
| `AmberTint` | `#FFF2DB` | Warning notice container |
| `CrimsonError` | `#981B1E` | Error text and border (~7.3:1 on `CrimsonTint`) |
| `CrimsonTint` | `#FDECEE` | Error banner background |

## 4. Typography
- **Brand Wordmark & Hero Display**: Refined Serif (`FontFamily.Serif` in Milestone 1.x, ready to swap to bundled `Lora` Regular/SemiBold during polish) reserved strictly for `displayLarge`, `displayMedium`, `displaySmall`, `headlineLarge`, and `headlineMedium`.
- **Functional UI Titles, Body, Buttons & Metrics**: Clean humanist Sans-Serif (`FontFamily.SansSerif` in Milestone 1.x, ready to swap to bundled `Plus Jakarta Sans`) for `headlineSmall`, `titleLarge`, `titleMedium`, `titleSmall`, body copy, and labels.
- **Numeric Alignment**: Apply `fontFeatureSettings = "tnum"` on numeric styles (`titleMedium`, `titleSmall`, `labelMedium`, `labelSmall`) and metrics so file sizes, page counts, and percentages stay aligned.

## 5. Shapes, Layout & Elevation
- **Top Bar**: Borderless `76dp` Material 3 `TopAppBar` on `WarmCream` (no bottom divider) with a `42dp` `BlushContainer` squircle (`14dp` radius, `30dp` `RoyalShieldCrownEmblem`) aligned alongside the stacked brand wordmark (`21sp`/`25sp` Serif) and subtitle.
- **Interactive Picker Surface (Single-CTA Hero Card)**: `24dp` corner radius (`PdfKnightPickerShape`), borderless `SoftIvory` surface (`3dp` resting -> `1dp` pressed shadow elevation, `BlushTint` press highlight), `24dp` internal padding, `84dp` medallion slot (`68dp` `BlushTint` circle + `48dp` emblem), quiet `10dp` `BlushTint` preset badges (`200 KB`, `500 KB`, `1 MB`, `2 MB`), and a single consolidated non-clickable `RoyalRose` primary CTA pill (`PdfKnightButtonShape` `16dp`, `54dp` min height, `widthIn(max = 320.dp)`, `3dp -> 1dp` shadow elevation, `20dp` `DocumentPlusGlyph` + label) so tapping anywhere on the hero card triggers the picker with zero duplicated button or nested clickable conflicts.
- **Tonal Feature Cards**: `18dp` corner radius (`PdfKnightCardShape`), borderless `WarmSand` side-by-side cards (`12dp` gap, `IntrinsicSize.Max` equal height, `16dp` internal padding, `22dp` `RoyalGold` glyphs without icon boxes).
- **Preset Chips**: `10dp` corner radius (`PdfKnightChipShape`), quiet `BlushTint` / `OnBlushContainer` tonal tags on Home and clear active state (`BlushContainer`) for selector chips.
- **Spacing**: `16dp` horizontal screen padding, `16dp` vertical gap between sections, `12dp`–`16dp` card spacing and internal padding.

## 6. Indonesian Microcopy Guide (`app/src/main/res/values/strings.xml`)
Keep copy warm, concise, and functional ("say what it does") with a gentle knight-companion touch:

| Key | Indonesian Copy |
| :--- | :--- |
| `app_name` | `PDF Knight` |
| `splash_dedication` | `Only For Princess` |
| `home_subtitle` | `Pendamping setia untuk urusan PDF Princess` |
| `home_offline_note` | `Semua proses dilakukan langsung di perangkat, tanpa internet dan tanpa unggah berkas.` |
| `home_card_title` | `Ringkas ukuran PDF sesuai target` |
| `home_card_description` | `Pilih berkas PDF lalu tentukan batas ukuran agar pas untuk diunggah.` |
| `home_preset_200kb` | `200 KB` |
| `home_preset_500kb` | `500 KB` |
| `home_preset_1mb` | `1 MB` |
| `home_preset_2mb` | `2 MB` |
| `home_feature_target_title` | `Target ukuran presisi` |
| `home_feature_target_short` | `200 KB – 2 MB & khusus` |
| `home_feature_offline_title` | `Diproses offline di perangkat` |
| `home_feature_offline_short` | `Diproses langsung di HP` |
| `btn_pick_pdf` | `Pilih Dokumen PDF` |
| `btn_change_pdf` | `Ganti Berkas` |
| `label_target_size` | `Pilih Target Ukuran` |
| `label_custom_size` | `Ukuran Khusus` |
| `label_advanced_options` | `Opsi Lanjutan` |
| `label_grayscale_toggle` | `Mode Hitam Putih` |
| `desc_grayscale_toggle` | `Mengurangi ukuran berkas lebih jauh untuk dokumen yang tidak butuh warna` |
| `btn_compress_now` | `Ringkas PDF Sekarang` |
| `btn_cancel` | `Batalkan` |
| `status_compressing_stage1` | `Ksatria sedang meringkas berkas tanpa mengubah teks…` |
| `status_compressing_stage2` | `Menyesuaikan kualitas halaman agar pas dengan target ukuran…` |
| `result_title_success` | `Misi selesai!` |
| `badge_text_preserved` | `Teks tetap bisa disalin` |
| `badge_rasterized_exact` | `Mode target ketat diterapkan` |
| `warning_best_effort` | `Ukuran ini adalah hasil terkecil yang tetap nyaman dibaca. Coba periksa pratinjau atau aktifkan Mode Hitam Putih.` |
| `notice_already_smaller` | `Berkas sudah lebih kecil dari target yang dipilih.` |
| `btn_preview` | `Pratinjau Hasil` |
| `btn_save_pdf` | `Simpan PDF` |
| `btn_share_pdf` | `Bagikan` |
| `btn_compress_another` | `Kompres Berkas Lain` |
| `error_encrypted_pdf` | `PDF ini terkunci kata sandi sehingga belum bisa diringkas.` |
| `error_invalid_pdf` | `Berkas tidak dapat dibaca. Pastikan file adalah PDF yang valid.` |
| `error_generic` | `Terjadi kendala saat memproses berkas. Silakan coba lagi.` |

## 7. Splash Screen & Motion System
- **Instant OS Splash Handoff (`values/themes.xml`, `values-night/themes.xml`, `values-v31/themes.xml`, `values-night-v31/themes.xml`, `PdfKnightApplication`, `MainActivity`, `Theme.kt`)**:
    - `Theme.PDFKnight` inherits directly from pure-light `android:Theme.Material.Light.NoActionBar` across day and night configurations (no `DayNight` parent), locking `android:isLightTheme = true`, `android:forceDarkAllowed = false`, `android:colorBackground = @color/ic_launcher_background`, `android:windowBackground = @color/ic_launcher_background`, `@color/ic_launcher_background` status/navigation bars, and white system bar icons (`windowLightStatusBar = false`, `windowLightNavigationBar = false`).
    - On API 31+ (`values-v31/themes.xml` and `values-night-v31/themes.xml`), `Theme.PDFKnight` configures `android:windowSplashScreenBackground = @color/ic_launcher_background`, `android:windowSplashScreenAnimatedIcon = @drawable/ic_splash_transparent`, and `android:windowSplashScreenAnimationDuration = 0` so the OS starting window renders only a seamless `#972844` frame with zero duplicate icon and hands off directly to Compose `PdfKnightSplashOverlay`.
    - `PdfKnightApplication` enforces `UiModeManager.MODE_NIGHT_NO` on Android 12+ (`API 31+`) during startup. `MainActivity` configures transparent edge-to-edge bars (`enableEdgeToEdge`) and passes `lightSystemBars = !showComposeSplash` into `PdfKnightTheme`, switching system bar icons from crisp white on `#972844` during the splash to dark icons on `WarmCream` when `HomeScreen` appears.
- **Full Compose Animated Splash Screen (`ui/splash/SplashOverlay.kt`)**:
    - Sharing `RoyalShieldCrownEmblem` (`ui/components/RoyalEmblem.kt`), `PdfKnightSplashOverlay` renders on a guaranteed `#972844` `SplashRoyalRose` surface regardless of system dark mode, and is skipped automatically on configuration change (`rememberSaveable`) or when reduced motion is active.
    - Choreographed `FastOutSlowInEasing` reveal (zero bounce): `96dp` translucent `SoftIvory` (`12%` alpha) circular halo and `68dp` `RoyalShieldCrownEmblem` (`shieldFillColor = SoftIvory`, `shieldStrokeColor = SplashRoyalRose`, `crownColor = SplashGoldCrown`) fade/scale (`0ms..420ms`) with `8dp` crown settle (`120ms..520ms`); `"PDF Knight"` Serif wordmark (`32sp`, `SoftIvory`, `340ms..700ms`); `32dp` `SplashGoldCrown` (`85%` alpha) hairline bar (`520ms..780ms`); `"Only For Princess"` dedication (`14sp`, `1.2sp` tracking, `SplashChampagneText`, `580ms..880ms`); holds until `SPLASH_TOTAL_HOLD_MS = 1350L`, then fades out (`alpha 1f -> 0f`, `1f -> 1.03f` content scale, `SPLASH_EXIT_FADE_MS = 320`) into `WarmCream` `HomeScreen`.
- **Centralized Compose Motion (`ui/theme/Motion.kt`)**:
    - `PdfKnightMotion` standardizes durations (`160ms` press feedback, `320ms` card/crown entrance, `70ms` stagger, `2600ms` calm idle medallion float and concentric ring pulse, `1350ms` splash hold, `320ms` splash exit fade) and subtle tactile scale (`0.985f` hero card) using `FastOutSlowInEasing` and `EaseInOutSine`.
    - In `DocumentPickerSurface`, when `!reducedMotion && !LocalInspectionMode.current`, a calm `2600ms` idle loop gently floats the `48dp` medallion (`-2.5dp` to `2.5dp`) and pulses a `1dp` `RoyalRose` concentric ring (`68dp -> 84dp`, `0.20f -> 0f` alpha) inside a fixed `84dp` container (zero layout shift).
    - `rememberReducedMotionEnabled()` inspects `ValueAnimator.areAnimatorsEnabled()` (returning `false` in `LocalInspectionMode` so Android Studio `@Preview` renders the settled state) to disable entrance translations, idle loops, and press scaling when reduced motion is active.
    - Strictly avoid bouncing/rubbery springs, flashy idle loops, or unguarded cold-start blocking delays.
