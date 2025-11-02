package generator;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

/***
 * * This TestCodeGenerator class dynamically creates two Java classes from a list of test cases:
 * Page class — containing a method with Selenium commands based on the provided TestCase list.
 * Test class — containing a TestNG @Test method that calls the generated page method.
 * It’s essentially a code generator for automated UI tests following the Page Object Model (POM) structure.
 */
public class TestCodeGenerator {

    public static void generateTestFiles(String basePackage, String baseName, String methodName, List<TestCase> testCases) {
        String pageClassName = baseName + "Page";
        String testClassName = baseName + "Test";

        String pagePackage = basePackage + ".pages";
        String testPackage = basePackage + ".tests";

        // Folder paths
        String basePath = "src/test";
        String pagePath = basePath + "/" + pagePackage.replace('.', '/');
        String testPath = basePath + "/" + testPackage.replace('.', '/');

        // Create folders if not already present
        new File(pagePath).mkdirs();
        new File(testPath).mkdirs();

        // Generate Page Class
        StringBuilder pageCode = new StringBuilder();
        pageCode.append("package ").append(pagePackage).append(";\n\n")
                .append("import org.openqa.selenium.WebDriver;\n")
                .append("import static utilities.DomExtractor.*;\n\n")
                .append("public class ").append(pageClassName).append(" {\n\n")
                .append("    public static void ").append(methodName).append("(WebDriver driver) {\n");

        for (TestCase testCase : testCases) {
            String action = testCase.getAction().toLowerCase();
            String element = testCase.getElement();
            String value = testCase.getValue();

            switch (action) {
                case "enters":
                    pageCode.append("        inputByDescription(\"")
                            .append(action)
                            .append("\", \"")
                            .append(element)
                            .append("\", \"")
                            .append(value)
                            .append("\"");

                    if (testCase.getContext() != null) {
                        pageCode.append(", \"")
                                .append(testCase.getContext())
                                .append("\"");
                    }

                    pageCode.append(");\n");
                    break;

                case "verify":
                    if (element.toLowerCase().contains("imagetitle")) {
                    pageCode.append("        titleInImgValidate(\"").append(action).append("\", \"").append(element).append("\", \"").append(value).append("\");\n");
                } else if(element.toLowerCase().contains("list")) {
                    pageCode.append("        listItemValidation(\"").append(action).append("\", \"").append(element).append("\", \"").append(value).append("\");\n");
                } else if(element.toLowerCase().contains("title")) {
                        pageCode.append("        titleValidate(\"").append(action).append("\", \"").append(element).append("\", \"").append(value).append("\");\n");
                    }
                    break;
                case "clicks":
                    pageCode.append("        clickByDescription(\"")
                            .append(element)
                            .append("\");\n");
                    break;
                case "selects":
                    pageCode.append("        selectDropdownByDescription(\"")
                            .append(element)
                            .append("\", \"")
                            .append(value)
                            .append("\");\n");
                    break;
                default:
                    pageCode.append("        // Unknown action: ")
                            .append(action)
                            .append(" on element: ")
                            .append(element)
                            .append("\n");
                    break;
            }
        }


        pageCode.append("    }\n")
                .append("}\n");

        writeToFile(pagePath + "/" + pageClassName + ".java", pageCode.toString());

        // Generate Test Class
        StringBuilder testCode = new StringBuilder();
        testCode.append("package ").append(testPackage).append(";\n\n")
                .append("import ").append(pagePackage).append(".").append(pageClassName).append(";\n")
                .append("import org.testng.annotations.Test;\n\n")
                .append("public class ").append(testClassName).append(" extends TestSetup {\n\n")
                .append("    @Test\n")
                .append("    public void runTest() {\n")
                .append("        ").append(pageClassName).append(".").append(methodName).append("(driver);\n")
                .append("    }\n")
                .append("}\n");

        writeToFile(testPath + "/" + testClassName + ".java", testCode.toString());
    }

    private static void writeToFile(String filePath, String content) {
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write(content);
            System.out.println("Generated: " + filePath);
        } catch (IOException e) {
            System.err.println("Error writing to file: " + filePath);
            e.printStackTrace();
        }
    }
}
