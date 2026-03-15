package fakenews;

public class EmotionAnalyzer {

    public static int emotionScore(String[] words) {

        int score = 0;

        // Strong emotional words
        String[] strongEmotions = {
            "shocking", "breaking", "panic", "fear",
            "danger", "alert", "exposed", "scam", "fake"
        };

        // Medium emotional words
        String[] mediumEmotions = {
            "urgent", "warning", "important", "serious"
        };

        // Negative/alert phrases
        String[] negativePhrases = {
            "don't trust", "never believe", "fake news", "beware"
        };

        for (String w : words) {
            String word = w.toLowerCase();

            // Strong emotional words → high weight
            for (String e : strongEmotions) {
                if (word.contains(e)) score += 3;
            }

            // Medium emotional words → medium weight
            for (String e : mediumEmotions) {
                if (word.contains(e)) score += 2;
            }

            // ALL CAPS → shouting → medium weight
            if (w.length() > 3 && w.equals(w.toUpperCase())) score += 2;

            // Multiple exclamation marks → medium weight
            if (w.contains("!!")) score += 2;

            // Repeated letters → exaggeration → low weight
            if (word.matches(".*([a-z])\\1{2,}.*")) score += 1; 

            // Emojis → medium weight
            if (word.matches(".*[⚠️😱🔥💥].*")) score += 2;

            // Negative phrases → high weight
            for (String phrase : negativePhrases) {
                if (word.contains(phrase)) score += 3;
            }
        }

        return score;
    }
}
