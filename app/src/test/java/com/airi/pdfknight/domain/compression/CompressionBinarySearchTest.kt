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
    fun elevenProfileLadder_convergesToExactBestFittingIndex() = runTest {
        val profiles = (0..10).toList()
        val targetBytes = 2_000_000L

        for (expectedIndex in listOf(0, 1, 4, 5, 7, 9, 10)) {
            val created = mutableListOf<FakeArtifact>()
            val discarded = mutableListOf<FakeArtifact>()
            val sizes = profiles.map { index ->
                if (index < expectedIndex) {
                    2_200_000L + (expectedIndex - index) * 100_000L
                } else {
                    // Below 90% acceptance floor (1_800_000L) so search must converge without early-stop.
                    1_700_000L - (index - expectedIndex) * 50_000L
                }
            }

            val outcome = CompressionBinarySearch.findBestCandidate(
                profiles = profiles,
                targetBytes = targetBytes,
                evaluate = { profile, attempt ->
                    FakeArtifact("idx${expectedIndex}_p${profile}_a$attempt").also { created.add(it) }
                        .let { CandidateEvaluation(it, sizes[profile]) }
                },
                onDiscard = { discarded.add(it) },
            )

            assertTrue("Expected target met for index $expectedIndex", outcome.metTarget)
            assertEquals("Expected exact convergence at index $expectedIndex", expectedIndex, outcome.profileIndex)
            assertTrue("Expected <= 8 evaluations for index $expectedIndex", outcome.evaluationsCount <= 8)
            assertEquals(created.size - 1, discarded.size)
            assertFalse(discarded.contains(outcome.artifact))
        }
    }

    @Test
    fun elevenProfileLadder_unreachableTargetConvergesToFloorProfile() = runTest {
        val profiles = (0..10).toList()
        val sizes = profiles.map { index -> 1_000_000L - index * 50_000L } // Floor index 10 = 500_000L
        val created = mutableListOf<FakeArtifact>()
        val discarded = mutableListOf<FakeArtifact>()

        val outcome = CompressionBinarySearch.findBestCandidate(
            profiles = profiles,
            targetBytes = 200_000L,
            evaluate = { profile, attempt ->
                FakeArtifact("p${profile}_a$attempt").also { created.add(it) }
                    .let { CandidateEvaluation(it, sizes[profile]) }
            },
            onDiscard = { discarded.add(it) },
        )

        assertFalse(outcome.metTarget)
        assertEquals(10, outcome.profileIndex)
        assertEquals(500_000L, outcome.sizeBytes)
        assertTrue(outcome.evaluationsCount <= 8)
        assertEquals(created.size - 1, discarded.size)
        assertFalse(discarded.contains(outcome.artifact))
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
