package com.testing.tests;

import com.testing.utils.ExcelReader;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.*;

import java.io.IOException;
import java.util.*;

public class LoginTest {
    
    private WebDriver driver;
    private ExcelReader excelReader;
    private List<Map<String, String>> testResults;
    
    @BeforeClass
    public void setup() {
        WebDriverManager.chromedriver().setup();
        excelReader = new ExcelReader("test_data.xlsx");
        testResults = new ArrayList<>();
    }
    
    @Test
    public void runDataDrivenTests() throws IOException {
        List<Map<String, String>> testData = excelReader.readTestData();
        
        for (Map<String, String> data : testData) {
            driver = new ChromeDriver();
            driver.manage().window().maximize();
            
            String testId = data.get("Test Case ID");
            String username = data.get("Username");
            String password = data.get("Password");
            String expectedResult = data.get("Expected Result");
            
            System.out.println("Running test: " + testId);
            
            try {
                driver.get("https://practicetestautomation.com/practice-test-login/");
                Thread.sleep(1000);
                
                driver.findElement(By.id("username")).sendKeys(username != null ? username : "");
                driver.findElement(By.id("password")).sendKeys(password != null ? password : "");
                driver.findElement(By.id("submit")).click();
                
                Thread.sleep(2000);
                
                String actualResult;
                String actualMessage;
                
                if (driver.getPageSource().contains("Logged In Successfully")) {
                    actualResult = "PASS";
                    actualMessage = "Logged In Successfully";
                } else if (driver.getPageSource().contains("Your username is invalid!")) {
                    actualResult = "FAIL";
                    actualMessage = "Your username is invalid!";
                } else if (driver.getPageSource().contains("Your password is invalid!")) {
                    actualResult = "FAIL";
                    actualMessage = "Your password is invalid!";
                } else {
                    actualResult = "UNKNOWN";
                    actualMessage = "Unexpected result";
                }
                
                String status = actualResult.equals(expectedResult) ? "PASSED" : "FAILED";
                
                Map<String, String> result = new HashMap<>(data);
                result.put("Actual Result", actualResult);
                result.put("Test Status", status);
                result.put("Actual Message", actualMessage);
                
                testResults.add(result);
                
                System.out.println(testId + ": " + status + " (Expected: " + expectedResult + ", Actual: " + actualResult + ")");
                
            } catch (Exception e) {
                System.err.println("Error in test " + testId + ": " + e.getMessage());
                Map<String, String> result = new HashMap<>(data);
                result.put("Actual Result", "ERROR");
                result.put("Test Status", "FAILED");
                result.put("Actual Message", e.getMessage());
                testResults.add(result);
            } finally {
                driver.quit();
            }
        }
    }
    
    @AfterClass
    public void tearDown() throws IOException {
        excelReader.writeResults(testResults, "test_results.xlsx");
        System.out.println("\nResults saved to test_results.xlsx");
        
        long passed = testResults.stream()
            .filter(r -> "PASSED".equals(r.get("Test Status")))
            .count();
        long failed = testResults.stream()
            .filter(r -> "FAILED".equals(r.get("Test Status")))
            .count();
        
        System.out.println("\nTotal: " + testResults.size() + 
                         ", Passed: " + passed + 
                         ", Failed: " + failed);
    }
}
