# Data-Driven and Cross-Browser Testing

Java-based automated testing project using Selenium WebDriver, Apache POI, and BrowserStack.

**Website:** https://practicetestautomation.com/practice-test-login/

## Project Structure

```
test6/
├── src/
│   ├── main/java/com/testing/
│   │   └── utils/ExcelReader.java
│   └── test/java/com/testing/tests/
│       ├── LoginTest.java
│       └── BrowserStackTest.java
├── pom.xml
├── test_data.xlsx
└── README.md
```

## Setup

### Prerequisites
- Java 11+
- Maven
- Chrome browser

### Install Dependencies

```powershell
mvn clean install
```

## Test Data

Excel file `test_data.xlsx` contains 8 test cases:
- 2 positive tests (valid credentials)
- 6 negative tests (invalid inputs)

## Running Tests

### Task 1: Local Tests

```powershell
mvn test -Dtest=LoginTest
```

Results saved to `test_results.xlsx`

### Task 2: BrowserStack

1. Edit `BrowserStackTest.java` lines 13-14:
```java
private static final String USERNAME = "bsuser_iESpwZ";
private static final String ACCESS_KEY = "VCvyyqDiKX7cMfpgLVEs";
```

2. Run tests:
```powershell
mvn test -Dtest=BrowserStackTest
```

3. View results: https://automate.browserstack.com/

## BrowserStack Setup

1. Sign up at https://www.browserstack.com/
2. Get credentials from Account > Settings
3. Update in `BrowserStackTest.java`
4. Download screenshots and videos from dashboard after test execution
