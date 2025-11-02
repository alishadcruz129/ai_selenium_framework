package aigenerated.pages;

import org.openqa.selenium.WebDriver;
import static utilities.DomExtractor.*;

public class SignupPage {

    public static void verifySignup(WebDriver driver) {
        titleInImgValidate("verify", "imagetitle", "automation exercise");
        listItemValidation("verify", "list", "Home , Products , Cart , Signup / Login , Test Cases , API Testing , Video Tutorials , Contact us");
        titleValidate("verify", "title", "New User Signup");
        inputByDescription("enters", "name", "alisha_testname", "New User Signup");
        inputByDescription("enters", "email", "test1111@gmail.com", "New User Signup");
    }
}
