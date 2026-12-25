package com.aitesterblueprint.salesforce.pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class LoginPage {
    private static final String LOGIN_URL = "https://login.salesforce.com/?login=1&locale=in";
    private static final By USERNAME_LOCATOR = By.xpath("//input[@id='username']");
    private static final By PASSWORD_LOCATOR = By.xpath("//input[@id='password']");
    private static final By LOGIN_BUTTON_LOCATOR = By.xpath("//input[@id='Login']");

    private final WebDriver driver;
    private final WebDriverWait wait;

    @FindBy(xpath = "//input[@id='username']")
    private WebElement username;

    @FindBy(xpath = "//input[@id='password']")
    private WebElement password;

    @FindBy(xpath = "//input[@id='Login']")
    private WebElement loginButton;

    @FindBy(xpath = "//input[@id='rememberUn']")
    private WebElement rememberMe;

    @FindBy(xpath = "//*[@id='error']")
    private WebElement loginError;

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        PageFactory.initElements(driver, this);
    }

    public void open() {
        try {
            driver.get(LOGIN_URL);
            wait.until(ExpectedConditions.visibilityOfElementLocated(USERNAME_LOCATOR));
        } catch (WebDriverException exception) {
            throw new IllegalStateException(
                    "Unable to open the Salesforce username login form. " + currentPageDescription(), exception);
        }
    }

    public boolean isLoginFormReady() {
        return isDisplayed(USERNAME_LOCATOR) && isDisplayed(LOGIN_BUTTON_LOCATOR) && rememberMe.isDisplayed();
    }

    public void logIn(String user, String secret, boolean rememberUsername) {
        try {
            wait.until(ExpectedConditions.visibilityOf(username)).clear();
            username.sendKeys(user);
            setRememberMe(rememberUsername);
            if (isDisplayed(PASSWORD_LOCATOR)) {
                password.sendKeys(secret);
                loginButton.click();
                return;
            }
            loginButton.click();
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(PASSWORD_LOCATOR),
                    ExpectedConditions.visibilityOf(loginError)));
            if (isDisplayed(PASSWORD_LOCATOR)) {
                password.sendKeys(secret);
                loginButton.click();
            }
        } catch (WebDriverException exception) {
            throw new IllegalStateException("Unable to submit the Salesforce login form.", exception);
        }
    }

    public boolean isLoginErrorDisplayed() {
        try {
            return wait.until(driver -> loginError.isDisplayed() && !loginError.getText().isBlank());
        } catch (WebDriverException exception) {
            throw new IllegalStateException("Unable to determine whether Salesforce displayed a login error.", exception);
        }
    }

    public boolean hasLeftLoginPage() {
        try {
            return wait.until(driver -> !driver.getCurrentUrl().contains("login.salesforce.com"));
        } catch (WebDriverException exception) {
            throw new IllegalStateException("Salesforce did not navigate away from the login page.", exception);
        }
    }

    private void setRememberMe(boolean selected) {
        if (rememberMe.isSelected() != selected) {
            rememberMe.click();
        }
    }

    private boolean isDisplayed(By locator) {
        List<WebElement> elements = driver.findElements(locator);
        return !elements.isEmpty() && elements.get(0).isDisplayed();
    }

    private String currentPageDescription() {
        String text = driver.findElements(By.xpath("//body")).stream()
                .findFirst()
                .map(WebElement::getText)
                .orElse("")
                .replaceAll("\\s+", " ");
        return "URL=" + driver.getCurrentUrl() + ", title=" + driver.getTitle()
                + ", text=" + text.substring(0, Math.min(text.length(), 400));
    }
}
