package com.airi.pdfknight.domain.model

/**
 * Base typed exception for recoverable PDF inspection and compression errors.
 */
sealed class PdfProcessingException(
    message: String,
    cause: Throwable? = null,
) : Exception(message, cause)

/**
 * Raised when the input PDF is encrypted or requires a password to open.
 */
class EncryptedPdfException(
    message: String = "Password-protected PDFs are not supported.",
    cause: Throwable? = null,
) : PdfProcessingException(message, cause)

/**
 * Raised when the input file is missing, empty, corrupt, non-PDF, or has zero pages.
 */
class InvalidPdfException(
    message: String = "The selected file is not a valid readable PDF.",
    cause: Throwable? = null,
) : PdfProcessingException(message, cause)

/**
 * Raised when the requested target file size is invalid, non-finite, too small, or overflows.
 */
class InvalidTargetSizeException(
    message: String = "The requested target size is invalid.",
    cause: Throwable? = null,
) : PdfProcessingException(message, cause)
