# User Flow & State Specification: PDF Knight (Phase 1)

## 1. Primary Flow Overview
PDF Knight uses a focused, single-flow experience without history clutter. The user moves linearly from the Gemooww splash reveal to picking a PDF, choosing a target, compressing, verifying, and exporting.

```text
[OS Starting Window (#972844)] -> [Gemooww Splash Overlay]
     |  (Auto-fades once; skipped on config change / reduced motion)
     v
[Idle / Home]  (Double-back exits app)
     |
     v  (Tap "Pilih Dokumen PDF" -> SAF Picker)
[Validating PDF] ---> (Cancel / Back) ---> [Idle / Home]
     |           ---> (Error: Encrypted / Corrupt) ---> [Error Banner on Idle]
     v  (Valid PDF Metadata Loaded)
[File Selected & Target Setup]
     |  - Pick preset (200 KB / 500 KB / 1 MB / 2 MB)
     |  - Or tap "Ukuran Khusus" -> [CustomSizeNumpadSheet] (KB / MB, comma decimal)
     |  - Toggle "Mode Hitam Putih" (Grayscale, off by default)
     |  - Back -> Confirmation Sheet (LEAVE_FILE_SELECTED)
     |
     v  (Tap "Ringkas PDF Sekarang")
     |--> (If original <= target) --> [Inline Notice: File already smaller than target]
     |
     v
[Compressing]
     |  - Live Stage 1 / Stage 2 status + Gemooww animation + "Batalkan"
     |  - Cancel / Back -> Confirmation Sheet (CANCEL_COMPRESSION)
     |  - Confirmed cancel restores [File Selected] with prior settings & deletes temp files
     |
     v  (Compression Finished -> ResultExportState.UNSAVED)
[Result Ready]
     |  - Before/After comparison card + animated bar + % reduction + mode badge
     |  - Permanent export pill:
     |      * UNSAVED     -> no export badge
     |      * SHARED_ONLY -> "Sudah dibagikan" (after Share Sheet target picked)
     |      * SAVED       -> "Sudah disimpan" (after SAF save succeeds; immutable vs share)
     |  - Tap "Pratinjau" -> [Fullscreen Page Preview Modal] -> Back
     |  - Tap "Simpan PDF" / "Simpan Salinan PDF" -> SAF CreateDocument -> SAVED + Snackbar
     |  - Tap "Bagikan" -> Android Share Sheet via FileProvider + IntentSender callback
     |      * Selecting a target app fires ShareTargetChosenReceiver -> UNSAVED -> SHARED_ONLY
     |      * Pressing Back in Share Sheet leaves exportState unchanged
     |  - Tap "Ubah Target", "Kompres Berkas Lain", or Back:
     |      * SAVED       -> Immediate bypass (zero confirmation sheet)
     |      * SHARED_ONLY -> Neutral Option B sheet ("Simpan salinan di HP juga?")
     |      * UNSAVED     -> Warning sheet ("Hasil PDF belum disimpan")
```

## 2. UI State Machine

| State | Primary Content Displayed | Primary CTA | Secondary / Guarded Actions |
| :--- | :--- | :--- | :--- |
| `SplashOverlay` | `#972844` canvas, Gemooww portrait (`gemooww_splash.webp`), star perimeter, `"PDF Knight"`, `"Only For Princess"`, watermark | Auto-advances to `Idle` | Skipped on rotation or reduced motion |
| `Idle` | `TopAppBar`, Gemooww idle hero card (`gemooww_idle.webp`), preset preview chips, 2 tonal feature cards, watermark | `Pilih Dokumen PDF` | System Back twice within 2s exits app (Snackbar prompt) |
| `Validating` | Gemooww setup card (`gemooww_setup.webp`), linear progress bar, file name | None | System Back cancels import immediately & deletes temp file |
| `FileSelected` | File summary card, target summary with estimated savings, 2x2 preset grid, `Ukuran Khusus` row (opens `CustomSizeNumpadSheet`), `Mode Hitam Putih` switch | `Ringkas PDF Sekarang` | `Ganti` (re-pick PDF); System Back opens `LEAVE_FILE_SELECTED` sheet |
| `Compressing` | Gemooww compressing card (`gemooww_compressing.webp`), stage pill (Stage 1 vs Stage 2), linear progress | `Batalkan` | Inputs locked; `Batalkan` / Back opens `CANCEL_COMPRESSION` warning sheet |
| `ResultReady` | Gemooww result medallion (`gemooww_success.webp` or `gemooww_alert.webp`), mode badge, optional export pill (`Sudah dibagikan` / `Sudah disimpan`), `VisualComparisonCard`, `Langkah selanjutnya` rows | `Simpan PDF` (or `Simpan Salinan PDF` when `SAVED`) | `Pratinjau`, `Bagikan`, `Ubah Target`, `Kompres Berkas Lain` (guarded by `ResultExportState`) |
| `Error` | Inline `ErrorBannerCard` on `Idle` or `FileSelected` explaining issue in Indonesian | Retry / pick another file | Dismiss (`Tutup pesan`) |

## 3. `ResultExportState` Confirmation Policy (Option B)

| `exportState` | Badge on `ResultReady` | Primary Save CTA | `Ubah Target` / `Kompres Berkas Lain` / Back Behavior |
| :--- | :--- | :--- | :--- |
| `UNSAVED` | None | `Simpan PDF` | Opens **warning** `KnightConfirmationSheet` (`AmberTint`, `"Hasil PDF belum disimpan"`, primary `"Simpan PDF Dulu"`, destructive-tinted secondary confirm). |
| `SHARED_ONLY` | `Sudah dibagikan` (`BlushTint`) | `Simpan PDF` | Opens **neutral Option B** `KnightConfirmationSheet` (`BlushTint`, `"Simpan salinan di HP juga?"`, primary `"Simpan ke HP"`, neutral `"Lanjut Tanpa Simpan"`). |
| `SAVED` | `Sudah disimpan` (`SageTint`) | `Simpan Salinan PDF` | **Bypasses confirmation sheet completely** and executes navigation immediately. Cannot be downgraded back to `SHARED_ONLY` if shared afterward. |

Tapping the confirmation sheet's primary button (`"Simpan PDF Dulu"` or `"Simpan ke HP"`) dismisses the sheet and immediately launches SAF `CreateDocument`.

## 4. Detailed Branch Handling

### Branch A: File Already Meets Target Size
1. User selects a 180 KB PDF and chooses the 200 KB preset.
2. App displays an inline notice (`Berkas sudah lebih kecil dari target yang dipilih.`) and disables `Ringkas PDF Sekarang` until a smaller target is chosen.

### Branch B: Best-Effort Over Target
1. User selects a heavy scanned PDF and requests a very small target (e.g. 200 KB).
2. Engine runs Stage 1 (`1200 px / Q58` color, `1100 px / Q54` grayscale) and Stage 2 down to the strict readability floor (`105 DPI / Q50` color, `96 DPI / Q48` grayscale).
3. If even the smallest readable output exceeds `targetBytes`, `CompressionOutcomePolicy` selects the smallest candidate among Stage 1, Stage 2, and the original file, and `ResultReady` renders `BEST_EFFORT_OVER_TARGET` with `gemooww_alert.webp` and an amber notice recommending `Pratinjau` or `Mode Hitam Putih`.

### Branch C: Custom Target Numpad (`CustomSizeNumpadSheet`)
1. Tapping `Ukuran Khusus` or the target summary edit button opens a borderless modal sheet with an in-app numeric keypad, `KB`/`MB` toggle, Indonesian decimal comma input, backspace/long-press clear, and inline validation (`>= 10 KB`, `<= 1 GB`).
2. Valid entries apply immediately via `onApplyCustomTarget`; invalid entries keep the previous valid target intact.

### Branch D: Preview Modal (`PdfPreviewDialog`)
1. Accessible from `ResultReady` via `Pratinjau`.
2. Renders pages lazily via `PdfRenderer` with a page counter (`Halaman 1 dari 5`), previous/next navigation, and pinch/double-tap zoom. System Back closes the modal without leaving `ResultReady`.
