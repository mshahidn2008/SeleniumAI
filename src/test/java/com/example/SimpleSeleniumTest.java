package com.example;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Simple Selenium WebDriver test example
 */
public class SimpleSeleniumTest {

    private WebDriver driver;

    @BeforeEach
    public void setUp() {
        // You can change the browser by uncommenting the desired driver
        // Make sure you have the corresponding WebDriver installed
        
        // Chrome browser
        ChromeOptions chromeOptions = new ChromeOptions();
        // chromeOptions.addArguments("--headless"); // Run in headless mode (optional)
        driver = new ChromeDriver(chromeOptions);
        
        // Firefox browser (alternative)
        // FirefoxOptions firefoxOptions = new FirefoxOptions();
        // firefoxOptions.addArguments("--headless");
        // driver = new FirefoxDriver(firefoxOptions);
        
        // Edge browser (alternative)
        // EdgeOptions edgeOptions = new EdgeOptions();
        // edgeOptions.addArguments("--headless");
        // driver = new EdgeDriver(edgeOptions);
    }

    @Test
    public void testGoogleSearch() {
        // Navigate to Google
        driver.get("https://www.google.com");
        
        // Get the page title
        String pageTitle = driver.getTitle();
        
        // Verify that the title contains "Google"
        assertTrue(pageTitle.contains("Google"), 
            "Page title should contain 'Google', but was: " + pageTitle);
    }

    @Test
    public void testPageNavigation() {
        // Navigate to a test page
        driver.get("https://www.selenium.dev");
        
        // Verify we're on the correct page
        String currentUrl = driver.getCurrentUrl();
        assertTrue(currentUrl.contains("selenium.dev"), 
            "URL should contain 'selenium.dev', but was: " + currentUrl);
    }

    @Test
    public void testSauceDemoLogin() {
        // Step 1: Navigate to https://www.saucedemo.com/
        driver.get("https://www.saucedemo.com/");
        driver.manage().window().maximize();

        // Step 2: Wait until the login page is fully loaded
        org.openqa.selenium.WebElement usernameField = new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(10))
            .until(d -> d.findElement(org.openqa.selenium.By.id("user-name")));

        // Step 3: Locate the username input field with id "user-name"
        // Step 4: Enter the username: standard_user
        usernameField.sendKeys("standard_user");

        // Step 5: Locate the password input field with id "password"
        org.openqa.selenium.WebElement passwordField = driver.findElement(org.openqa.selenium.By.id("password"));
        // Step 6: Enter the password: secret_sauce
        passwordField.sendKeys("secret_sauce");

        // Step 7: Locate and click the Login button with id "login-button"
        org.openqa.selenium.WebElement loginButton = driver.findElement(org.openqa.selenium.By.id("login-button"));
        loginButton.click();

        // Step 8: Wait for navigation to complete (wait for inventory page)
        org.openqa.selenium.WebElement inventoryContainer = new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(10))
            .until(d -> d.findElement(org.openqa.selenium.By.id("inventory_container")));

        // Validate successful login by checking inventory page is displayed
        assertTrue(inventoryContainer.isDisplayed(), "Inventory page should be displayed after login.");
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
