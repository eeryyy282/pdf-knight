package com.airi.pdfknight.domain.compression

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CompressionBinarySearchTest {

    private class FakeArtifact(private val id: String) {
        override fun toString(): String = id
    }

    @Test
    fun earlyStopInsideAcceptanceWindow_completesWithinMaxEvaluationsAndDiscardsLosers() = runTest {
        val profiles = (0..11).toList()
        val sizes = mapOf(
            0 to 600_000L,
            1 to 500_000L,
            2 to 400_000L,
            3 to 320_000L,
            4 to 260_000L,
            5 to 220_000L,
            6 to 188_000L, // Inside 90%..96% window for 200_000L (180_000..192_000)
            7 to 160_000L,
            8 to 140_000L,
            9 to 120_000L,
            10 to 100_000L,
            11 to 80_000L,
        )
        val created = mutableListOf<FakeArtifact>()
        val discarded = mutableListOf<FakeArtifact>()

        val outcome = CompressionBinarySearch.findBestCandidate(
            profiles = profiles,
            targetBytes = 200_000L,
            maxEvaluations = 6,
            evaluate = { profile, attempt ->
                FakeArtifact("p${profile}_a$attempt").also { created.add(it) }
                    .let { CandidateEvaluation(it, sizes.getValue(profile)) }
            },
            onDiscard = { discarded.add(it) },
        )

        assertTrue(outcome.metTarget)
        assertEquals(6, outcome.profileIndex)
        assertEquals(188_000L, outcome.sizeBytes)
        assertTrue(outcome.evaluationsCount <= 6)
        assertEquals(created.size - 1, discarded.size)
        assertFalse(discarded.contains(outcome.artifact))
        assertTrue(created.filter { it !== outcome.artifact }.all { discarded.contains(it) })
    }

    @Test
    fun indexZeroAlreadyFitsTarget_returnsIndexZeroWithoutOverCompressing() = runTest {
        val profiles = (0..9).toList()
        val sizes = List(10) { index -> 195_000L - (index * 15_000L) }
        val discarded = mutableListOf<FakeArtifact>()

        val outcome = CompressionBinarySearch.findBestCandidate(
            profiles = profiles,
            targetBytes = 200_000L,
            maxEvaluations = 6,
            evaluate = { profile, _ ->
                CandidateEvaluation(FakeArtifact("p$profile"), sizes[profile])
            },
            onDiscard = { discarded.add(it) },
        )

        assertTrue(outcome.metTarget)
        assertEquals(0, outcome.profileIndex)
        assertEquals(195_000L, outcome.sizeBytes)
        assertEquals(1, outcome.evaluationsCount)
        assertTrue(discarded.isEmpty())
    }

    @Test
    fun unreachableTinyTarget_returnsSmallestReadableCandidateWithMetTargetFalse() = runTest {
        val profiles = (0..9).toList()
        val sizes = List(10) { index -> 900_000L - (index * 60_000L) } // Smallest is 360_000L
        val created = mutableListOf<FakeArtifact>()
        val discarded = mutableListOf<FakeArtifact>()

        val outcome = CompressionBinarySearch.findBestCandidate(
            profiles = profiles,
            targetBytes = 200_000L,
            maxEvaluations = 6,
            evaluate = { profile, _ ->
                FakeArtifact("p$profile").also { created.add(it) }
                    .let { CandidateEvaluation(it, sizes[profile]) }
            },
            onDiscard = { discarded.add(it) },
        )

        assertFalse(outcome.metTarget)
        assertEquals(9, outcome.profileIndex)
        assertEquals(360_000L, outcome.sizeBytes)
        assertTrue(outcome.evaluationsCount <= 6)
        assertEquals(created.size - 1, discarded.size)
        assertFalse(discarded.contains(outcome.artifact))
    }

    @Test
    fun exactBoundaryHit_countsAsMetTargetTrue() = runTest {
        val profiles = listOf(0, 1, 2)
        val sizes = listOf(250_000L, 200_000L, 150_000L)
        val discarded = mutableListOf<FakeArtifact>()

        val outcome = CompressionBinarySearch.findBestCandidate(
            profiles = profiles,
            targetBytes = 200_000L,
            evaluate = { profile, _ ->
                CandidateEvaluation(FakeArtifact("p$profile"), sizes[profile])
            },
            onDiscard = { discarded.add(it) },
        )

        assertTrue(outcome.metTarget)
        assertEquals(1, outcome.profileIndex)
        assertEquals(200_000L, outcome.sizeBytes)
        assertEquals(1, discarded.size)
    }

    @Test
    fun singleProfileList_behavesCleanlyForHitAndMiss() = runTest {
        val hitDiscarded = mutableListOf<FakeArtifact>()
        val hitOutcome = CompressionBinarySearch.findBestCandidate(
            profiles = listOf("only"),
            targetBytes = 200_000L,
            evaluate = { _, _ -> CandidateEvaluation(FakeArtifact("hit"), 150_000L) },
            onDiscard = { hitDiscarded.add(it) },
        )
        assertTrue(hitOutcome.metTarget)
        assertEquals(0, hitOutcome.profileIndex)
        assertEquals(1, hitOutcome.evaluationsCount)
        assertTrue(hitDiscarded.isEmpty())

        val missDiscarded = mutableListOf<FakeArtifact>()
        val missOutcome = CompressionBinarySearch.findBestCandidate(
            profiles = listOf("only"),
            targetBytes = 200_000L,
            evaluate = { _, _ -> CandidateEvaluation(FakeArtifact("miss"), 240_000L) },
            onDiscard = { missDiscarded.add(it) },
        )
        assertFalse(missOutcome.metTarget)
        assertEquals(0, missOutcome.profileIndex)
        assertEquals(1, missOutcome.evaluationsCount)
        assertTrue(missDiscarded.isEmpty())
    }

    @Test
    fun adversarialNonMonotonicJitter_terminatesWithinBudgetAndDiscardsLosers() = runTest {
        val profiles = (0..9).toList()
        // Intentionally non-monotonic sizes simulating JPEG quantization jitter.
        val jitterSizes = listOf(
            320_000L, // 0: over
            210_000L, // 1: over
            175_000L, // 2: fits (smaller than 3 and 5!)
            205_000L, // 3: jitter over target
            195_000L, // 4: fits
            198_000L, // 5: fits (just above acceptance window)
            165_000L, // 6
            182_000L, // 7: jitter upward
            150_000L, // 8
            130_000L, // 9
        )
        val created = mutableListOf<FakeArtifact>()
        val discarded = mutableListOf<FakeArtifact>()

        val outcome = CompressionBinarySearch.findBestCandidate(
            profiles = profiles,
            targetBytes = 200_000L,
            maxEvaluations = 6,
            evaluate = { profile, _ ->
                FakeArtifact("p$profile").also { created.add(it) }
                    .let { CandidateEvaluation(it, jitterSizes[profile]) }
            },
            onDiscard = { discarded.add(it) },
        )

        assertTrue(outcome.metTarget)
        assertTrue(outcome.sizeBytes <= 200_000L)
        assertTrue(outcome.evaluationsCount <= 6)
        assertEquals(created.size - 1, discarded.size)
        assertFalse(discarded.contains(outcome.artifact))
        assertEquals(discarded.distinct().size, discarded.size)
    }

    @Test
    fun cancellationMidSearch_rethrowsCancellationAndDiscardsEveryCreatedArtifact() = runTest {
        val profiles = (0..9).toList()
        val created = mutableListOf<FakeArtifact>()
        val discarded = mutableListOf<FakeArtifact>()
        var caughtCancellation: CancellationException? = null

        val job = launch {
            try {
                CompressionBinarySearch.findBestCandidate(
                    profiles = profiles,
                    targetBytes = 200_000L,
                    evaluate = { profile, attempt ->
                        if (attempt == 2) {
                            this@launch.cancel("User cancelled")
                        }
                        val artifact = FakeArtifact("p$profile")
                        created.add(artifact)
                        CandidateEvaluation(artifact, 500_000L - profile * 10_000L)
                    },
                    onDiscard = { discarded.add(it) },
                )
            } catch (c: CancellationException) {
                caughtCancellation = c
                throw c
            }
        }
        job.join()

        assertTrue(caughtCancellation != null)
        assertTrue(created.isNotEmpty())
        assertEquals(created.size, discarded.size)
        assertTrue(created.all { artifact -> discarded.any { it === artifact } })
    }

    @Test
    fun compressionProfiles_enforceMonotonicBoundsAndReadabilityFloor() {
        val stage1Color = CompressionProfiles.stage1Profiles(grayscale = false)
        assertTrue(stage1Color.size in 8..12)
        assertEquals(1.0f, stage1Color.first().imageScale)
        assertEquals(88, stage1Color.first().jpegQuality)
        assertTrue(stage1Color.all { it.jpegQuality >= CompressionProfiles.MIN_STAGE1_COLOR_JPEG_QUALITY })
        assertEquals(CompressionProfiles.MIN_STAGE1_COLOR_JPEG_QUALITY, stage1Color.last().jpegQuality)
        assertTrue(
            stage1Color.zipWithNext { higher, lower ->
                higher.imageScale >= lower.imageScale && higher.jpegQuality >= lower.jpegQuality
            }.all { it },
        )

        val stage1Gray = CompressionProfiles.stage1Profiles(grayscale = true)
        assertTrue(stage1Gray.size in 8..12)
        assertTrue(stage1Gray.all { it.jpegQuality >= CompressionProfiles.MIN_STAGE1_GRAYSCALE_JPEG_QUALITY })
        assertEquals(CompressionProfiles.MIN_STAGE1_GRAYSCALE_JPEG_QUALITY, stage1Gray.last().jpegQuality)

        val stage2Color = CompressionProfiles.stage2Profiles(grayscale = false)
        assertTrue(stage2Color.isNotEmpty())
        assertTrue(stage2Color.all { it.dpi >= CompressionProfiles.MIN_STAGE2_COLOR_DPI })
        assertTrue(stage2Color.all { it.jpegQuality >= CompressionProfiles.MIN_STAGE2_COLOR_JPEG_QUALITY })
        assertEquals(CompressionProfiles.MIN_STAGE2_COLOR_DPI, stage2Color.last().dpi)
        assertEquals(CompressionProfiles.MIN_STAGE2_COLOR_JPEG_QUALITY, stage2Color.last().jpegQuality)
        assertTrue(
            stage2Color.zipWithNext { higher, lower ->
                higher.dpi >= lower.dpi && higher.jpegQuality >= lower.jpegQuality
            }.all { it },
        )

        val stage2Gray = CompressionProfiles.stage2Profiles(grayscale = true)
        assertTrue(stage2Gray.isNotEmpty())
        assertTrue(stage2Gray.all { it.dpi >= CompressionProfiles.MIN_STAGE2_GRAYSCALE_DPI })
        assertTrue(stage2Gray.all { it.jpegQuality >= CompressionProfiles.MIN_STAGE2_GRAYSCALE_JPEG_QUALITY })
        assertEquals(CompressionProfiles.MIN_STAGE2_GRAYSCALE_DPI, stage2Gray.last().dpi)
        assertEquals(CompressionProfiles.MIN_STAGE2_GRAYSCALE_JPEG_QUALITY, stage2Gray.last().jpegQuality)

        // Floor clamp helpers guard against any sub-floor profile parameters.
        assertEquals(
            CompressionProfiles.MIN_STAGE1_COLOR_JPEG_QUALITY,
            CompressionProfiles.effectiveStage1JpegQuality(Stage1Profile(0.5f, 30), grayscale = false),
        )
        assertEquals(
            CompressionProfiles.MIN_STAGE1_GRAYSCALE_JPEG_QUALITY,
            CompressionProfiles.effectiveStage1JpegQuality(Stage1Profile(0.5f, 30), grayscale = true),
        )
        assertEquals(
            CompressionProfiles.MIN_STAGE2_COLOR_DPI,
            CompressionProfiles.effectiveStage2Dpi(Stage2Profile(72, 25), grayscale = false),
        )
        assertEquals(
            CompressionProfiles.MIN_STAGE2_COLOR_JPEG_QUALITY,
            CompressionProfiles.effectiveStage2JpegQuality(Stage2Profile(72, 25), grayscale = false),
        )
        assertEquals(
            CompressionProfiles.MIN_STAGE2_GRAYSCALE_DPI,
            CompressionProfiles.effectiveStage2Dpi(Stage2Profile(72, 25), grayscale = true),
        )
        assertEquals(
            CompressionProfiles.MIN_STAGE2_GRAYSCALE_JPEG_QUALITY,
            CompressionProfiles.effectiveStage2JpegQuality(Stage2Profile(72, 25), grayscale = true),
        )
    }

    @Test
    fun stage1ImageSizingAndStreamGuards_enforceLongEdgeFloorNeverUpscaleAndNeverBloat() {
        // 300 DPI A4 scan scaled by 0.35f would drop to ~1228px without floor; floor clamps to 1240px.
        val largeScanDims = CompressionProfiles.computeStage1TargetDimensions(
            sourceWidth = 2480,
            sourceHeight = 3508,
            imageScale = 0.35f,
        )
        assertEquals(1240, maxOf(largeScanDims.width, largeScanDims.height))
        assertTrue(largeScanDims.width in 876..878)

        // 150 DPI A4 scan (1240x1754) scaled aggressively must not drop below 1240px on long edge.
        val mediumScanDims = CompressionProfiles.computeStage1TargetDimensions(
            sourceWidth = 1240,
            sourceHeight = 1754,
            imageScale = 0.35f,
        )
        assertEquals(1240, maxOf(mediumScanDims.width, mediumScanDims.height))
        assertEquals(877, mediumScanDims.width)

        // Smaller embedded images (e.g. 900x1200 or 200x120 logo) must neither downscale nor upscale.
        val smallDocDims = CompressionProfiles.computeStage1TargetDimensions(
            sourceWidth = 900,
            sourceHeight = 1200,
            imageScale = 0.35f,
        )
        assertEquals(900, smallDocDims.width)
        assertEquals(1200, smallDocDims.height)

        val smallLogoDims = CompressionProfiles.computeStage1TargetDimensions(
            sourceWidth = 200,
            sourceHeight = 120,
            imageScale = 0.50f,
        )
        assertEquals(200, smallLogoDims.width)
        assertEquals(120, smallLogoDims.height)

        // Stream replacement guard: only replace strictly smaller recompressed streams.
        assertFalse(CompressionProfiles.shouldReplaceEmbeddedImageStream(originalStreamBytes = 50_000L, recompressedBytes = 50_000))
        assertFalse(CompressionProfiles.shouldReplaceEmbeddedImageStream(originalStreamBytes = 50_000L, recompressedBytes = 54_000))
        assertFalse(CompressionProfiles.shouldReplaceEmbeddedImageStream(originalStreamBytes = 0L, recompressedBytes = 10_000))
        assertTrue(CompressionProfiles.shouldReplaceEmbeddedImageStream(originalStreamBytes = 50_000L, recompressedBytes = 49_999))
    }

    @Test
    fun compressionOutcomePolicy_prefersStage1WithinThreePercentAndNeverExceedsOriginal() {
        assertEquals(
            BestEffortCandidateSource.STAGE_1,
            CompressionOutcomePolicy.selectBestEffortSource(
                originalBytes = 1_000_000L,
                stage1Bytes = 412_000L, // Exactly +3% over 400_000L
                stage2Bytes = 400_000L,
            ),
        )
        assertEquals(
            BestEffortCandidateSource.STAGE_2,
            CompressionOutcomePolicy.selectBestEffortSource(
                originalBytes = 1_000_000L,
                stage1Bytes = 412_001L, // Just over +3% margin
                stage2Bytes = 400_000L,
            ),
        )
        assertEquals(
            BestEffortCandidateSource.STAGE_2,
            CompressionOutcomePolicy.selectBestEffortSource(
                originalBytes = 405_000L,
                stage1Bytes = 410_000L, // Larger than original
                stage2Bytes = 400_000L,
            ),
        )
        assertEquals(
            BestEffortCandidateSource.ORIGINAL,
            CompressionOutcomePolicy.selectBestEffortSource(
                originalBytes = 380_000L,
                stage1Bytes = 410_000L,
                stage2Bytes = 400_000L,
            ),
        )
    }
}
