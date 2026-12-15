# UI & Design Guidelines: PDF Knight

## 1. Visual Direction
**PDF Knight** blends a warm, royal princess-and-knight companion aesthetic with crisp, modern native Android utility design. The interface should feel personal, calm, and trustworthy, never loud, cartoonish, or visually cluttered.

## 2. Anti-AI Slop & Native Ergonomics Rules (Strict)
- **Avoid**: Purple gradients, neon/glow effects, glossy decorative blobs, excessive pill-shaped badges above headlines, tiny ALL CAPS eyebrow labels, irrelevant emojis in navigation, decorative icon boxes around every icon, bouncing animations, top-heavy webpage cards floating over empty space, and defaulting to the Inter font.
- **Enforce**:
    - Strict **4dp spatial grid** (`4dp`, `8dp`, `12dp`, `16dp`, `24dp`, `32dp`).
    - **One bright accent moment**: Royal Rose (`Primary`) leads the main CTA and active states.
    - **One primary CTA per screen/state**, anchored in a thumb-zone bottom action dock on primary screens (`maxWidth = 320.dp` for Material button width ergonomics).
    - Functional, scannable native Material 3 surfaces (`TopAppBar`, `Surface` cards/lists with hairline dividers) containing real information.
    - **WCAG AAA High-Contrast Legibility**: `>= 7.3:1` for text and primary button pairs, and `>= 4.8:1` for gold icons and royal accents.
    - Respect system motion settings (`ValueAnimator.areAnimatorsEnabled()` / reduced motion).

## 3. Color Palette (Light Mode Tokens)
Centralize all colors in `ui/theme/Color.kt` so future visual adjustments only require updating tokens.

| Token Name | Hex | Role |
| :--- | :--- | :--- |
| `WarmCream` | `#FAF7F2` | Main app background and top bar surface |
| `SoftIvory` | `#FFFFFF` | Elevated cards, list surfaces, and bottom action dock |
| `BlushTint` | `#F6EAEE` | Subtle tinted surface and emblem backdrop |
| `RoyalRose` | `#942644` | Primary CTA fill, active borders, progress bar (~8.0:1 with white text) |
| `OnRoyalRose` | `#FFFFFF` | Text/icons on primary CTA |
| `BlushContainer` | `#F8E5EA` | Secondary/tonal button container, active chip fill |
| `OnBlushContainer` | `#521527` | Text/icons inside `BlushContainer` (~11.6:1 contrast) |
| `RoyalGold` | `#8C661A` | Minimalist emblem crown, hairline accents, feature glyphs (~4.9:1 on `WarmCream`, ~5.2:1 on `SoftIvory`) |
| `ChampagneTint` | `#F5EEDB` | Soft gold badge background |
| `OnChampagneTint` | `#4E370B` | Text inside gold badges (~9.7:1 contrast) |
| `DeepCharcoal` | `#231F20` | Primary headlines and body text (~15.3:1 on `WarmCream`) |
| `WarmSlate` | `#524A4C` | Secondary labels, helper text, metadata (~8.0:1 on `WarmCream`, ~8.6:1 on `SoftIvory`) |
| `WarmBorder` | `#DCD0C5` | Crisp `1dp` card outlines, dock borders, and horizontal dividers |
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
- **Top Bar**: `76dp` Material 3 `TopAppBar` on `WarmCream` with a `40dp` rounded-square header emblem badge (`10dp` radius, `BlushTint` fill, `1dp` `WarmBorder` stroke, `30dp` `RoyalShieldCrownEmblem`) aligned alongside the stacked brand wordmark (`20sp`/`24sp` Serif) and subtitle, separated by a `1dp` `WarmBorder` hairline divider.
- **Interactive Picker Surface**: `16dp` corner radius (`PdfKnightPickerShape`), `SoftIvory` fill, `1dp` `WarmBorder` stroke, `24dp` internal padding.
- **Cards & Info List Surfaces**: `12dp` corner radius (`PdfKnightCardShape`), flat `0dp` elevation with a crisp `1dp` `WarmBorder` stroke and `1dp` `WarmBorder` internal dividers.
- **Bottom Action Dock**: `SoftIvory` `Surface` with a `1dp` `WarmBorder` top divider and `navigationBarsPadding()`.
- **Primary Buttons**: `10dp` corner radius (`PdfKnightButtonShape`), minimum `52dp`–`54dp` height, and `widthIn(max = 320.dp)` for thumb-zone ergonomics.
- **Preset Chips**: `10dp` corner radius (`PdfKnightChipShape`), clear selected border (`1.5dp` `RoyalRose`) and `BlushContainer` fill.
- **Spacing**: `16dp` horizontal screen padding, `16dp` vertical gap between sections, `12dp`–`16dp` internal card/row padding.

## 6. Indonesian Microcopy Guide (`app/src/main/res/values/strings.xml`)
Keep copy warm, concise, and functional ("say what it does") with a gentle knight-companion touch:

| Key | Indonesian Copy |
| :--- | :--- |
| `app_name` | `PDF Knight` |
| `home_subtitle` | `Pendamping setia untuk urusan PDF Princess` |
| `home_offline_note` | `Semua proses dilakukan langsung di perangkat, tanpa internet dan tanpa unggah berkas.` |
| `home_card_title` | `Ringkas ukuran PDF sesuai target` |
| `home_card_description` | `Pilih berkas PDF lalu tentukan batas ukuran agar pas untuk diunggah.` |
| `home_tap_to_select` | `Ketuk area ini atau tombol di bawah` |
| `home_feature_target_title` | `Target ukuran presisi` |
| `home_feature_target_desc` | `Preset 200 KB, 500 KB, 1000 KB, 2000 KB, atau ukuran khusus` |
| `home_feature_offline_title` | `Diproses offline di perangkat` |
| `home_feature_offline_desc` | `Berkas tidak pernah diunggah ke server mana pun` |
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
- **Dark-Mode Light-Splash Lock (`values/themes.xml`, `values-night/themes.xml`, `PdfKnightApplication`)**:
    - Both `Theme.PDFKnight` and `Theme.PDFKnight.Starting` lock light mode across day and night configurations (`isLightTheme = true`, `android:forceDarkAllowed = false`, `android:colorBackground = @color/warm_cream`, light status and navigation bars; `Theme.PDFKnight.Starting` sets `android:colorBackground` without overriding `android:windowBackground`).
    - `PdfKnightApplication` enforces `UiModeManager.MODE_NIGHT_NO` on Android 12+ (`API 31+`) during startup, and `MainActivity` sets the splash container background to `WarmCream` immediately before running the exit fade.
- **Native Starting Splash (`Theme.PDFKnight.Starting`)**:
    - Backed by `androidx.core:core-splashscreen` (`windowSplashScreenBackground = @color/warm_cream`, `windowSplashScreenAnimatedIcon = @drawable/avd_splash_emblem`, `windowSplashScreenAnimationDuration = 1000`, `postSplashScreenTheme = @style/Theme.PDFKnight`, plus matching `android:windowSplashScreen*` attributes on API 31+).
    - `avd_splash_emblem` animates `ic_splash_emblem` (`108x108` viewport shifted `+2.0` viewport units downward so the `-12.0` pre-settle crown remains safely inside Android 12+'s circular splash mask): the shield scales `0.82` -> `1.0` (`500ms`) and fades in (`360ms`), while the crown holds `240ms` at `-12.0`, fades in (`420ms`), and settles smoothly to `0.0` (`520ms`, `linear_out_slow_in`, zero bounce).
    - `MainActivity` holds cold start up to `1000ms` (with a `120ms` fallback buffer, bypassed immediately if `!ValueAnimator.areAnimatorsEnabled()`), fades the splash out (`300ms`, `fast_out_slow_in`) with a subtle `1.06x` icon scale, and hands off `isEntranceReady` to `HomeScreen`.
- **Centralized Compose Motion (`ui/theme/Motion.kt`)**:
    - `PdfKnightMotion` standardizes durations (`160ms` press feedback, `280ms` dock entrance, `320ms` card/crown entrance, `70ms` stagger, `2600ms` calm idle medallion float and concentric ring pulse) and subtle tactile scales (`0.985f` cards, `0.98f` primary CTA) using `FastOutSlowInEasing` and `EaseInOutSine`.
    - In `DocumentPickerSurface`, when `!reducedMotion && !LocalInspectionMode.current`, a calm `2600ms` idle loop gently floats the `48dp` medallion (`-2.5dp` to `2.5dp`), pulses a `1dp` `RoyalRose` concentric ring (`64dp -> 80dp`, `0.26f -> 0f` alpha) inside a fixed `80dp` container (zero layout shift), and glides the `16dp` `DownwardCueGlyph` (`0dp` to `2.5dp`) beside the tap prompt.
    - `rememberReducedMotionEnabled()` inspects `ValueAnimator.areAnimatorsEnabled()` (returning `false` in `LocalInspectionMode` so Android Studio `@Preview` renders the settled state) to disable entrance translations, idle loops, and press scaling when reduced motion is active.
    - Strictly avoid bouncing/rubbery springs, flashy idle loops, or unguarded cold-start blocking delays.
