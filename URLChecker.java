package fakenews;

public class URLChecker {

    public static int checkURL(String url) {
        int score = 0;

        // 1️⃣ Suspicious keywords
        String[] suspiciousWords = {"unknown", "fake", "clickbait", "unverified", "alert", "shocking"};
        for(String word : suspiciousWords) {
            if(url.toLowerCase().contains(word)) score += 2; // strong indicator
        }

        // 2️⃣ HTTPS check
        if(!url.toLowerCase().startsWith("https://")) {
            score += 1; // non-secure site
        } else {
            score -= 1; // secure site reduces suspicion
        }

        // 3️⃣ Domain type check
        if(url.endsWith(".gov") || url.endsWith(".edu") || url.endsWith(".org")) {
            score -= 1; // trusted domains reduce suspicion
        } else if(url.endsWith(".xyz") || url.endsWith(".info")) {
            score += 1; // unusual TLDs
        }

        // 4️⃣ Long URL or strange characters
        if(url.length() > 50 || url.contains("@") || url.contains("%")) {
            score += 1;
        }

        return score; // higher score → more likely fake
    }
}
