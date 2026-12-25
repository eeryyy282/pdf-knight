# Product Requirements Document (PRD): PDF Knight

## 1. Overview
**PDF Knight** is an offline-first Android utility app built as a personal companion for Yulti to handle daily PDF tasks reliably. Phase 1 focuses strictly on **target-size PDF compression** so documents meet strict upload limits (such as job portals, civil service portals, and administrative forms) without trial-and-error quality guessing.

All processing runs locally on the device. No files are uploaded to external servers, and no user account or internet connection is required.

## 2. Target Platform & Technical Stack
- **App Name**: PDF Knight
- **Package Name**: `com.airi.pdfknight`
- **Platform**: Android (`minSdk = 26`, `compileSdk = 37`, `targetSdk = 37`, AGP `9.5.3`, Kotlin `2.5.0`, Gradle `9.6.0`)
- **Language & UI**: Kotlin, Jetpack Compose (Material 3, pure-light royal companion theme)
- **Concurrency**: Kotlin Coroutines & Flow (`Dispatchers.IO` / `Dispatchers.Default`)
- **PDF Engine**: Hybrid approach using `com.tom-roush:pdfbox-android:2.0.27.0` combined with native Android `android.graphics.pdf.PdfRenderer` for fast page preview and raster fallback.
- **Storage & Sharing**: Android Storage Access Framework (SAF via `OpenDocument` / `CreateDocument`) and `FileProvider` for sharing, paired with an explicit non-exported `ShareTargetChosenReceiver` chooser callback (`IntentSender`) to track Share Sheet completion accurately. No legacy broad storage permissions required.
- **Architecture**: Clean modular separation (`ui`, `domain`, `data/pdf`) with atomic Git commits per milestone and GitHub Actions CI (`.github/workflows/ci.yml`).
- **Phase 1 Status**: **Release-Ready** (unit tests, Android Lint, debug APK, unsigned R8 release APK verified).

## 3. Scope

### Phase 1: MVP (Current Focus)
1. **Single PDF Selection**:
    - Pick a `.pdf` document via SAF.
    - Validate readable PDF structure and display file metadata: file name, original size (formatted in KB/MB), and page count.
2. **Target Size Selection**:
    - Quick presets: `200 KB`, `500 KB`, `1000 KB`, `2000 KB`.
    - Custom target input via a dedicated **in-app custom numpad modal sheet** (`CustomSizeNumpadSheet`) with a `KB` / `MB` unit toggle, Indonesian decimal comma support, and live validation (`CustomNumpadReducer`).
    - **Conservative Byte Limit Rule**: Because upload portals vary between decimal KB (`1000` bytes) and binary KiB (`1024` bytes), the engine targets strictly below `targetKb * 1000` bytes (with an internal safety window of roughly 90% to 96% of that limit) so output files reliably pass strict upload validators.
3. **Advanced Options**:
    - Optional **Grayscale Mode** toggle (`Mode Hitam Putih`, off by default) to further shrink photo-heavy documents when color is not required.
4. **Hybrid 2-Stage Compression Engine**:
    - **Pre-check**: If the input file is already `<= targetBytes`, do not silently degrade quality. Notify the user that the file already meets the target and let them choose a smaller custom target or pick another file.
    - **Stage 1 - Smart Optimization (Text Preserved)**:
        - Load PDF using `MemoryUsageSetting.setupTempFileOnly()` to prevent Out-Of-Memory (OOM) crashes on large documents.
        - Strip redundant metadata and embedded thumbnails.
        - Re-encode embedded `PDImageXObject` assets using binary search (`CompressionBinarySearch`) over ordered profiles (`CompressionProfiles`) with **resolution-aware long-edge capping**, **progressive 2x halving downscaling**, a **small color image skip guard** (`< 15 KB` unchanged unless grayscale is enabled), and a **no-inflation guard** (rejects re-encoded streams that are not strictly smaller).
        - Enforce Stage 1 readability floors:
            - **Color**: `1200 px` long-edge ceiling / JPEG quality `58`.
            - **Grayscale**: `1100 px` long-edge ceiling / JPEG quality `54`.
        - Apply grayscale conversion if enabled.
        - If output size `<= targetBytes`, stop and return result with status `TEXT_PRESERVED`.
    - **Stage 2 - Exact-Size Fallback (Rasterized)**:
        - Triggered automatically only if Stage 1 cannot meet `targetBytes` (for example, heavily styled multi-page scans or large embedded fonts).
        - Render pages via `PdfRenderer`, prioritizing DPI downscaling before aggressive JPEG quality drops using binary search.
        - Enforce Stage 2 readability floors:
            - **Color**: `105 DPI` / JPEG quality `50`.
            - **Grayscale**: `96 DPI` / JPEG quality `48`.
        - Return result with status `RASTERIZED_EXACT` so the UI transparently informs the user.
    - **Unreachable Target Handling**:
        - If the smallest readable output at the Stage 1 / Stage 2 floors still exceeds `targetBytes`, select the best candidate among Stage 1, Stage 2, and original (`CompressionOutcomePolicy`) and return status `BEST_EFFORT_OVER_TARGET` with an explicit notice so the user can inspect readability before deciding.
    - **Cancellation & Cache Hygiene**:
        - Compression must be cancellable mid-run via Coroutine cancellation.
        - All intermediate temporary files in `cacheDir` must be cleaned up on completion, cancellation, error, and app startup.
5. **Result Verification, Preview & Export (`ResultExportState` Option B)**:
    - Display original size, final size, percentage saved, animated comparison bar, and compression mode badge.
    - Built-in page-by-page preview (via `PdfRenderer` with zoom support) so the user can verify text legibility before saving.
    - **Export State Tracking (`ResultExportState`)**:
        - `UNSAVED`: initial state on every new compression run; no extra status pill. Navigating away (`Ubah Target`, `Kompres Berkas Lain`, or system Back) displays the warning confirmation sheet (`"Hasil PDF belum disimpan"`).
        - `SHARED_ONLY`: entered strictly when the user picks a destination app inside the official Android Share Sheet (`Intent.createChooser` with `IntentSender` -> explicit non-exported `ShareTargetChosenReceiver` -> `ShareCompletionBus`). Pressing Back from the Share Sheet does **not** trigger this state. Displays a permanent `"Sudah dibagikan"` badge. Navigating away opens the neutral Option B sheet (`"Simpan salinan di HP juga?"`, primary `"Simpan ke HP"`, secondary `"Lanjut Tanpa Simpan"`).
        - `SAVED`: entered strictly after SAF `CreateDocument` export succeeds without error. Never downgraded back to `SHARED_ONLY` if shared afterward. Displays a permanent `"Sudah disimpan"` badge and updates the primary CTA to `"Simpan Salinan PDF"`. Navigating away bypasses the confirmation sheet completely with zero friction.
    - **Save**: Export to user-chosen location via SAF (`CreateDocument`) with default name `{original_name}_compressed.pdf`.
    - **Share**: Share directly via Android Share Sheet using `FileProvider`.
    - **Clean Home Screen**: No persistent compression history list or cluttered dashboard on the main screen.

### Phase 2: Future Roadmap (Out of Scope for Phase 1)
- Merge multiple PDFs into a single file.
- Reorder pages via drag-and-drop.
- Rotate individual or all pages (0, 90, 180, 270 degrees / portrait-landscape switching) losslessly via `PdfBox-Android`.
- *Note*: Do not write dead or stubbed Phase 2 code in Phase 1. Keep `data/pdf` cleanly modularized around focused interfaces so Phase 2 integrates smoothly later.

## 4. Edge Cases & Error Handling
- **Encrypted / Password-Protected PDFs**: Detect cleanly and show a clear Indonesian message stating locked PDFs are not supported yet.
- **Corrupt / Non-PDF / 0-Byte Files**: Fail fast with a friendly generic Indonesian message; log technical details safely in debug logs without leaking file contents or sensitive paths.
- **Invalid Custom Target**: Reject empty, zero, or negative inputs inline before starting compression.
- **Low-Memory Devices**: Recycle `Bitmap` instances immediately after page encoding and keep PDFBox disk-backed.

## 5. Language & Localization Policy
- **English Only**: All code identifiers, comments, technical documentation, logs, and Git commits.
- **Indonesian UI Copy**: All user-facing text must be externalized in `app/src/main/res/values/strings.xml` (no hardcoded Indonesian strings inside Kotlin files).