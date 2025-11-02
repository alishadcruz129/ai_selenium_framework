package utilities;

import driver.DriverManager;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import org.apache.commons.text.similarity.LevenshteinDistance;
import org.openqa.selenium.*;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

public class DomExtractor {

    public static WebDriver driver = DriverManager.getInstance().getDriver();

    // Reusable Tesseract instance
    private static final ITesseract tesseract = initTesseract();

    private static ITesseract initTesseract() {
        ITesseract instance = new Tesseract();
        instance.setDatapath("C:\\git\\ai_selenium_framework\\tesseract-main\\tessdata"); // Adjust path as needed
        instance.setLanguage("eng");
        return instance;
    }

    private static final int REGION_HEIGHT_ABOVE = 80;
    private static final int REGION_HEIGHT_BELOW = 20;
    private static final int PADDING_X = 20;
    private static final int HORIZONTAL_PADDING = 100; // Horizontal padding added to header bounds

    private static void log(String msg) {
        System.out.println(msg);
    }

    // Normalize string by removing non-alphanumeric characters, lowercasing and trimming spaces
    private static String normalizeForTokenization(String str) {
        if (str == null) return "";
        // Remove punctuation (retain spaces for token splitting)
        String cleaned = str.toLowerCase().replaceAll("[^a-z0-9 ]", " ").replaceAll("\\s+", " ").trim();
        return cleaned;
    }

    /**
     * Strict token overlap: requires >=80% of description tokens present in actual text.
     */
    private static boolean strictTokenOverlapMatch(String description, String actual) {
        if (description == null || actual == null) return false;

        Set<String> descTokens = new HashSet<>(Arrays.asList(normalizeForTokenization(description).split(" ")));
        Set<String> actualTokens = new HashSet<>(Arrays.asList(normalizeForTokenization(actual).split(" ")));

        long commonCount = descTokens.stream().filter(actualTokens::contains).count();
        log("StrictMatch Desc tokens: " + descTokens + ", Actual tokens: " + actualTokens + ", Common: " + commonCount);
        return commonCount >= Math.ceil(descTokens.size() * 0.8);
    }

    /**
     * Token overlap fuzzy match: returns true if at least half of description's tokens appear in actual text.
     */
    private static boolean tokenOverlapMatch(String description, String actual) {
        if (description == null || actual == null) return false;
        Set<String> descTokens = new HashSet<>(Arrays.asList(normalizeForTokenization(description).split(" ")));
        Set<String> actualTokens = new HashSet<>(Arrays.asList(normalizeForTokenization(actual).split(" ")));

        long commonCount = descTokens.stream().filter(actualTokens::contains).count();
        log("LenientMatch Desc tokens: " + descTokens + ", Actual tokens: " + actualTokens + ", Common: " + commonCount);
        return commonCount >= Math.ceil(descTokens.size() / 2.0);
    }

    private static BufferedImage convertToGrayscale(BufferedImage img) {
        BufferedImage gray = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
        Graphics g = gray.getGraphics();
        g.drawImage(img, 0, 0, null);
        g.dispose();
        return gray;
    }

    private static String performOCR(BufferedImage image) throws Exception {
        return tesseract.doOCR(image)
                .replaceAll("[\\n\\r]+", " ")
                .replaceAll("\\s+", " ")
                .toLowerCase()
                .trim();
    }

    public static void inputByDescription(String action, String description, String value, String contextHeaderText) {
        try {
            // Find header element by partial case-insensitive text
            WebElement headerElement;
            try {
                String xpathForHeader =
                        "//*[contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'), '" +
                                contextHeaderText.toLowerCase() + "')]";
                headerElement = driver.findElement(By.xpath(xpathForHeader));
            } catch (NoSuchElementException e) {
                throw new AssertionError("Context header element containing '" + contextHeaderText + "' not found on page");
            }

            Point headerLoc = headerElement.getLocation();
            Dimension headerSize = headerElement.getSize();

            int headerBottomY = headerLoc.getY() + headerSize.getHeight();
            int headerLeftX = Math.max(headerLoc.getX() - HORIZONTAL_PADDING, 0);
            int headerRightX = headerLoc.getX() + headerSize.getWidth() + HORIZONTAL_PADDING;

            log("Header '" + contextHeaderText + "' bounds: X(" + headerLeftX + " to " + headerRightX + "), bottom Y: " + headerBottomY);

            List<WebElement> inputElements = driver.findElements(By.xpath("//input | //textarea"));

            File screenshotFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            BufferedImage fullPageImage = ImageIO.read(screenshotFile);

            for (WebElement input : inputElements) {
                try {
                    Dimension size = input.getSize();
                    if (size.getWidth() == 0 || size.getHeight() == 0) {
                        log("Skipping zero dimension input element.");
                        continue;
                    }

                    Point loc = input.getLocation();
                    int inputLeftX = loc.getX();
                    int inputRightX = inputLeftX + size.getWidth();

                    boolean verticallyBelow = loc.getY() >= headerBottomY;
                    boolean horizontallyOverlaps = (inputRightX >= headerLeftX) && (inputLeftX <= headerRightX);

                    if (!(verticallyBelow && horizontallyOverlaps)) {
                        log("Skipping input not visually under header. Input at " + loc +
                                ", header bounds X(" + headerLeftX + "-" + headerRightX + "), bottom Y:" + headerBottomY);
                        continue;
                    }

                    String placeholder = input.getAttribute("placeholder");
                    String ariaLabel = input.getAttribute("aria-label");

                    // Prioritize strict attribute matches (likely clearer)
                    if (strictTokenOverlapMatch(description, placeholder)
                            || strictTokenOverlapMatch(description, ariaLabel)) {
                        log("Match found by placeholder or aria-label attributes");
                        input.clear();
                        input.sendKeys(value);
                        return;
                    }

                    // Otherwise fallback to lenient OCR match (less strict)
                    int x = Math.max(loc.getX() - PADDING_X, 0);
                    int y = Math.max(loc.getY() - REGION_HEIGHT_ABOVE, 0);
                    int width = Math.min(size.getWidth() + 2 * PADDING_X, fullPageImage.getWidth() - x);
                    int height = Math.min(REGION_HEIGHT_ABOVE + size.getHeight() + REGION_HEIGHT_BELOW, fullPageImage.getHeight() - y);

                    BufferedImage labelRegion = fullPageImage.getSubimage(x, y, width, height);
                    BufferedImage grayImage = convertToGrayscale(labelRegion);

                    String ocrText = performOCR(grayImage);

                    log("Checking input at (" + loc.getX() + ", " + loc.getY() + ")");
                    log("OCR Text: [" + ocrText + "]");
                    log("Placeholder: [" + placeholder + "]");
                    log("Aria-label: [" + ariaLabel + "]");
                    log("Description: [" + description + "]");

                    if (tokenOverlapMatch(description, ocrText)) { // use lenient here
                        log("Match found by OCR text");
                        input.clear();
                        input.sendKeys(value);
                        return;
                    }

                } catch (Exception e) {
                    log("Error processing input element OCR or interaction: " + e.getMessage());
                }
            }

            throw new AssertionError("No input field found matching description: '" + description + "' below header '" + contextHeaderText + "'");

        } catch (Exception e) {
            throw new RuntimeException("Error in inputByDescription", e);
        }
    }

    // Other validation methods remain unchanged, but you can optimize similarly if needed

    public static void titleInImgValidate(String action, String description, String value) {
        String expectedText = value.toLowerCase().trim();
        List<WebElement> imageElements = driver.findElements(By.tagName("img"));

        for (WebElement img : imageElements) {
            try {
                BufferedImage gray = convertToGrayscale(ImageIO.read(img.getScreenshotAs(OutputType.FILE)));
                String result = performOCR(gray);

                log("OCR result: " + result);
                if (result.contains(expectedText)) return;
            } catch (Exception e) {
                log("OCR Error: " + e.getMessage());
            }
        }
        throw new AssertionError("No image found containing text: '" + expectedText + "' using OCR.");
    }

    public static void titleValidate(String action, String description, String value) {
        String expectedText = value.toLowerCase().trim();
        List<WebElement> headingElements = driver.findElements(By.tagName("h2"));

        for (WebElement h2 : headingElements) {
            try {
                BufferedImage gray = convertToGrayscale(ImageIO.read(h2.getScreenshotAs(OutputType.FILE)));
                String result = performOCR(gray);

                log("OCR result: " + result);
                if (result.contains(expectedText)) return;
            } catch (Exception e) {
                log("OCR Error: " + e.getMessage());
            }
        }
        throw new AssertionError("No h2 header found containing text: '" + expectedText + "' using OCR.");
    }

    public static void listItemValidation(String action, String description, String value) {
        List<String> expectedItems = Arrays.stream(value.split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .collect(Collectors.toList());

        List<WebElement> elements = driver.findElements(By.tagName("li"));
        Set<String> ocrResults = new HashSet<>();

        for (WebElement el : elements) {
            try {
                BufferedImage gray = convertToGrayscale(ImageIO.read(el.getScreenshotAs(OutputType.FILE)));
                String ocrText = performOCR(gray);
                if (!ocrText.isEmpty()) ocrResults.add(ocrText);
                log("OCR TEXT: [" + ocrText + "]");
            } catch (Exception e) {
                log("OCR Error: " + e.getMessage());
            }
        }

        List<String> notFound = expectedItems.stream()
                .filter(expected -> ocrResults.stream().noneMatch(ocr -> normalize(ocr).contains(normalize(expected))))
                .collect(Collectors.toList());

        if (!notFound.isEmpty()) {
            throw new AssertionError("List items not found via OCR: " + String.join(", ", notFound));
        }
    }

    private static boolean fuzzyMatch(String expected, String actual) {
        String normExpected = normalize(expected);
        String normActual = normalize(actual);

        LevenshteinDistance levenshtein = new LevenshteinDistance();
        int distance = levenshtein.apply(normExpected, normActual);
        int maxLength = Math.max(normExpected.length(), normActual.length());

        double similarity = 1.0 - ((double) distance / maxLength);
        log("Similarity: " + similarity);

        return similarity >= 0.7;
    }
    public static String normalize(String str) {
        if (str == null) return "";
        return str.toLowerCase().replaceAll("[^a-z0-9]", "");
    }

}
