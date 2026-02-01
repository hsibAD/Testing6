package com.testing.tests;

import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.testing.utils.ExcelReader;

public class BrowserStackTest {
    
    private static final String USERNAME = "bsuser_iESpwZ";
    private static final String ACCESS_KEY = "VCvyyqDiKX7cMfpgLVEs";
    private static final String URL = "https://" + USERNAME + ":" + ACCESS_KEY + "@hub-cloud.browserstack.com/wd/hub";
    
    private WebDriver driver;
    private ExcelReader excelReader;
    
    @BeforeClass
    public void setup() {
        excelReader = new ExcelReader("test_data.xlsx");
    }
    
    @Test
    public void testOnChrome() throws Exception {
        runTestOnBrowser("Chrome", "latest", "Windows", "11");
    }
    
    @Test
    public void testOnFirefox() throws Exception {
        runTestOnBrowser("Firefox", "latest", "Windows", "11");
    }
    
    private void runTestOnBrowser(String browser, String version, String os, String osVersion) throws Exception {
        DesiredCapabilities caps = new DesiredCapabilities();
        
        Map<String, Object> bstackOptions = new HashMap<>();
        bstackOptions.put("os", os);
        bstackOptions.put("osVersion", osVersion);
        bstackOptions.put("sessionName", browser + " Test - Login");
        bstackOptions.put("buildName", "Assignment 6 - Data Driven Testing");
        bstackOptions.put("projectName", "Cross-Browser Testing");
        bstackOptions.put("video", "true");
        bstackOptions.put("networkLogs", "true");
        bstackOptions.put("consoleLogs", "info");
        bstackOptions.put("debug", "true");
        
        caps.setCapability("bstack:options", bstackOptions);
        caps.setCapability("browserName", browser);
        caps.setCapability("browserVersion", version);
        
        driver = new RemoteWebDriver(new URL(URL), caps);
        
        List<Map<String, String>> testData = excelReader.readTestData();
        
        for (int i = 0; i < Math.min(3, testData.size()); i++) {
            Map<String, String> data = testData.get(i);
            
            String testId = data.get("Test Case ID");
            String username = data.get("Username");
            String password = data.get("Password");
            
            System.out.println("Running " + testId + " on " + browser);
            
            try {
                driver.get("https://practicetestautomation.com/practice-test-login/");
                Thread.sleep(1000);
                
                driver.findElement(By.id("username")).sendKeys(username != null ? username : "");
                driver.findElement(By.id("password")).sendKeys(password != null ? password : "");
                driver.findElement(By.id("submit")).click();
                
                Thread.sleep(2000);
                
                String result;
                if (driver.getPageSource().contains("Logged In Successfully")) {
                    result = "PASS";
                } else {
                    result = "FAIL";
                }
                
                System.out.println(testId + " on " + browser + ": " + result);
                
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
        
        driver.quit();
    }
}
