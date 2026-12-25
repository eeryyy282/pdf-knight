# PDF Knight

[![Android CI](https://github.com/eeryyy282/pdf-knight/actions/workflows/ci.yml/badge.svg)](https://github.com/eeryyy282/pdf-knight/actions/workflows/ci.yml)

**PDF Knight** is an offline-first Android utility built as a personal companion app for reliably compressing PDF documents to hit strict portal upload limits — with zero cloud uploads, zero accounts, and zero trial-and-error quality guessing.

> *Dibuat Sepenuh Hati oleh Kesatriamu, @eeryyy282*

---

## Phase 1 Features (Release-Ready)
- **Single-Flow SAF Import & Export**: Pick PDFs via `OpenDocument`, save via `CreateDocument` (`{original}_compressed.pdf`), and share via `FileProvider` with zero legacy broad storage permissions.
- **Target Presets & Custom In-App Numpad**: `200 KB`, `500 KB`, `1 MB`, `2 MB`, or a custom target via `CustomSizeNumpadSheet` supporting `KB`/`MB`, Indonesian decimal commas, and conservative byte ceilings (`targetKb * 1000` safety window).
- **Hybrid 2-Stage Offline Compression Engine**:
  - **Stage 1 (Text Preserved)**: Disk-backed PDFBox optimization, metadata stripping, resolution-aware image capping, progressive 2x halving downscale, `< 15 KB` small color image preservation, and no-inflation guard (`1200 px / Q58` color, `1100 px / Q54` grayscale floors).
  - **Stage 2 (Raster Fallback)**: `PdfRenderer`-based binary-searched rasterization only when Stage 1 cannot meet target (`105 DPI / Q50` color, `96 DPI / Q48` grayscale floors).
  - **Best-Effort Handling**: Transparently returns the smallest readable output if a target falls below legibility floors, with an amber warning and one-tap preview.
- **Grayscale Mode**: Optional toggle (`Mode Hitam Putih`) for further reduction on documents that do not need color.
- **Built-In Zoomable Page Preview**: Inspect every page lazily via `PdfRenderer` before saving.
- **Option B Export Safety (`ResultExportState`)**:
  - Detects actual Android Share Sheet target selection via explicit non-exported `ShareTargetChosenReceiver` (`IntentSender` callback).
  - Shows permanent `"Sudah disimpan"` or `"Sudah dibagikan"` badges on `ResultReady`.
  - Bypasses confirmation dialogs completely once `SAVED`, offers a neutral `"Simpan salinan di HP juga?"` prompt when `SHARED_ONLY`, and warns strongly when `UNSAVED`.
- **Gemooww Companion Visuals**: Pure-light Material 3 royal aesthetic with 6 transparent 512x512 WebP mascot illustrations (`-86.9%` vs original PNGs) and adaptive launcher icons.

## Architecture
```text
app/src/main/java/com/airi/pdfknight/
├── MainActivity.kt                  # Edge-to-edge host, SAF launchers, ShareCompletionBus collector
├── PdfKnightApplication.kt          # Forces light mode (API 31+), initializes PDFBox & cache cleanup
├── data/pdf/
│   ├── PdfCompressionEngine.kt      # Hybrid Stage 1/2 engine (PdfBox-Android + PdfRenderer)
│   ├── PdfFileStore.kt              # SAF import/export, FileProvider sharing + chooser IntentSender
│   ├── ShareTargetChosenReceiver.kt # Non-exported BroadcastReceiver + ShareCompletionBus
│   ├── PdfInspector.kt              # PDF validation, encryption detection, metadata extraction
│   └── PdfCacheManager.kt           # Scoped cacheDir temp files & startup cleanup
├── domain/
│   ├── compression/                 # Pure Kotlin policies: profiles, binary search, formatter, numpad
│   └── model/                       # CompressionRequest/Result/Stage/Status & typed exceptions
└── ui/
    ├── components/                  # RoyalShieldCrownEmblem
    ├── home/                        # CompressionViewModel, HomeScreen, FileSelected, Numpad, Compressing, ResultReady, ConfirmationSheet
    ├── preview/                     # PdfPreviewDialog (lazy PdfRenderer + pinch/double-tap zoom)
    ├── splash/                      # PdfKnightSplashOverlay
    └── theme/                       # Pure-light tokens, typography (tnum), motion helpers
```

## Tech Stack
- **Android**: `minSdk = 26`, `compileSdk = 37`, `targetSdk = 37`
- **Build**: Gradle `9.6.0`, AGP `9.5.3`, Kotlin `2.5.0`, JDK `25`
- **UI**: Jetpack Compose (BOM `2026.09.00`), Material 3
- **Async**: Kotlin Coroutines & Flow (`1.11.0`)
- **PDF**: `com.tom-roush:pdfbox-android:2.0.27.0` + `android.graphics.pdf.PdfRenderer`
- **Testing**: JUnit 4 + `kotlinx-coroutines-test` (`52` unit tests across 9 suites)

## Local Build & Verification
### Windows PowerShell (Android Studio JBR)
```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleRelease --console=plain
```

### Linux / macOS (GitHub Actions CI)
```bash
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug --console=plain
```

> Release builds are unsigned by default in this repo (no keystores or passwords are committed). R8 optimization + resource shrinking run on `:app:assembleRelease`, with defensive rules in `app/src/main/keepRules/rules.keep`.

## Documentation
- [Product Requirements Document](docs/prd.md)
- [User Flow & State Machine](docs/user-flow.md)
- [UI & Design Guidelines](docs/ui-guidelines.md)
- [Agent Guidelines](AGENTS.md)

## Phase 2 Roadmap (Planned — Not Yet Implemented)
- Merge multiple PDFs into a single document
- Split & extract selected page ranges
- Reorder pages via drag-and-drop
- Lossless page rotation (`0° / 90° / 180° / 270°`) via `PdfBox-Android`
