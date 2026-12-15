package com.airi.pdfknight.domain.compression

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/**
 * Result of evaluating a single candidate profile.
 */
data class CandidateEvaluation<out A>(
    val artifact: A,
    val sizeBytes: Long,
)

/**
 * Final winner returned by [CompressionBinarySearch.findBestCandidate].
 */
data class BinarySearchOutcome<out A>(
    val artifact: A,
    val sizeBytes: Long,
    val profileIndex: Int,
    val metTarget: Boolean,
    val evaluationsCount: Int,
)

/**
 * Bounded, cancellation-safe binary search over ordered compression profiles.
 */
object CompressionBinarySearch {
    private data class TrackedCandidate<A>(
        val profileIndex: Int,
        val artifact: A,
        val sizeBytes: Long,
    )

    suspend fun <P, A> findBestCandidate(
        profiles: List<P>,
        targetBytes: Long,
        maxEvaluations: Int = 6,
        evaluate: suspend (profile: P, attemptIndex: Int) -> CandidateEvaluation<A>,
        onDiscard: (A) -> Unit,
    ): BinarySearchOutcome<A> {
        require(profiles.isNotEmpty()) { "profiles must not be empty" }
        require(targetBytes > 0L) { "targetBytes must be positive" }
        require(maxEvaluations > 0) { "maxEvaluations must be positive" }

        val acceptanceWindow = TargetSizePolicy.acceptanceWindow(targetBytes)
        var bestFitting: TrackedCandidate<A>? = null
        var smallestOverall: TrackedCandidate<A>? = null
        var evaluations = 0

        suspend fun evaluateAt(index: Int): TrackedCandidate<A> {
            currentCoroutineContext().ensureActive()
            val result = evaluate(profiles[index], evaluations)
            evaluations += 1
            val current = TrackedCandidate(
                profileIndex = index,
                artifact = result.artifact,
                sizeBytes = result.sizeBytes,
            )

            val prevBest = bestFitting
            val prevSmallest = smallestOverall

            if (current.sizeBytes <= targetBytes &&
                (bestFitting == null || current.profileIndex < bestFitting!!.profileIndex)
            ) {
                bestFitting = current
            }

            if (smallestOverall == null ||
                current.sizeBytes < smallestOverall!!.sizeBytes ||
                (current.sizeBytes == smallestOverall!!.sizeBytes &&
                    current.profileIndex < smallestOverall!!.profileIndex)
            ) {
                smallestOverall = current
            }

            discardUnreferenced(
                candidates = listOfNotNull(prevBest, prevSmallest, current),
                keepA = bestFitting,
                keepB = smallestOverall,
                onDiscard = onDiscard,
            )
            return current
        }

        try {
            // Check highest-fidelity profile first so targets already near the ceiling avoid over-compression.
            val first = evaluateAt(0)
            if (first.sizeBytes <= targetBytes) {
                val winner = bestFitting ?: first
                discardIfDistinct(smallestOverall, winner, onDiscard)
                return BinarySearchOutcome(
                    artifact = winner.artifact,
                    sizeBytes = winner.sizeBytes,
                    profileIndex = winner.profileIndex,
                    metTarget = true,
                    evaluationsCount = evaluations,
                )
            }

            var low = 1
            var high = profiles.lastIndex

            while (low <= high && evaluations < maxEvaluations) {
                val mid = (low + high) ushr 1
                val candidate = evaluateAt(mid)

                if (candidate.sizeBytes <= targetBytes) {
                    if (candidate.sizeBytes in acceptanceWindow) {
                        break
                    }
                    // Fits below the acceptance window; try higher fidelity (lower index).
                    high = mid - 1
                } else {
                    // Exceeds target; try stronger compression (higher index).
                    low = mid + 1
                }
            }

            val fitting = bestFitting
            return if (fitting != null) {
                discardIfDistinct(smallestOverall, fitting, onDiscard)
                BinarySearchOutcome(
                    artifact = fitting.artifact,
                    sizeBytes = fitting.sizeBytes,
                    profileIndex = fitting.profileIndex,
                    metTarget = true,
                    evaluationsCount = evaluations,
                )
            } else {
                val fallback = checkNotNull(smallestOverall) { "Expected at least one evaluated candidate" }
                BinarySearchOutcome(
                    artifact = fallback.artifact,
                    sizeBytes = fallback.sizeBytes,
                    profileIndex = fallback.profileIndex,
                    metTarget = false,
                    evaluationsCount = evaluations,
                )
            }
        } catch (t: Throwable) {
            discardHeldArtifacts(bestFitting, smallestOverall, onDiscard)
            throw t
        }
    }

    private fun <A> discardUnreferenced(
        candidates: List<TrackedCandidate<A>>,
        keepA: TrackedCandidate<A>?,
        keepB: TrackedCandidate<A>?,
        onDiscard: (A) -> Unit,
    ) {
        val discarded = ArrayList<A>(candidates.size)
        for (candidate in candidates) {
            val artifact = candidate.artifact
            val isKept = (keepA != null && artifact === keepA.artifact) ||
                (keepB != null && artifact === keepB.artifact)
            val alreadyDiscarded = discarded.any { it === artifact }
            if (!isKept && !alreadyDiscarded) {
                discarded.add(artifact)
                onDiscard(artifact)
            }
        }
    }

    private fun <A> discardIfDistinct(
        candidate: TrackedCandidate<A>?,
        winner: TrackedCandidate<A>,
        onDiscard: (A) -> Unit,
    ) {
        if (candidate != null && candidate.artifact !== winner.artifact) {
            onDiscard(candidate.artifact)
        }
    }

    private fun <A> discardHeldArtifacts(
        first: TrackedCandidate<A>?,
        second: TrackedCandidate<A>?,
        onDiscard: (A) -> Unit,
    ) {
        if (first != null) {
            onDiscard(first.artifact)
        }
        if (second != null && second.artifact !== first?.artifact) {
            onDiscard(second.artifact)
        }
    }
}
