package com.portfolio;

import java.net.URL;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class LoginTests {
    private WebDriver driver;
    private String baseUrl;

    @BeforeMethod
    public void setUp() throws Exception {
        baseUrl = System.getProperty("baseUrl", "http://host.docker.internal:3000");
        String seleniumUrl = System.getProperty("seleniumUrl", "http://localhost:4444/wd/hub");
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
        driver = new RemoteWebDriver(new URL(seleniumUrl), options);
        driver.get(baseUrl);
    }

    @Test
    public void pageShowsLoginForm() {
        Assert.assertEquals(driver.getTitle(), "MediShop Demo Login");
        Assert.assertTrue(driver.findElement(By.id("login-button")).isDisplayed());
        Assert.assertTrue(driver.findElement(By.id("email")).isDisplayed());
    }

    @Test
    public void validCredentialsShowSuccess() {
        driver.findElement(By.id("email")).sendKeys("demo@medishop.test");
        driver.findElement(By.id("password")).sendKeys("Demo123!");
        driver.findElement(By.id("login-button")).click();

        WebElement message = driver.findElement(By.id("message"));
        Assert.assertEquals(message.getText(), "Login successful");
        Assert.assertTrue(message.getAttribute("class").contains("success"));
    }

    @Test
    public void invalidCredentialsShowError() {
        driver.findElement(By.id("email")).sendKeys("demo@medishop.test");
        driver.findElement(By.id("password")).sendKeys("wrong-password");
        driver.findElement(By.id("login-button")).click();

        WebElement message = driver.findElement(By.id("message"));
        Assert.assertEquals(message.getText(), "Invalid email or password");
        Assert.assertTrue(message.getAttribute("class").contains("error"));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
