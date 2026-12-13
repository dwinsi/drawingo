package com.example.drawingo.model

/**
 * Standard international dimensions and specifications for passport photos.
 */
enum class PassportPhotoStandard(
    val title: String,
    val description: String,
    val dimensionMmLabel: String,
    val targetWidthPx: Int,
    val targetHeightPx: Int,
    val aspectRatio: Float
) {
    /**
     * Standard 2 x 2 inches (51 x 51 mm) square format.
     * Used in United States, India, China, Vietnam, etc.
     */
    STANDARD_2X2(
        title = "2 × 2 inches",
        description = "US, India, China standard (Square 1:1)",
        dimensionMmLabel = "51 × 51 mm",
        targetWidthPx = 600,
        targetHeightPx = 600,
        aspectRatio = 1.0f
    ),

    /**
     * Standard 35 x 45 mm (3.5 x 4.5 cm) format.
     * Used in EU, UK, Schengen Area, Australia, Canada, etc.
     */
    STANDARD_35X45(
        title = "35 × 45 mm",
        description = "EU, UK, Schengen, Australia standard (~7:9)",
        dimensionMmLabel = "35 × 45 mm",
        targetWidthPx = 413,
        targetHeightPx = 531,
        aspectRatio = 413f / 531f
    ),

    /**
     * Digital Online Submission Format (630 x 810 px).
     * Used for digital online VISA, Passport & portal uploads.
     */
    STANDARD_DIGITAL_630X810(
        title = "Digital Online Format",
        description = "Online VISA & Passport portal upload format (630 × 810 px)",
        dimensionMmLabel = "630 × 810 px",
        targetWidthPx = 630,
        targetHeightPx = 810,
        aspectRatio = 630f / 810f
    )
}
