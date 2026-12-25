# AGENTS.md — PDF Knight

Concise working rules for coding agents operating in `com.airi.pdfknight`.

## Repository Map
- `app/src/main/java/com/airi/pdfknight/ui/` — Compose UI (`home`, `preview`, `splash`, `components`, `theme`) and `CompressionViewModel` (`ResultExportState`: `UNSAVED` / `SHARED_ONLY` / `SAVED`).
- `app/src/main/java/com/airi/pdfknight/domain/` — Pure Kotlin compression policies (`CompressionProfiles`, `CompressionBinarySearch`, `CompressionOutcomePolicy`, `TargetSizePolicy`, `FileSizeFormatter`, `CustomNumpadReducer`) and models.
- `app/src/main/java/com/airi/pdfknight/data/pdf/` — `HybridPdfCompressionEngine`, `PdfBoxPdfInspector`, `AndroidPdfFileStore`, `ShareTargetChosenReceiver` (`android:exported="false"`), `PdfCacheManager`.
- `app/src/main/res/drawable-nodpi/gemooww_*.webp` — 6 transparent 512x512 WebP mascot assets.
- `app/src/main/keepRules/rules.keep` — R8 keep rules (auto-consumed by AGP `9.5.3` `optimization` block).
- `app/src/test/` — 52 JUnit 4 + coroutine unit tests across 9 suites.
- `docs/` — `prd.md`, `user-flow.md`, `ui-guidelines.md`.

## Verification Command (Windows PowerShell)
Always run from `C:\Users\imeairi\Coding\PDFKnight`:
```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'; .\gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleRelease --console=plain
```
- Require exit code `0`, `0` test failures/skipped, and `0` lint errors.
- Do **not** add `@Suppress`, `tools:ignore`, or lint baselines to bypass failures.

## Language & Copy Policy
- **English only** for code identifiers, comments, logs, docs, and Git commit messages.
- **Indonesian only** for user-facing strings, strictly externalized in `app/src/main/res/values/strings.xml` (no hardcoded Indonesian in Kotlin).

## Compression Invariants (Do Not Regress)
- Readability floors in `CompressionProfiles.kt`:
  - Stage 1: `1200 px / Q58` (color), `1100 px / Q54` (grayscale).
  - Stage 2: `105 DPI / Q50` (color), `96 DPI / Q48` (grayscale).
- Preserve resolution-aware capping, progressive 2x halving downscale, `< 15 KB` small color skip guard, no-inflation guard, and `MemoryUsageSetting.setupTempFileOnly()`.
- Always recycle `Bitmap` instances in `finally` blocks and clean up `cacheDir` working files on completion, cancel, error, and startup.

## UI & Craft Guardrails
- Pure light theme (`WarmCream` `#FAF7F2`, `SoftIvory` `#FFFFFF`, `WarmSand` `#F2EBE1`, `RoyalRose` `#942644`). Do not introduce dark mode overrides.
- Strict 4dp spacing grid, tabular numerals (`withTabularNumerals()`) on metrics/numpad, borderless tonal surfaces, and reduced-motion checks (`rememberReducedMotionEnabled()`).
- Keep `modifier: Modifier = Modifier` as the first optional parameter on Composables.
- When `ResultReady.exportState == ResultExportState.SAVED`, never downgrade to `SHARED_ONLY` and always bypass `KnightConfirmationSheet`.

## Git & Security Hygiene
- Keep `gradlew` executable (`100755`) in Git index for Linux CI (`.github/workflows/ci.yml`).
- Never commit keystores (`*.jks`, `*.keystore`), signing passwords, `local.properties`, or raw temporary asset folders.
- Do not add Phase 2 stubs (Merge, Split, Reorder, Rotate) or bump `gradle/libs.versions.toml` versions unless explicitly requested.
