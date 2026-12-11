package com.courier.sqa.pages;

import java.time.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Shared BasePage encapsulating explicit waits, typing, clicking, and Log4j2 step logging.
 */
public abstract class BasePage {
  protected final WebDriver driver;
  protected final WebDriverWait wait;
  protected final Logger log = LogManager.getLogger(getClass());

  protected BasePage(WebDriver driver) {
    this.driver = driver;
    this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
  }

  protected WebElement waitForVisible(By locator) {
    return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
  }

  protected void type(By locator, String value) {
    WebElement el = waitForVisible(locator);
    el.clear();
    el.sendKeys(value);
  }

  protected void click(By locator) {
    wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
  }

  protected void selectByValue(By locator, String value) {
    WebElement el = waitForVisible(locator);
    new Select(el).selectByValue(value);
  }

  protected String getText(By locator) {
    return waitForVisible(locator).getText().trim();
  }
}
