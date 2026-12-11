package com.courier.sqa.utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/**
 * Captures PNG screenshots to selenium/screenshots/ for audit and ExtentReports embedding.
 */
public final class ScreenshotUtil {
  private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

  private ScreenshotUtil() {}

  public static String capture(WebDriver driver, String scenarioName) {
    try {
      File dir = new File("screenshots");
      if (!dir.exists()) {
        dir.mkdirs();
      }
      String safeName = scenarioName.replaceAll("[^a-zA-Z0-9_-]", "_");
      String fileName = safeName + "_" + LocalDateTime.now().format(FORMATTER) + ".png";
      Path dest = Paths.get("screenshots", fileName);
      File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
      Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
      // Relative path from reports/extent-report.html to screenshots/<fileName>
      return "../screenshots/" + fileName;
    } catch (IOException e) {
      throw new RuntimeException("Failed to capture screenshot for " + scenarioName, e);
    }
  }
}
