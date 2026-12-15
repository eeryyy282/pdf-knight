# User Flow & State Specification: PDF Knight (Phase 1)

## 1. Primary Flow Overview
PDF Knight uses a focused, clean single-flow experience without history clutter. The user moves linearly from picking a file to exporting a verified compressed PDF.

```text
[Idle / Home]
     |
     v  (Tap "Pilih Dokumen PDF" -> SAF Picker)
[Validating PDF] ---> (Error: Encrypted / Corrupt) ---> [Error Banner on Home]
     |
     v  (Valid PDF Metadata Loaded)
[File Selected & Target Setup]
     |  - Choose preset (200 / 500 / 1000 / 2000 KB) or Custom KB/MB
     |  - Optional: Expand "Opsi Lanjutan" -> Toggle Grayscale
     |
     v  (Tap "Ringkas PDF Sekarang")
     |--> (If original <= target) --> [Inline Notice: File already smaller than target]
     |
     v
[Compressing]
     |  - Shows live stage status + progress + "Batalkan" button
     |  - Cancel returns cleanly to [File Selected] and deletes temp files
     |
     v  (Compression Finished)
[Result Ready]
     |  - Before/After size card + % reduction + mode badge
     |  - Tap "Pratinjau Hasil" -> [Fullscreen Page Preview Modal] -> Back
     |  - Tap "Simpan PDF" -> SAF CreateDocument -> Success Snackbar
     |  - Tap "Bagikan" -> Android Share Sheet via FileProvider
     |  - Tap "Kompres Berkas Lain" -> Clears temp file & resets to [Idle / Home]
```

## 2. UI State Machine

| State | Primary Content Displayed | Primary CTA | Secondary Actions |
| :--- | :--- | :--- | :--- |
| `Idle` | PDF Knight header + warm greeting + single upload card | `Pilih Dokumen PDF` | None |
| `FileSelected` | Selected file summary card (name, pages, original size) + target preset chips + custom size input + collapsed `Opsi Lanjutan` (Grayscale toggle) | `Ringkas PDF Sekarang` | `Ganti Berkas` (swap selected PDF) |
| `Compressing` | Calm progress indicator + active stage label (smart optimization vs exact-size pass) | `Batalkan` (outlined/secondary style) | None (inputs locked) |
| `ResultReady` | Before/After size comparison card, reduction %, mode indicator (`TEXT_PRESERVED`, `RASTERIZED_EXACT`, or `BEST_EFFORT_OVER_TARGET` notice), preview trigger | `Simpan PDF` | `Bagikan`, `Pratinjau Hasil`, `Kompres Berkas Lain` |
| `Error` | Clear inline alert card explaining what went wrong in friendly Indonesian | `Pilih Berkas Lain` or `Coba Lagi` | Dismiss |

## 3. Detailed Branch Handling

### Branch A: File Already Meets Target Size
1. User selects a 180 KB PDF and chooses the 200 KB preset.
2. App displays a gentle inline notice on the selection screen stating the file is already smaller than the target (`Berkas sudah lebih kecil dari target yang dipilih.`).
3. User can adjust to a smaller custom target or pick another file without wasting time or degrading clarity.

### Branch B: Best-Effort Over Target
1. User selects a 40-page scanned PDF (18 MB) and requests 200 KB.
2. Engine runs Stage 1 and Stage 2 down to the readability floor (72 DPI / Q25) and produces e.g. 340 KB.
3. `ResultReady` clearly displays an amber warning card explaining this is the smallest readable result without making text illegible, and suggests checking `Pratinjau Hasil` or enabling Grayscale to compress further.

### Branch C: Preview Modal
1. Accessible from `ResultReady` via `Pratinjau Hasil`.
2. Renders pages lazily via `PdfRenderer` with a page counter (`Halaman 1 dari 5`), previous/next or swipe navigation, and pinch-to-zoom so Yulti can inspect small text before saving.