package utilities;

import driver.DriverManager;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.ITessAPI;
import net.sourceforge.tess4j.Word;
import net.sourceforge.tess4j.util.LoadLibs;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import java.awt.Rectangle;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;

public class OcrSeleniumHelper {

    private WebDriver driver = DriverManager.getInstance().getDriver();
    private ITesseract tesseract;

    public OcrSeleniumHelper(WebDriver driver, String tessDataPath) {
        this.driver = driver;
        tesseract = new Tesseract();
        tesseract.setDatapath(tessDataPath);
        tesseract.setLanguage("eng");
    }

    /**
     * Takes screenshot and returns the BufferedImage.
     */
    private BufferedImage takeScreenshot() throws Exception {
        File screenshotFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        return ImageIO.read(screenshotFile);
    }

    /**
     * Find text on screen using OCR and return bounding box coordinates.
     */
    public Rectangle findTextCoordinates(String searchText) throws Exception {
        BufferedImage screenshot = takeScreenshot();
        List<Word> words = tesseract.getWords(screenshot, ITessAPI.TessPageIteratorLevel.RIL_TEXTLINE);

        searchText = searchText.trim().toLowerCase();

        for (net.sourceforge.tess4j.Word word : words) {
            String text = word.getText().trim().toLowerCase();
            if (text.contains(searchText)) {
                return word.getBoundingBox();  // return bounding rectangle of matched text line
            }
        }
        return null;  // not found
    }

    /**
     * Click on the location of the detected text on the screen.
     */
    public boolean clickByText(String visibleText) {
        try {
            Rectangle rect = findTextCoordinates(visibleText);
            if (rect == null) {
                System.out.println("Text not found on screen by OCR: " + visibleText);
                return false;
            }

            // Calculate the center point of the bounding box
            int centerX = rect.x + rect.width / 2;
            int centerY = rect.y + rect.height / 2;

            // Get browser window position and size for offset correction
            // This is optional and may vary based on OS and browser; adjust if needed
            Point windowPosition = driver.manage().window().getPosition();
            Dimension windowSize = driver.manage().window().getSize();

            // Selenium clicks relative to the viewport, so just use centerX, centerY directly if screenshot is viewport-sized

            Actions actions = new Actions(driver);
            actions.moveByOffset(centerX, centerY).click().perform();

            // After click, reset mouse position to avoid offset issues for next actions
            actions.moveByOffset(-centerX, -centerY).perform();

            System.out.println("Clicked on text: " + visibleText);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void listItemValidation(String expectedMenuItems, String ocrResult) {
        // Normalize OCR text
        String normalizedOCR = ocrResult
                .replaceAll("[^a-zA-Z0-9\\s/]", "")
                .toLowerCase()
                .replaceAll("\\s+", " ");

        // Optional fix: handle OCR misread
        normalizedOCR = normalizedOCR.replaceAll("\\bcat\\b", "cart");

        String[] expectedItems = expectedMenuItems.toLowerCase().split(",");
        int lastIndex = 0;

        for (String item : expectedItems) {
            item = item.trim();
            int currentIndex = normalizedOCR.indexOf(item);
            if (currentIndex == -1) {
                throw new AssertionError("List item '" + item + "' not found in OCR result.");
            }
            if (currentIndex < lastIndex) {
                throw new AssertionError("List item '" + item + "' is out of order in OCR result.");
            }
            lastIndex = currentIndex;
        }

        System.out.println("✅ All menu items found in correct order in OCR result.");
    }
}
