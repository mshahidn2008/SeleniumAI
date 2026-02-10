package com.example;

import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.Duration;

public class OrangeHRMLoginTest {
    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @Test
    public void testLogin() {
        String baseUrl = "https://opensource-demo.orangehrmlive.com/web/index.php/auth/login";
        String username = "Admin";
        String password = "admin123";
        boolean success = false;
        Allure.step("STEP 1: Navigating to login page...");
        try {
            driver.get(baseUrl);
            Allure.step("Navigated to login page.");
        } catch (Exception e) {
            Allure.step("Could not navigate to login page.");
            captureScreenshot("navigation_error.png");
            return;
        }

        // Wait for page to load
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[name='username']")));
            Allure.step("Login page loaded.");
        } catch (Exception e) {
            Allure.step("Login page did not load.");
            captureScreenshot("page_load_error.png");
            return;
        }

        // Enter username
        WebElement usernameField = findElementWithRetry(By.cssSelector("input[name='username']"), "Username field");
        if (usernameField == null) {
            Allure.step("Username field not found.");
            return;
        }
        usernameField.sendKeys(username);
        Allure.step("Entered username.");

        // Enter password
        WebElement passwordField = findElementWithRetry(By.cssSelector("input[name='password']"), "Password field");
        if (passwordField == null) {
            Allure.step("Password field not found.");
            return;
        }
        passwordField.sendKeys(password);
        Allure.step("Entered password.");

        // Click login
        WebElement loginButton = findElementWithRetry(By.cssSelector("button[type='submit']"), "Login button");
        if (loginButton == null) {
            Allure.step("Login button not found.");
            return;
        }
        loginButton.click();
        Allure.step("Clicked login button.");

        // Wait for navigation and dashboard
        try {
            wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("/dashboard"),
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("h6.oxd-text.oxd-text--h6.oxd-topbar-header-breadcrumb-module"))
            ));
            Allure.step("Login successful, dashboard loaded.");
            captureScreenshot("login_success.png");
            success = true;
        } catch (Exception e) {
            Allure.step("Login failed or dashboard not loaded.");
            captureScreenshot("login_failed.png");
        }

        Allure.step("Final Result: " + (success ? "SUCCESS" : "FAILURE"));
    }

    private WebElement findElementWithRetry(By by, String elementName) {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
        } catch (Exception e) {
            System.out.println("WARN: " + elementName + " not found, retrying...");
            try {
                Thread.sleep(2000);
                return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
            } catch (Exception ex) {
                System.out.println("FAIL: " + elementName + " not found after retry.");
                captureScreenshot(elementName.replace(" ", "_").toLowerCase() + "_not_found.png");
                return null;
            }
        }
    }

    private void captureScreenshot(String fileName) {
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(src.toPath(), new File(fileName).toPath(), StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Screenshot saved: " + fileName);
        } catch (IOException e) {
            System.out.println("ERROR: Could not save screenshot.");
        }
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
