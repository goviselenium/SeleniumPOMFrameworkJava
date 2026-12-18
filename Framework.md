You are a Principal SDET / Test Automation Architect. Scaffold a complete, production-ready Selenium Page Object Model (POM) test automation framework in this repository using **Java 17, Maven, Selenium 4, TestNG, and ExtentReports 5**.

### 1. Architecture & Directory Structure
Create the following exact package and file layout:
```text
├── pom.xml
├── testng.xml
├── .gitignore
├── .github/workflows/ci-tests.yml
├── src/main/java/com/framework/
│   ├── config/ConfigReader.java
│   ├── driver/DriverFactory.java
│   ├── pages/
│   │   ├── BasePage.java
│   │   └── LoginPage.java
│   ├── reports/ExtentManager.java
│   └── utils/
│       └── ScreenshotUtil.java
└── src/test/
    ├── java/com/framework/
    │   ├── base/BaseTest.java
    │   ├── listeners/TestListener.java
    │   └── tests/LoginTest.java
    └── resources/
        └── config.properties