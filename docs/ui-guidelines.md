# UI & Design Guidelines: PDF Knight

## 1. Visual Direction
**PDF Knight** blends a warm, royal princess-and-knight companion aesthetic with crisp, modern native Android utility design featuring the **Gemooww** royal capybara mascot. The interface feels personal, calm, and trustworthy — never loud, cartoonish, or visually cluttered.

## 2. Anti-AI Slop & Native Ergonomics Rules (Strict)
- **Avoid**: Purple gradients, neon/glow effects, glossy decorative blobs, excessive pill badges above headlines, tiny ALL CAPS eyebrow labels, irrelevant emojis in navigation, bouncing animations, top-heavy webpage cards floating over empty space, and defaulting to the Inter font.
- **Enforce**:
    - Strict **4dp spatial grid** (`4dp`, `8dp`, `12dp`, `16dp`, `24dp`, `32dp`).
    - **One bright accent moment**: `RoyalRose` (`#942644`) leads the primary CTA and active states.
    - **One primary CTA per screen/state** (`maxWidth = 320.dp` for Material button ergonomics).
    - Borderless tonal Material 3 surfaces (`TopAppBar`, elevated `SoftIvory` hero cards, `WarmSand` secondary tonal containers).
    - **WCAG AAA High-Contrast Legibility**: `>= 7.3:1` for body text and primary button pairs (`OnRoyalRose` `#FFFFFF` on `RoyalRose` `#942644` is `~8.0:1`), and `>= 4.4:1` for `RoyalGold` glyphs on tonal surfaces.
    - Respect system motion settings (`ValueAnimator.areAnimatorsEnabled()` / reduced motion).

## 3. Color Palette (Light Mode Tokens)
Centralized in `ui/theme/Color.kt`. Pure light theme is locked across day/night configurations (`PdfKnightApplication` + `values*/themes.xml`).

| Token Name | Hex | Role |
| :--- | :--- | :--- |
| `WarmCream` | `#FAF7F2` | Main app background and top bar surface |
| `SoftIvory` | `#FFFFFF` | Elevated borderless hero cards and modal sheets |
| `WarmSand` | `#F2EBE1` | Borderless tonal secondary feature cards, neutral buttons, comparison track |
| `BlushTint` | `#F6EAEE` | Subtle tinted surface, medallion halo, neutral confirmation backdrop, `Sudah dibagikan` pill |
| `RoyalRose` | `#942644` | Primary CTA fill, active borders, progress bar (~8.0:1 with white text) |
| `OnRoyalRose` | `#FFFFFF` | Text/icons on primary CTA |
| `BlushContainer` | `#F8E5EA` | Secondary/tonal button container (`Pratinjau`), active chip fill |
| `OnBlushContainer` | `#521527` | Text/icons inside `BlushContainer` / `BlushTint` badges (~11.6:1 contrast) |
| `SplashRoyalRose` | `#972844` | Unified OS starting window & Compose splash canvas (`@color/ic_launcher_background`) |
| `SplashGoldCrown` | `#D4AC58` | Antique gold splash hairline and twinkling perimeter stars |
| `SplashChampagneText` | `#FDF4DC` | Soft champagne gold `"Only For Princess"` dedication and splash watermark |
| `RoyalGold` | `#8C661A` | Minimalist emblem crown, feature glyphs, new-file row glyph |
| `ChampagneTint` | `#F5EEDB` | Soft gold badge background (`Mode target ketat diterapkan`) |
| `OnChampagneTint` | `#4E370B` | Text inside gold badges (~9.7:1 contrast) |
| `DeepCharcoal` | `#231F20` | Primary headlines and body text (~15.3:1 on `WarmCream`) |
| `WarmSlate` | `#524A4C` | Secondary labels, helper text, metadata, watermark footer |
| `WarmBorder` | `#DCD0C5` | Subtle `1dp` input outlines, drag handles, comparison bar track |
| `SageSuccess` | `#19543A` | Compression savings badge, `Sudah disimpan` badge, success accents |
| `SageTint` | `#E6F4EC` | Success badge background |
| `AmberWarning` | `#7A4100` | Best-effort over-target warning text/icon |
| `AmberTint` | `#FFF2DB` | Warning notice container and `UNSAVED` confirmation halo |
| `CrimsonError` | `#981B1E` | Error text and destructive-tinted secondary confirmation text |
| `CrimsonTint` | `#FDECEE` | Error banner background and `UNSAVED` secondary button fill |

## 4. Typography
- **Brand Wordmark & Hero Display**: Refined Serif (`FontFamily.Serif`) reserved strictly for `displayLarge`, `displayMedium`, `displaySmall`, `headlineLarge`, and `headlineMedium`.
- **Functional UI Titles, Body, Buttons & Metrics**: Clean humanist Sans-Serif (`FontFamily.SansSerif`) for `headlineSmall`, `titleLarge`, `titleMedium`, `titleSmall`, body copy, and labels.
- **Numeric Alignment**: Apply `withTabularNumerals()` (`fontFeatureSettings = "tnum"`) on file sizes, page counts, numpad digits, and percentages.

## 5. Gemooww Mascot Assets (`app/src/main/res/drawable-nodpi/`)
All 6 mascot illustrations are stored as **512x512 transparent RGBA WebP** assets (`lossy-q90`, total `227,902` bytes vs `1,744,267` bytes original PNGs, `-86.9%`):

| Drawable | Screen / State | Halo / Treatment |
| :--- | :--- | :--- |
| `gemooww_splash.webp` | `PdfKnightSplashOverlay` | `SoftIvory` circle medallion framed by `SplashGoldCrown` ring & twinkling stars on `#972844` |
| `gemooww_idle.webp` | `HomeScreen` (`Idle`) | `BlushTint` medallion with calm idle float & subtle pulsing concentric ring |
| `gemooww_setup.webp` | `Validating` & `FileSelected` | `BlushTint` circular medallion |
| `gemooww_compressing.webp` | `CompressingContent` | `BlushTint` circular medallion with calm float |
| `gemooww_success.webp` | `ResultReady` (`TEXT_PRESERVED`, `RASTERIZED_EXACT`, `ALREADY_WITHIN_TARGET`) | `SageTint` ring medallion |
| `gemooww_alert.webp` | `ResultReady` (`BEST_EFFORT_OVER_TARGET`) & `KnightConfirmationSheet` | `AmberTint` halo for warnings, `BlushTint` halo for neutral Option B / leave-file sheets |

## 6. Key Components & Surfaces
- **Top Bar**: Borderless `76dp` Material 3 `TopAppBar` on `WarmCream` with a `42dp` `BlushContainer` squircle housing `RoyalShieldCrownEmblem`.
- **Global Footer**: `KnightWatermarkFooter(modifier, textColor)` renders `"Dibuat Sepenuh Hati oleh Kesatriamu, @eeryyy282"` on `HomeScreen` and `PdfKnightSplashOverlay` (`SplashChampagneText` variant).
- **Custom Numpad Sheet (`CustomSizeNumpadSheet`)**: Modal bottom sheet with large tabular size display, `KB`/`MB` segmented toggle, 3x4 tactile keypad (including comma decimal and backspace/long-press clear), and inline validation.
- **Result Comparison Bar (`VisualComparisonCard`)**: `WarmSand` card displaying `Ukuran awal` -> `Ukuran hasil` in tabular numerals, `Hemat X%` `SageTint` pill, and animated horizontal fill bar.
- **Export Status Badges (`ResultReadyContent`)**: Paired alongside the compression mode badge in a `FlowRow`:
    - `SAVED`: `SageTint` pill with `CheckmarkGlyph` + `"Sudah disimpan"` in `SageSuccess`.
    - `SHARED_ONLY`: `BlushTint` pill with `ShareNodesGlyph` + `"Sudah dibagikan"` in `OnBlushContainer`.
    - `UNSAVED`: omitted to keep layout calm.
- **Confirmation Sheets (`KnightConfirmationSheet`)**:
    - `UNSAVED` / `CANCEL_COMPRESSION`: Warning tone (`AmberTint` halo, `CrimsonTint` / `CrimsonError` secondary CTA).
    - `SHARED_ONLY` (Option B) / `LEAVE_FILE_SELECTED`: Neutral tone (`BlushTint` halo, `WarmSand` / `DeepCharcoal` secondary CTA).
    - `SAVED`: Sheet is bypassed entirely.

## 7. Active Indonesian Microcopy Guide (`app/src/main/res/values/strings.xml`)
All user-facing copy is externalized in `strings.xml` (no hardcoded Indonesian in Kotlin). Key strings:

| Key | Indonesian Copy |
| :--- | :--- |
| `app_name` | `PDF Knight` |
| `splash_dedication` | `Only For Princess` |
| `home_subtitle` | `Pendamping setia untuk urusan PDF Princess` |
| `btn_pick_pdf` | `Pilih Dokumen PDF` |
| `btn_change_short` | `Ganti` |
| `label_target_size` | `Pilih Target Ukuran` |
| `label_custom_target_title` | `Ukuran Khusus` |
| `label_grayscale_toggle` | `Mode Hitam Putih` |
| `btn_compress_now` | `Ringkas PDF Sekarang` |
| `btn_cancel` | `Batalkan` |
| `stage_step_1_label` | `Tahap 1 · Optimasi Cerdas` |
| `stage_step_2_label` | `Tahap 2 · Penyesuaian Ketat` |
| `result_title_success` | `Misi selesai!` |
| `result_title_best_effort` | `Hasil terkecil tercapai` |
| `badge_text_preserved` | `Teks tetap bisa disalin` |
| `badge_rasterized_exact` | `Mode target ketat diterapkan` |
| `badge_result_saved` | `Sudah disimpan` |
| `badge_result_shared` | `Sudah dibagikan` |
| `btn_save_pdf` | `Simpan PDF` |
| `btn_save_pdf_again` | `Simpan Salinan PDF` |
| `btn_preview_short` | `Pratinjau` |
| `btn_share_pdf` | `Bagikan` |
| `btn_adjust_target` | `Ubah Target` |
| `btn_compress_another` | `Kompres Berkas Lain` |
| `confirm_unsaved_adjust_title` | `Hasil PDF belum disimpan` |
| `confirm_save_first` | `Simpan PDF Dulu` |
| `confirm_shared_copy_title` | `Simpan salinan di HP juga?` |
| `confirm_shared_copy_message` | `PDF ini sudah dibagikan, tapi belum tersimpan di penyimpanan perangkat.` |
| `confirm_save_to_device` | `Simpan ke HP` |
| `confirm_continue_without_saving` | `Lanjut Tanpa Simpan` |
| `watermark_footer` | `Dibuat Sepenuh Hati oleh Kesatriamu, @eeryyy282` |

## 8. Splash Screen & Motion System
- **Instant OS Splash Handoff**: `Theme.PDFKnight` inherits from pure-light `android:Theme.Material.Light.NoActionBar` across day/night with `#972844` window background. On API 31+ (`values-v31` / `values-night-v31`), `windowSplashScreenAnimatedIcon = @drawable/ic_splash_transparent` and `windowSplashScreenAnimationDuration = 0` eliminate duplicate system icons and hand off seamlessly to `PdfKnightSplashOverlay`.
- **Centralized Motion (`ui/theme/Motion.kt`)**: Uses `FastOutSlowInEasing`, `EaseInOutSine`, subtle tactile press scaling (`0.985f` hero card), calm idle float, and `rememberReducedMotionEnabled()` (`ValueAnimator.areAnimatorsEnabled()`). Zero bouncing/rubbery springs.
