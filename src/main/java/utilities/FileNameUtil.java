package utilities;

import java.util.*;
import java.util.regex.*;

public class FileNameUtil {

    // Generate test class name, e.g. SignupTest
    public static String generateClassNameFromRequirement(String requirement) {
        String pageName = extractPagePrefix(requirement);
        return capitalize(pageName);
    }

    // Generate page class name, e.g. SignupPage
    public static String generatePageClassNameFromRequirement(String requirement) {
        String pageName = extractPagePrefix(requirement);
        return capitalize(pageName) + "Page";
    }

    // Generate method name as "verify" + pageName, e.g. verifySignup
    public static String generateMethodNameFromRequirement(String requirement) {
        String pageName = extractPagePrefix(requirement);
        return "verify" + capitalize(pageName);
    }

    // Extract page prefix (words before "Page" in first line)
    private static String extractPagePrefix(String requirement) {
        String[] lines = requirement.split("\\R");
        if (lines.length == 0) return "Generic";

        String firstLine = lines[0].trim();
        Matcher matcher = Pattern.compile("^(.*?)\\s+[Pp]age").matcher(firstLine);
        if (matcher.find()) {
            return matcher.group(1).trim().replaceAll("\\s+", "");
        }

        
        return "Generic";
    }

   // Capitalize first letter helper
    private static String capitalize(String word) {
        return word.length() > 0
                ? Character.toUpperCase(word.charAt(0)) + word.substring(1)
                : word;
    }
}
