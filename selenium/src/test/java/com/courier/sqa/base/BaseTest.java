package com.courier.sqa.base;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.courier.sqa.utils.ExtentManager;
import com.courier.sqa.utils.ScreenshotUtil;
import java.lang.reflect.Method;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

/**
 * Base test lifecycle managing WebDriver, Log4j2 logging, screenshots, and ExtentReports.
 */
public abstract class BaseTest {
  protected static final Logger log = LogManager.getLogger(BaseTest.class);
  protected static ExtentReports extent;
  protected WebDriver driver;
  protected ExtentTest test;
  protected String baseUrl;

  @BeforeSuite(alwaysRun = true)
  public void setupSuite() {
    extent = ExtentManager.getInstance();
    log.info("=== Starting Selenium POM Suite ===");
  }

  @BeforeMethod(alwaysRun = true)
  public void setupMethod(Method method) {
    baseUrl = System.getProperty("baseUrl", "http://localhost:3000");
    boolean headless = Boolean.parseBoolean(System.getProperty("headless", "true"));

    ChromeOptions options = new ChromeOptions();
    if (headless) {
      options.addArguments("--headless=new");
    }
    options.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1440,900");

    driver = new ChromeDriver(options);
    test = extent.createTest(method.getName());
    log.info("Started test: {} (baseUrl={}, headless={})", method.getName(), baseUrl, headless);
  }

  @AfterMethod(alwaysRun = true)
  public void tearDownMethod(ITestResult result) {
    if (driver != null) {
      String screenshotRelPath = ScreenshotUtil.capture(driver, result.getMethod().getMethodName());
      if (result.getStatus() == ITestResult.FAILURE) {
        log.error("FAILED: {} - {}", result.getMethod().getMethodName(), result.getThrowable().getMessage());
        test.log(Status.FAIL, result.getThrowable());
        test.fail("Failure screenshot",
            MediaEntityBuilder.createScreenCaptureFromPath(screenshotRelPath).build());
      } else if (result.getStatus() == ITestResult.SKIP) {
        log.warn("SKIPPED: {}", result.getMethod().getMethodName());
        test.log(Status.SKIP, "Test skipped");
      } else {
        log.info("PASSED: {}", result.getMethod().getMethodName());
        test.pass("Passed",
            MediaEntityBuilder.createScreenCaptureFromPath(screenshotRelPath).build());
      }
      driver.quit();
    }
  }

  @AfterSuite(alwaysRun = true)
  public void tearDownSuite() {
    if (extent != null) {
      extent.flush();
      log.info("=== Flushed Extent Report to selenium/reports/extent-report.html ===");
    }
  }
}
