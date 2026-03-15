package fakenews;

public class KeywordChecker {

    // Strong fake news words → high weight
    static String[] strongFakeWords = {
        "breaking", "shocking", "scam", "alert", "exposed", "danger"
    };

    // Medium fake news words → medium weight
    static String[] mediumFakeWords = {
        "secret", "miracle", "unbelievable", "amazing", "exclusive"
    };

    // Clickbait phrases → high weight
    static String[] clickbaitPhrases = {
        "you won't believe", "what happened next", "this is why", "must see", "you need to know"
    };

    public static int checkKeywords(String[] words) {
        int score = 0;

        // Convert words array into lowercase string array for easy matching
        for (String w : words) {
            String word = w.toLowerCase();

            // Strong fake words → weight 3
            for (String f : strongFakeWords) {
                if (word.contains(f)) score += 3;  // partial match included
            }

            // Medium fake words → weight 2
            for (String f : mediumFakeWords) {
                if (word.contains(f)) score += 2;
            }

            // ALL CAPS / CLICKBAIT → weight 2
            if (word.length() > 3 && word.equals(word.toUpperCase())) score += 2;

            // Clickbait phrases → weight 3
            for (String phrase : clickbaitPhrases) {
                if (word.contains(phrase)) score += 3;
            }
        }

        return score;
    }
}
