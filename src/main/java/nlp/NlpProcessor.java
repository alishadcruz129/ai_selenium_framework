package nlp;

import generator.TestCase;
import lombok.Getter;
import opennlp.tools.sentdetect.SentenceModel;
import opennlp.tools.sentdetect.SentenceDetectorME;
import opennlp.tools.tokenize.TokenizerModel;
import opennlp.tools.tokenize.TokenizerME;
import opennlp.tools.postag.POSModel;
import opennlp.tools.postag.POSTaggerME;
import opennlp.tools.namefind.TokenNameFinderModel;
import opennlp.tools.namefind.NameFinderME;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;

public class NlpProcessor {

    @Getter private SentenceDetectorME sentenceDetector;
    @Getter private TokenizerME tokenizer;
    @Getter private POSTaggerME posTagger;
    private NameFinderME nameFinder;

    public NlpProcessor() {
        String modelDir = "src/main/resources/nlp_models/";

        try (
                FileInputStream sentModelIn = new FileInputStream(Paths.get(modelDir, "en-sent.bin").toString());
                FileInputStream tokenModelIn = new FileInputStream(Paths.get(modelDir, "en-token.bin").toString());
                FileInputStream posModelIn = new FileInputStream(Paths.get(modelDir, "en-pos-maxent.bin").toString());
                FileInputStream nerModelIn = new FileInputStream(Paths.get(modelDir, "en-ner-person.bin").toString())
        ) {
            sentenceDetector = new SentenceDetectorME(new SentenceModel(sentModelIn));
            tokenizer = new TokenizerME(new TokenizerModel(tokenModelIn));
            posTagger = new POSTaggerME(new POSModel(posModelIn));
            nameFinder = new NameFinderME(new TokenNameFinderModel(nerModelIn));

            System.out.println("NLP models loaded successfully.");

        } catch (IOException e) {
            System.err.println("Error loading NLP models: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<TestCase> extractTestCases(String requirementText) {
        StepExtractor extractor = new StepExtractor(sentenceDetector, tokenizer, posTagger);
        return extractor.extractSteps(requirementText);
    }

    // (Optional) Analysis/debugging method
    public void analyze(String inputText){
        String[] sentences = sentenceDetector.sentDetect(inputText);
        System.out.println("Sentences detected:");
        for (String sentence : sentences) {
            System.out.println(sentence);
        }

        String[] tokens = tokenizer.tokenize(inputText);
        String[] posTags = posTagger.tag(tokens);
        System.out.println("\nTokens and POS tags:");
        for (int i = 0; i < tokens.length; i++) {
            System.out.println(tokens[i] + " - " + posTags[i]);
        }
    }
}
