package aigenerated.tests;

import driver.DriverManager;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public class TestSetup {

    protected WebDriver driver;

    @BeforeMethod
    public void setUp() {
        System.out.println("===== Initializing WebDriver =====");
        driver = DriverManager.getInstance().getDriver();
        driver.manage().window().maximize();
        driver.get("https://www.google.com");
    }

    @AfterMethod
    public void tearDown() {
        System.out.println("===== Quitting WebDriver =====");
        DriverManager.getInstance().quitDriver();
    }
}
