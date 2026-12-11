package com.courier.sqa.pages;

import java.util.List;
import java.util.stream.Collectors;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Page Object for the Courier Shipment Tracking UI (create shipment, update events, track timeline).
 */
public class TrackingPage extends BasePage {
  // Create Shipment form locators
  private final By senderInput = By.id("senderName");
  private final By recipientInput = By.id("recipientName");
  private final By originInput = By.id("origin");
  private final By destinationInput = By.id("destination");
  private final By weightInput = By.id("weightKg");
  private final By createSubmitButton = By.cssSelector("#createForm button[type='submit']");
  private final By createMessage = By.id("createMsg");

  // Update Event form locators
  private final By eventTrackingIdInput = By.id("eventTrackingId");
  private final By eventStatusSelect = By.id("eventStatus");
  private final By eventLocationInput = By.id("eventLocation");
  private final By eventDescriptionInput = By.id("eventDescription");
  private final By receivedByInput = By.id("receivedBy");
  private final By confirmationCodeInput = By.id("confirmationCode");
  private final By eventSubmitButton = By.cssSelector("#eventForm button[type='submit']");
  private final By eventMessage = By.id("eventMsg");

  // Track Parcel & Timeline locators
  private final By trackInput = By.id("trackInput");
  private final By trackSubmitButton = By.cssSelector("#trackForm button[type='submit']");
  private final By trackMessage = By.id("trackMsg");
  private final By timelineBox = By.id("timelineBox");
  private final By timelineItems = By.cssSelector("#timelineBox .timeline li");

  public TrackingPage(WebDriver driver) {
    super(driver);
  }

  public void open(String baseUrl) {
    log.info("Opening Courier Shipment Tracking UI at {}", baseUrl);
    driver.get(baseUrl);
    waitForVisible(senderInput);
  }

  public String createShipment(
      String sender, String recipient, String origin, String destination, String weightKg) {
    log.info("Creating shipment from {} to {} ({} kg)", origin, destination, weightKg);
    type(senderInput, sender);
    type(recipientInput, recipient);
    type(originInput, origin);
    type(destinationInput, destination);
    type(weightInput, weightKg);
    click(createSubmitButton);

    wait.until(d -> getText(createMessage).startsWith("Created shipment:"));
    String message = getText(createMessage);
    String trackingId = message.replace("Created shipment:", "").trim();
    log.info("Generated tracking ID: {}", trackingId);
    return trackingId;
  }

  public void submitEvent(
      String trackingId,
      String status,
      String location,
      String description,
      String receivedBy,
      String confirmationCode) {
    log.info("Submitting event status={} for trackingId={}", status, trackingId);
    type(eventTrackingIdInput, trackingId);
    selectByValue(eventStatusSelect, status);
    type(eventLocationInput, location);
    if (description != null) {
      type(eventDescriptionInput, description);
    }
    if ("DELIVERED".equals(status)) {
      if (receivedBy != null && !receivedBy.isEmpty()) {
        type(receivedByInput, receivedBy);
      } else {
        waitForVisible(receivedByInput).clear();
      }
      if (confirmationCode != null && !confirmationCode.isEmpty()) {
        type(confirmationCodeInput, confirmationCode);
      } else {
        waitForVisible(confirmationCodeInput).clear();
      }
    }
    String previousMsg = driver.findElement(eventMessage).getText();
    click(eventSubmitButton);
    wait.until(d -> {
      String current = d.findElement(eventMessage).getText();
      return !current.isEmpty() && (!current.equals(previousMsg) || current.contains(status) || current.contains("["));
    });
  }

  public String getEventMessage() {
    return getText(eventMessage);
  }

  public void trackParcel(String trackingId) {
    log.info("Tracking parcel with ID: {}", trackingId);
    type(trackInput, trackingId);
    click(trackSubmitButton);
    wait.until(d ->
        !d.findElement(trackMessage).getText().trim().isEmpty()
            || !d.findElement(timelineBox).getText().trim().isEmpty());
  }

  public String getTrackMessage() {
    return getText(trackMessage);
  }

  public String getTimelineSummaryText() {
    return getText(timelineBox);
  }

  public List<String> getTimelineEventTexts() {
    waitForVisible(timelineItems);
    List<WebElement> items = driver.findElements(timelineItems);
    return items.stream().map(e -> e.getText().trim()).collect(Collectors.toList());
  }
}
