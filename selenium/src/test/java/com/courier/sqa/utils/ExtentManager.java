package com.courier.sqa.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import java.io.File;

/**
 * Singleton factory for AventStack ExtentReports HTML output.
 */
public final class ExtentManager {
  private static ExtentReports extent;

  private ExtentManager() {}

  public static synchronized ExtentReports getInstance() {
    if (extent == null) {
      File reportDir = new File("reports");
      if (!reportDir.exists()) {
        reportDir.mkdirs();
      }
      ExtentSparkReporter spark = new ExtentSparkReporter("reports/extent-report.html");
      spark.config().setTheme(Theme.STANDARD);
      spark.config().setDocumentTitle("Courier Shipment Tracking - Extent Report");
      spark.config().setReportName("Project 14: Selenium POM Automation Report");

      extent = new ExtentReports();
      extent.attachReporter(spark);
      extent.setSystemInfo("Project", "Project 14: Courier Shipment Tracking");
      extent.setSystemInfo("Framework", "Selenium 4 + TestNG + POM");
      extent.setSystemInfo("Browser", "Google Chrome");
    }
    return extent;
  }
}
