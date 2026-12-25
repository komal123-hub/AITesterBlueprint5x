# Salesforce Selenium Framework

This Maven project uses Java 17, Selenium, TestNG, PageFactory, XPath locators, and Allure. Chrome runs in headed mode by default; set `-Dheadless=true` only when headless execution is wanted.

Set credentials in the local shell environment before running the authenticated tests:

```sh
export SF_USERNAME='your Salesforce username'
export SF_PASSWORD='your Salesforce password'
export SF_INVALID_USERNAME='an authorized test username that should be rejected'
export SF_INVALID_PASSWORD='an authorized invalid-test password'
mvn test
```

Tests without their matching environment variables skip after confirming the login form is available. The framework does not store credentials in source files or submit placeholder credentials.

Generate and view the Allure report with:

```sh   
mvn io.qameta.allure:allure-maven:2.15.0:report
```

Open `target/site/allure-maven-plugin/index.html` to view the generated report.
