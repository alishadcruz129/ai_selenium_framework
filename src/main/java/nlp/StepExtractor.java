package nlp;

import generator.TestCase;
import opennlp.tools.postag.POSTaggerME;
import opennlp.tools.sentdetect.SentenceDetectorME;
import opennlp.tools.tokenize.TokenizerME;

import java.util.ArrayList;
import java.util.List;

public class StepExtractor {

    private final SentenceDetectorME sentenceDetector;
    private final TokenizerME tokenizer;
    private final POSTaggerME posTagger;
    private final CustomPosDictionary customDict;

    public StepExtractor(SentenceDetectorME sentenceDetector, TokenizerME tokenizer, POSTaggerME posTagger) {
        this.sentenceDetector = sentenceDetector;
        this.tokenizer = tokenizer;
        this.posTagger = posTagger;
        this.customDict = new CustomPosDictionary();
    }

    public List<TestCase> extractSteps(String requirements) {
        String[] sentences = requirements.split("[\\n\\r]+");
        List<TestCase> testCases = new ArrayList<>();

        for (String sentence : sentences) {
            if (sentence.trim().isEmpty()) continue;

            // Fix broken acronyms like "AP I" → "API"
            sentence = sentence.replaceAll("\\bAP I\\b", "API")
                    .replaceAll("\\bO T P\\b", "OTP")
                    .replaceAll("\\bU R L\\b", "URL");

            sentence = sentence.replaceAll(",(\\S)", ", $1");

            String[] tokens = tokenizer.tokenize(sentence);
            String[] posTags = posTagger.tag(tokens);

            // Override POS tags with custom dictionary if defined
            for (int i = 0; i < tokens.length; i++) {
                if (customDict.contains(tokens[i])) {
                    posTags[i] = customDict.getPosTag(tokens[i]);
                }
            }

            String action = null;
            String element = null;
            StringBuilder valueBuilder = new StringBuilder();
            boolean capturingValue = false;

            for (int i = 0; i < tokens.length; i++) {
                String token = tokens[i];
                String pos = posTags[i];

                // Capture first verb as action
                if (action == null && pos.startsWith("VB")) {
                    action = token.toLowerCase();
                }

                String tokenLower = token.toLowerCase();

                // Trigger value capture
                if (tokenLower.equals("as") || tokenLower.equals("is") || tokenLower.equals("equals")) {
                    capturingValue = true;
                    continue;
                }

                if (i >= 2
                        && tokens[i - 2].equalsIgnoreCase("list")
                        && tokens[i - 1].equalsIgnoreCase("in")
                        && tokenLower.equals("order")) {
                    capturingValue = true;
                    continue;
                }

                // Capture value tokens
                if (capturingValue) {
                    valueBuilder.append(token).append(" ");
                }

                // Capture element (noun after 'field' or noun generally)
                if (!capturingValue) {
                    if (token.equalsIgnoreCase("field") && i + 1 < tokens.length) {
                        element = tokens[i + 1];
                    } else if (pos.startsWith("NN") || pos.equals("NNP") || pos.equals("NNS")) {
                        element = token;
                    }
                }
            }

            String value = valueBuilder.toString().trim();
            String actualValue = value;
            String context = null;

            // Extract context if value contains " in [something]"
            if (value.toLowerCase().contains(" in ")) {
                int index = value.toLowerCase().lastIndexOf(" in ");
                actualValue = value.substring(0, index).trim();
                context = value.substring(index + 4).trim(); // Skip the " in "
            }

            if (action != null && element != null && !actualValue.isEmpty()) {
                testCases.add(new TestCase(action, element, actualValue, context));
            }
        }

        return testCases;
    }
}
