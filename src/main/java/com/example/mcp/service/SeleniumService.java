package com.example.mcp.service;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Service for managing Selenium WebDriver sessions and operations
 */
public class SeleniumService {
    private static final Logger logger = LoggerFactory.getLogger(SeleniumService.class);
    private WebDriver driver;
    private WebDriverWait wait;
    private String currentSessionId;

    public void initializeDriver(String browser, boolean headless) {
        try {
            if (driver != null) {
                driver.quit();
            }

            if ("firefox".equalsIgnoreCase(browser)) {
                FirefoxOptions options = new FirefoxOptions();
                if (headless) {
                    options.addArguments("--headless");
                }
                driver = new FirefoxDriver(options);
            } else {
                // Default to Chrome
                ChromeOptions options = new ChromeOptions();
                if (headless) {
                    options.addArguments("--headless");
                }
                driver = new ChromeDriver(options);
            }

            wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            currentSessionId = driver.getWindowHandle();
            logger.info("WebDriver initialized with browser: {}", browser);
        } catch (Exception e) {
            logger.error("Failed to initialize WebDriver", e);
            throw new RuntimeException("Failed to initialize WebDriver: " + e.getMessage(), e);
        }
    }

    public void navigate(String url) {
        ensureDriver();
        driver.get(url);
        logger.info("Navigated to: {}", url);
    }

    public Map<String, Object> findElement(String selector, String strategy) {
        ensureDriver();
        By by = getBySelector(selector, strategy);
        WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(by));
        
        Map<String, Object> result = new HashMap<>();
        result.put("found", true);
        result.put("tagName", element.getTagName());
        result.put("text", element.getText());
        return result;
    }

    public void clickElement(String selector, String strategy) {
        ensureDriver();
        By by = getBySelector(selector, strategy);
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(by));
        element.click();
        logger.info("Clicked element: {}", selector);
    }

    public void sendKeys(String selector, String strategy, String text) {
        ensureDriver();
        By by = getBySelector(selector, strategy);
        WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(by));
        element.clear();
        element.sendKeys(text);
        logger.info("Sent keys to element: {}", selector);
    }

    public Map<String, Object> getPageInfo() {
        ensureDriver();
        Map<String, Object> info = new HashMap<>();
        info.put("title", driver.getTitle());
        info.put("url", driver.getCurrentUrl());
        info.put("pageSource", driver.getPageSource());
        return info;
    }

    public String takeScreenshot() {
        ensureDriver();
        byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        return Base64.getEncoder().encodeToString(screenshot);
    }

    public void quit() {
        if (driver != null) {
            driver.quit();
            driver = null;
            wait = null;
            currentSessionId = null;
            logger.info("WebDriver session closed");
        }
    }

    private By getBySelector(String selector, String strategy) {
        if (strategy == null || "css".equalsIgnoreCase(strategy)) {
            return By.cssSelector(selector);
        } else if ("id".equalsIgnoreCase(strategy)) {
            return By.id(selector);
        } else if ("xpath".equalsIgnoreCase(strategy)) {
            return By.xpath(selector);
        } else if ("name".equalsIgnoreCase(strategy)) {
            return By.name(selector);
        } else if ("tag".equalsIgnoreCase(strategy)) {
            return By.tagName(selector);
        } else if ("class".equalsIgnoreCase(strategy)) {
            return By.className(selector);
        } else {
            return By.cssSelector(selector);
        }
    }

    private void ensureDriver() {
        if (driver == null) {
            initializeDriver("chrome", true);
        }
    }

    public boolean isInitialized() {
        return driver != null;
    }
}
