package nlp;

import java.util.LinkedHashMap;
import java.util.Map;

public class CustomPosDictionary {
    private final Map<String, String> dictionary = new LinkedHashMap<>();

    public CustomPosDictionary() {
        // Add multi-word phrases first to preserve match priority
        dictionary.put("API Testing", "NNP");
        dictionary.put("Verify", "VB");
        dictionary.put("API", "NNP");            // single token

    }

    public String getPosTag(String phrase) {
        return dictionary.get(phrase);
    }

    public boolean contains(String phrase) {
        return dictionary.containsKey(phrase);
    }

    // Detects if any dictionary phrase matches the tokens at given index
    public MatchResult matchPhrase(String[] tokens, int startIndex) {
        for (String phrase : dictionary.keySet()) {
            String[] words = phrase.split(" ");
            if (startIndex + words.length > tokens.length) continue;

            boolean match = true;
            for (int i = 0; i < words.length; i++) {
                if (!tokens[startIndex + i].equalsIgnoreCase(words[i])) {
                    match = false;
                    break;
                }
            }

            if (match) {
                return new MatchResult(true, phrase, words.length, dictionary.get(phrase));
            }
        }
        return new MatchResult(false, null, 0, null);
    }

    public static class MatchResult {
        public final boolean matched;
        public final String phrase;
        public final int length;
        public final String posTag;

        public MatchResult(boolean matched, String phrase, int length, String posTag) {
            this.matched = matched;
            this.phrase = phrase;
            this.length = length;
            this.posTag = posTag;
        }
    }
}
