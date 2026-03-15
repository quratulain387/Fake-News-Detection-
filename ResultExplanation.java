package fakenews;
import java.util.*;

public class ResultExplanation {

    public static List<String> explainText(String text) {
        List<String> reasons = new ArrayList<>();

        String[] words = text.split(" ");
        int k = KeywordChecker.checkKeywords(words);
        int e = EmotionAnalyzer.emotionScore(words);

        if(k > 0) reasons.add("Fake keywords detected");
        if(e > 3) reasons.add("High emotional language");

        if(reasons.isEmpty())
            reasons.add("No strong fake indicators");

        return reasons;
    }
}
