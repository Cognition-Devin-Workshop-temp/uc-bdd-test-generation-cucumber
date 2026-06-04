package com.bugtracker.selenium;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import com.bugtracker.BugLoggingApplication;

import java.net.URL;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class BugLifecycleTest {

    private static WebDriver driver;
    private static WebDriverWait wait;
    private static ConfigurableApplicationContext context;
    private static final String BASE_URL = "http://localhost:8080";

    @BeforeAll
    public static void setup() throws Exception {
        // Start the Spring Boot application
        context = SpringApplication.run(BugLoggingApplication.class,
                "--server.port=8080");

        // Set up Chrome WebDriver with local Chrome for Testing binary
        String chromeBinary = System.getProperty("chrome.binary",
                "/opt/.devin/chrome/chrome/linux-133.0.6943.126/chrome-linux64/chrome");
        String chromeDriverPath = System.getProperty("webdriver.chrome.driver",
                "/tmp/chromedriver-linux64/chromedriver");

        System.setProperty("webdriver.chrome.driver", chromeDriverPath);

        ChromeOptions options = new ChromeOptions();
        options.setBinary(chromeBinary);
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--remote-allow-origins=*");

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterAll
    public static void tearDown() {
        if (driver != null) {
            driver.quit();
        }
        if (context != null) {
            context.close();
        }
    }

    @Test
    @Order(1)
    public void testLoginPage() {
        driver.get(BASE_URL + "/login");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginForm")));

        assertTrue(driver.getTitle().contains("Login"));
        assertTrue(driver.findElement(By.id("username")).isDisplayed());
        assertTrue(driver.findElement(By.id("password")).isDisplayed());
        assertTrue(driver.findElement(By.id("loginButton")).isDisplayed());
    }

    @Test
    @Order(2)
    public void testLoginWithInvalidCredentials() {
        driver.get(BASE_URL + "/login");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginForm")));

        driver.findElement(By.id("username")).sendKeys("wronguser");
        driver.findElement(By.id("password")).sendKeys("wrongpass");
        driver.findElement(By.id("loginButton")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("error-message")));
        assertTrue(driver.findElement(By.id("error-message")).isDisplayed());
    }

    @Test
    @Order(3)
    public void testLoginWithValidCredentials() {
        driver.get(BASE_URL + "/login");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginForm")));

        driver.findElement(By.id("username")).sendKeys("admin");
        driver.findElement(By.id("password")).sendKeys("admin123");
        driver.findElement(By.id("loginButton")).click();

        wait.until(ExpectedConditions.urlContains("/bugs"));
        assertTrue(driver.getCurrentUrl().contains("/bugs"));
        assertTrue(driver.getTitle().contains("Bug Dashboard"));
    }

    @Test
    @Order(4)
    public void testCreateNewBug() {
        // Navigate to new bug form
        wait.until(ExpectedConditions.elementToBeClickable(By.id("newBugButton")));
        driver.findElement(By.id("newBugButton")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("bugForm")));

        // Fill in bug details
        driver.findElement(By.id("title")).sendKeys("Login button not working on mobile");
        driver.findElement(By.id("description")).sendKeys(
                "The login button does not respond to tap events on mobile devices. "
                + "Tested on iPhone 14 and Samsung Galaxy S23.");
        new Select(driver.findElement(By.id("priority"))).selectByVisibleText("High");

        // Submit the bug
        driver.findElement(By.id("submitBug")).click();

        // Verify redirect to bug list with success message
        wait.until(ExpectedConditions.urlContains("/bugs"));
        assertFalse(driver.getCurrentUrl().contains("/new"));

        // Verify the bug appears in the list
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("bugTable")));
        String pageSource = driver.getPageSource();
        assertTrue(pageSource.contains("Login button not working on mobile"));
    }

    @Test
    @Order(5)
    public void testViewBugDetail() {
        // Click on the first bug link
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".bug-link")));
        driver.findElement(By.cssSelector(".bug-link")).click();

        // Verify bug detail page
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("bugStatus")));
        String status = driver.findElement(By.id("bugStatus")).getText();
        assertEquals("New", status);

        String pageSource = driver.getPageSource();
        assertTrue(pageSource.contains("Login button not working on mobile"));
    }

    @Test
    @Order(6)
    public void testAssignBug() {
        // Assign the bug to developer
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("assigneeInput")));
        WebElement assigneeInput = driver.findElement(By.id("assigneeInput"));
        assigneeInput.clear();
        assigneeInput.sendKeys("developer");
        driver.findElement(By.id("assignBtn")).click();

        // Verify assignment and status change to Assigned
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("successMessage")));
        String status = driver.findElement(By.id("bugStatus")).getText();
        assertEquals("Assigned", status);

        String assignedTo = driver.findElement(By.id("assignedTo")).getText();
        assertEquals("developer", assignedTo);
    }

    @Test
    @Order(7)
    public void testTransitionToInProgress() {
        // Change status to In Progress
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("statusSelect")));
        new Select(driver.findElement(By.id("statusSelect"))).selectByVisibleText("In Progress");
        driver.findElement(By.id("updateStatusBtn")).click();

        // Verify status change
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("successMessage")));
        String status = driver.findElement(By.id("bugStatus")).getText();
        assertEquals("In Progress", status);
    }

    @Test
    @Order(8)
    public void testResolveBug() {
        // Enter resolution and mark as fixed
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("resolutionInput")));
        driver.findElement(By.id("resolutionInput")).sendKeys(
                "Fixed the mobile touch event handler. Added touchstart listener alongside click event.");
        driver.findElement(By.id("resolveBtn")).click();

        // Verify status change to Fixed
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("successMessage")));
        String status = driver.findElement(By.id("bugStatus")).getText();
        assertEquals("Fixed", status);
    }

    @Test
    @Order(9)
    public void testVerifyBug() {
        // Change status to Verified
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("statusSelect")));
        new Select(driver.findElement(By.id("statusSelect"))).selectByVisibleText("Verified");
        driver.findElement(By.id("updateStatusBtn")).click();

        // Verify status change
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("successMessage")));
        String status = driver.findElement(By.id("bugStatus")).getText();
        assertEquals("Verified", status);
    }

    @Test
    @Order(10)
    public void testCloseBug() {
        // Change status to Closed
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("statusSelect")));
        new Select(driver.findElement(By.id("statusSelect"))).selectByVisibleText("Closed");
        driver.findElement(By.id("updateStatusBtn")).click();

        // Verify status change
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("successMessage")));
        String status = driver.findElement(By.id("bugStatus")).getText();
        assertEquals("Closed", status);
    }

    @Test
    @Order(11)
    public void testReopenBug() {
        // Change status to Reopened
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("statusSelect")));
        new Select(driver.findElement(By.id("statusSelect"))).selectByVisibleText("Reopened");
        driver.findElement(By.id("updateStatusBtn")).click();

        // Verify status change
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("successMessage")));
        String status = driver.findElement(By.id("bugStatus")).getText();
        assertEquals("Reopened", status);
    }

    @Test
    @Order(12)
    public void testCloseReopenedBug() {
        // Close the reopened bug again
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("statusSelect")));
        new Select(driver.findElement(By.id("statusSelect"))).selectByVisibleText("Closed");
        driver.findElement(By.id("updateStatusBtn")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("successMessage")));
        String status = driver.findElement(By.id("bugStatus")).getText();
        assertEquals("Closed", status);
    }

    @Test
    @Order(13)
    public void testLogout() {
        // Click logout button
        wait.until(ExpectedConditions.elementToBeClickable(By.id("logoutButton")));
        driver.findElement(By.id("logoutButton")).click();

        // Verify redirect to login page with logout message
        wait.until(ExpectedConditions.urlContains("/login"));
        assertTrue(driver.getCurrentUrl().contains("/login"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("logout-message")));
        assertTrue(driver.findElement(By.id("logout-message")).isDisplayed());
    }

    @Test
    @Order(14)
    public void testAccessDeniedAfterLogout() {
        // Try to access bugs page after logout
        driver.get(BASE_URL + "/bugs");

        // Should be redirected to login
        wait.until(ExpectedConditions.urlContains("/login"));
        assertTrue(driver.getCurrentUrl().contains("/login"));
    }
}
