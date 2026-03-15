package fakenews;

import java.io.File;

public class ImageAnalyzer {

    /**
     * Checks if an image is AI-generated.
     * 
     * @param width Image width in pixels
     * @param height Image height in pixels
     * @param fileSize File size in bytes
     * @param hasMetadata True if EXIF metadata exists
     * @param repeatedPatternScore 0-3, how repetitive the image patterns are
     * @param smoothnessScore 0-2, how smooth/unrealistic the colors are
     * @return true if AI-generated, false otherwise
     */
    public static boolean isAIGenerated(int width, int height, long fileSize, boolean hasMetadata, int repeatedPatternScore, int smoothnessScore) {
        int score = 0;

        // 1️⃣ Standard AI resolutions → strong signal
        if ((width == 512 && height == 512) || (width == 1024 && height == 1024)) score += 3;

        // 2️⃣ Extreme aspect ratio → suspicious
        double ratio = (double) width / height;
        if (ratio < 0.5 || ratio > 2) score += 2;

        // 3️⃣ Small file but large resolution → AI compression
        if (fileSize < 200_000 && width * height > 500_000) score += 3;

        // 4️⃣ Missing metadata → suspicious
        if (!hasMetadata) score += 2;

        // 5️⃣ Repetitive patterns
        score += repeatedPatternScore; // safe default 0

        // 6️⃣ Smoothness / unrealistic colors
        score += smoothnessScore; // safe default 0

        // Threshold for AI detection
        return score >= 7;
    }

    public static boolean isAIGenerated(int width, int height) {
        long defaultFileSize = 150_000;      // safe default
        boolean defaultMetadata = false;      // assume no EXIF
        int defaultPatternScore = 0;          // default 0
        int defaultSmoothnessScore = 0;       // default 0
        return isAIGenerated(width, height, defaultFileSize, defaultMetadata, defaultPatternScore, defaultSmoothnessScore);
    }
}
