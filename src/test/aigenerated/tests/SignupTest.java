package aigenerated.tests;

import aigenerated.pages.SignupPage;
import org.testng.annotations.Test;

public class SignupTest extends TestSetup {

    @Test
    public void runTest() {
        SignupPage.verifySignup(driver);
    }
}
