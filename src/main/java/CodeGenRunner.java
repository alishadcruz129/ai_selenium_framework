import generator.TestCase;
import generator.TestCodeGenerator;
import nlp.NlpProcessor;
import utilities.FileNameUtil;

import java.io.IOException;
import java.util.List;

public class CodeGenRunner {
    public static void main(String[] args) throws IOException {
        String requirement =
                /**
                 * Add your requirement text here
                 * example:
                 * Signup Page Validation
                 * Verify the imagetitle is automation exercise
                 * Verify the top menu contain the list in order Home,Products,Cart,Signup / Login,Test Cases,API Testing,Video Tutorials,Contact us
                 * Verify the title is New User Signup
                 * The user enters in field signup name as alisha_testname in New User Signup
                 * The user enters in field signup email as test1111@gmail.com in New User Signup
                 */
                """
Signup Page Validation
Verify the imagetitle is automation exercise
""";

        // Generate class names using first line of requirement
        String testClassName = FileNameUtil.generateClassNameFromRequirement(requirement);

        // Generate method name using remaining lines
        String methodName = FileNameUtil.generateMethodNameFromRequirement(requirement);

        // Extract steps dynamically using NLP processor
        NlpProcessor processor = new NlpProcessor();
        List<TestCase> cases = processor.extractTestCases(requirement);

        // Generate test files (you may want to pass pageClassName as well depending on your generator)
        TestCodeGenerator.generateTestFiles("aigenerated", testClassName, methodName, cases);

    }
}
