package com.airi.pdfknight.domain.compression

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CompressionProfilesTest {

    @Test
    fun stage1ColorProfiles_areQualityFirstMonotonicAndMeetReadabilityFloor() {
        val profiles = CompressionProfiles.stage1Profiles(grayscale = false)

        assertEquals(11, profiles.size)
        assertEquals(Stage1Profile(maxLongEdgePx = 2480, jpegQuality = 85), profiles.first())
        assertEquals(
            Stage1Profile(
                maxLongEdgePx = CompressionProfiles.MIN_STAGE1_COLOR_LONG_EDGE_PX,
                jpegQuality = CompressionProfiles.MIN_STAGE1_COLOR_JPEG_QUALITY,
            ),
            profiles.last(),
        )
        assertEquals(1200, CompressionProfiles.MIN_STAGE1_COLOR_LONG_EDGE_PX)
        assertEquals(58, CompressionProfiles.MIN_STAGE1_COLOR_JPEG_QUALITY)

        assertTrue(profiles.all { it.maxLongEdgePx >= CompressionProfiles.MIN_STAGE1_COLOR_LONG_EDGE_PX })
        assertTrue(profiles.all { it.jpegQuality >= CompressionProfiles.MIN_STAGE1_COLOR_JPEG_QUALITY })
        assertTrue(
            profiles.zipWithNext { higher, lower ->
                higher.maxLongEdgePx >= lower.maxLongEdgePx &&
                    (higher.maxLongEdgePx != lower.maxLongEdgePx || higher.jpegQuality > lower.jpegQuality)
            }.all { it },
        )

        assertEquals(
            CompressionProfiles.MIN_STAGE1_COLOR_LONG_EDGE_PX,
            CompressionProfiles.effectiveStage1MaxLongEdgePx(Stage1Profile(600, 30), grayscale = false),
        )
        assertEquals(
            CompressionProfiles.MIN_STAGE1_COLOR_JPEG_QUALITY,
            CompressionProfiles.effectiveStage1JpegQuality(Stage1Profile(600, 30), grayscale = false),
        )
    }

    @Test
    fun stage1GrayscaleProfiles_areQualityFirstMonotonicAndMeetReadabilityFloor() {
        val profiles = CompressionProfiles.stage1Profiles(grayscale = true)

        assertEquals(11, profiles.size)
        assertEquals(Stage1Profile(maxLongEdgePx = 2480, jpegQuality = 82), profiles.first())
        assertEquals(
            Stage1Profile(
                maxLongEdgePx = CompressionProfiles.MIN_STAGE1_GRAYSCALE_LONG_EDGE_PX,
                jpegQuality = CompressionProfiles.MIN_STAGE1_GRAYSCALE_JPEG_QUALITY,
            ),
            profiles.last(),
        )
        assertEquals(1100, CompressionProfiles.MIN_STAGE1_GRAYSCALE_LONG_EDGE_PX)
        assertEquals(54, CompressionProfiles.MIN_STAGE1_GRAYSCALE_JPEG_QUALITY)

        assertTrue(profiles.all { it.maxLongEdgePx >= CompressionProfiles.MIN_STAGE1_GRAYSCALE_LONG_EDGE_PX })
        assertTrue(profiles.all { it.jpegQuality >= CompressionProfiles.MIN_STAGE1_GRAYSCALE_JPEG_QUALITY })
        assertTrue(
            profiles.zipWithNext { higher, lower ->
                higher.maxLongEdgePx >= lower.maxLongEdgePx && higher.jpegQuality >= lower.jpegQuality
            }.all { it },
        )

        assertEquals(
            CompressionProfiles.MIN_STAGE1_GRAYSCALE_LONG_EDGE_PX,
            CompressionProfiles.effectiveStage1MaxLongEdgePx(Stage1Profile(600, 30), grayscale = true),
        )
        assertEquals(
            CompressionProfiles.MIN_STAGE1_GRAYSCALE_JPEG_QUALITY,
            CompressionProfiles.effectiveStage1JpegQuality(Stage1Profile(600, 30), grayscale = true),
        )
    }

    @Test
    fun stage2Profiles_preserveExistingMonotonicBoundsAndReadabilityFloors() {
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
        assertTrue(
            stage2Gray.zipWithNext { higher, lower ->
                higher.dpi >= lower.dpi && higher.jpegQuality >= lower.jpegQuality
            }.all { it },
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
    fun computeStage1TargetDimensions_preservesModerateCertificatesScalesHugeScansAndProtectsStrips() {
        // Moderate landscape certificate keeps exact dimensions under both 1750 and 1450 caps.
        assertEquals(
            1240 to 900,
            CompressionProfiles.computeStage1TargetDimensions(width = 1240, height = 900, maxLongEdgePx = 1750),
        )
        assertEquals(
            1240 to 900,
            CompressionProfiles.computeStage1TargetDimensions(width = 1240, height = 900, maxLongEdgePx = 1450),
        )

        // Moderate portrait scan stays intact above its long edge and scales proportionally at floor.
        assertEquals(
            1240 to 1754,
            CompressionProfiles.computeStage1TargetDimensions(width = 1240, height = 1754, maxLongEdgePx = 1950),
        )
        assertEquals(
            848 to 1200,
            CompressionProfiles.computeStage1TargetDimensions(width = 1240, height = 1754, maxLongEdgePx = 1200),
        )

        // Huge scans scale proportionally preserving aspect ratio.
        assertEquals(
            1750 to 1313,
            CompressionProfiles.computeStage1TargetDimensions(width = 4000, height = 3000, maxLongEdgePx = 1750),
        )
        assertEquals(
            1313 to 1750,
            CompressionProfiles.computeStage1TargetDimensions(width = 3000, height = 4000, maxLongEdgePx = 1750),
        )

        // Color (1200px) and grayscale (1100px) Stage 1 floor behavior.
        assertEquals(
            848 to 1200,
            CompressionProfiles.computeStage1TargetDimensions(width = 2480, height = 3508, maxLongEdgePx = 1200),
        )
        assertEquals(
            778 to 1100,
            CompressionProfiles.computeStage1TargetDimensions(width = 2480, height = 3508, maxLongEdgePx = 1100),
        )

        // Images smaller than or equal to the cap are neither enlarged nor shrunk.
        assertEquals(
            900 to 1200,
            CompressionProfiles.computeStage1TargetDimensions(width = 900, height = 1200, maxLongEdgePx = 1200),
        )
        assertEquals(
            800 to 1100,
            CompressionProfiles.computeStage1TargetDimensions(width = 800, height = 1100, maxLongEdgePx = 1100),
        )
        assertEquals(
            200 to 120,
            CompressionProfiles.computeStage1TargetDimensions(width = 200, height = 120, maxLongEdgePx = 1200),
        )

        // Thin horizontal/vertical scan strips are untouched when within cap and scaled proportionally above cap.
        assertEquals(
            1654 to 128,
            CompressionProfiles.computeStage1TargetDimensions(width = 1654, height = 128, maxLongEdgePx = 1750),
        )
        assertEquals(
            128 to 1400,
            CompressionProfiles.computeStage1TargetDimensions(width = 128, height = 1400, maxLongEdgePx = 1450),
        )
        assertEquals(
            1500 to 75,
            CompressionProfiles.computeStage1TargetDimensions(width = 3000, height = 150, maxLongEdgePx = 1500),
        )

        assertThrowsIllegalArgument {
            CompressionProfiles.computeStage1TargetDimensions(width = 0, height = 100, maxLongEdgePx = 1200)
        }
        assertThrowsIllegalArgument {
            CompressionProfiles.computeStage1TargetDimensions(width = 100, height = -1, maxLongEdgePx = 1200)
        }
        assertThrowsIllegalArgument {
            CompressionProfiles.computeStage1TargetDimensions(width = 100, height = 100, maxLongEdgePx = 0)
        }
    }

    @Test
    fun computeProgressiveScaleSteps_halvesProgressivelyAbove2xAndUsesSingleStepAtOrBelow2x() {
        assertEquals(
            listOf(1750 to 1238),
            CompressionProfiles.computeProgressiveScaleSteps(2480, 1754, 1750, 1238),
        )
        assertEquals(
            listOf(2000 to 1500),
            CompressionProfiles.computeProgressiveScaleSteps(4000, 3000, 2000, 1500),
        )
        assertEquals(
            listOf(1200 to 900),
            CompressionProfiles.computeProgressiveScaleSteps(1200, 900, 1200, 900),
        )

        assertEquals(
            listOf(2000 to 1500, 1750 to 1313),
            CompressionProfiles.computeProgressiveScaleSteps(4000, 3000, 1750, 1313),
        )
        assertEquals(
            listOf(3000 to 2250, 1500 to 1125, 1200 to 900),
            CompressionProfiles.computeProgressiveScaleSteps(6000, 4500, 1200, 900),
        )

        // Integer halving rounding onto exact target avoids duplicating the final step.
        assertEquals(
            listOf(2000 to 1500),
            CompressionProfiles.computeProgressiveScaleSteps(4001, 3001, 2000, 1500),
        )

        // Non-proportional targets never drop below destination dimensions.
        val stripSteps = CompressionProfiles.computeProgressiveScaleSteps(5000, 100, 1000, 80)
        assertEquals(1000 to 80, stripSteps.last())
        assertTrue(stripSteps.all { step -> step.first >= 1000 && step.second >= 80 })
        assertEquals(listOf(2500 to 80, 1250 to 80, 1000 to 80), stripSteps)

        assertThrowsIllegalArgument {
            CompressionProfiles.computeProgressiveScaleSteps(0, 100, 50, 50)
        }
        assertThrowsIllegalArgument {
            CompressionProfiles.computeProgressiveScaleSteps(100, 100, 0, 50)
        }
        assertThrowsIllegalArgument {
            CompressionProfiles.computeProgressiveScaleSteps(100, -10, 50, 50)
        }
        assertThrowsIllegalArgument {
            CompressionProfiles.computeProgressiveScaleSteps(100, 100, 50, -5)
        }
    }

    @Test
    fun shouldSkipStage1ImageReencode_skipsTinyColorImagesOnly() {
        assertEquals(15_000L, CompressionProfiles.MIN_RECOMPRESS_STREAM_BYTES)

        assertTrue(CompressionProfiles.shouldSkipStage1ImageReencode(1L, grayscale = false))
        assertTrue(CompressionProfiles.shouldSkipStage1ImageReencode(5_000L, grayscale = false))
        assertTrue(CompressionProfiles.shouldSkipStage1ImageReencode(14_999L, grayscale = false))

        assertFalse(CompressionProfiles.shouldSkipStage1ImageReencode(15_000L, grayscale = false))
        assertFalse(CompressionProfiles.shouldSkipStage1ImageReencode(50_000L, grayscale = false))

        assertFalse(CompressionProfiles.shouldSkipStage1ImageReencode(1L, grayscale = true))
        assertFalse(CompressionProfiles.shouldSkipStage1ImageReencode(5_000L, grayscale = true))
        assertFalse(CompressionProfiles.shouldSkipStage1ImageReencode(14_999L, grayscale = true))

        assertFalse(CompressionProfiles.shouldSkipStage1ImageReencode(0L, grayscale = false))
        assertFalse(CompressionProfiles.shouldSkipStage1ImageReencode(-1L, grayscale = false))
        assertFalse(CompressionProfiles.shouldSkipStage1ImageReencode(0L, grayscale = true))
        assertFalse(CompressionProfiles.shouldSkipStage1ImageReencode(-1L, grayscale = true))
    }

    @Test
    fun shouldReplaceEmbeddedImageStream_onlyReplacesStrictlySmallerStreams() {
        assertFalse(CompressionProfiles.shouldReplaceEmbeddedImageStream(originalStreamBytes = 50_000L, recompressedBytes = 50_000))
        assertFalse(CompressionProfiles.shouldReplaceEmbeddedImageStream(originalStreamBytes = 50_000L, recompressedBytes = 54_000))
        assertFalse(CompressionProfiles.shouldReplaceEmbeddedImageStream(originalStreamBytes = 0L, recompressedBytes = 10_000))
        assertFalse(CompressionProfiles.shouldReplaceEmbeddedImageStream(originalStreamBytes = 50_000L, recompressedBytes = 0))
        assertTrue(CompressionProfiles.shouldReplaceEmbeddedImageStream(originalStreamBytes = 50_000L, recompressedBytes = 49_999))
    }

    private fun assertThrowsIllegalArgument(block: () -> Unit) {
        var threw = false
        try {
            block()
        } catch (_: IllegalArgumentException) {
            threw = true
        }
        assertTrue("Expected IllegalArgumentException", threw)
    }
}
