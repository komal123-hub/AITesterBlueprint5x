package com.aitesterblueprint.salesforce.tests;

import com.aitesterblueprint.salesforce.pages.LoginPage;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.qameta.allure.testng.AllureTestNg;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

@Listeners(AllureTestNg.class)
@Feature("Salesforce login")
public class InvalidLoginTest {
    private WebDriver driver;
    private LoginPage loginPage;

    @BeforeTest
    public void setUp() {
        try {
            ChromeOptions options = new ChromeOptions();
            if (Boolean.getBoolean("headless")) {
                options.addArguments("--headless=new");
            }
            driver = new ChromeDriver(options);
            driver.manage().window().maximize();
            loginPage = new LoginPage(driver);
            loginPage.open();
        } catch (WebDriverException exception) {
            throw new IllegalStateException("Unable to start the headed Salesforce login test.", exception);
        }
    }

    @Test
    @Story("Invalid username and password")
    public void shouldRejectInvalidCredentials() {
        Assert.assertTrue(loginPage.isLoginFormReady(), "The Salesforce username login form should be available.");
        String username = System.getenv("SF_INVALID_USERNAME");
        String password = System.getenv("SF_INVALID_PASSWORD");
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new SkipException(
                    "Set SF_INVALID_USERNAME and SF_INVALID_PASSWORD to run the invalid-credentials test.");
        }
        loginPage.logIn(username, password, false);
        Assert.assertTrue(loginPage.isLoginErrorDisplayed(),
                "Salesforce should display a login error for invalid credentials.");
    }

    @AfterTest(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
