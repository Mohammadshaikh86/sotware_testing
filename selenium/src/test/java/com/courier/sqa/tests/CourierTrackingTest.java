package com.courier.sqa.tests;

import com.courier.sqa.base.BaseTest;
import com.courier.sqa.pages.TrackingPage;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * 6 critical Selenium POM scenarios covering Project 14: Courier Shipment Tracking.
 */
public class CourierTrackingTest extends BaseTest {

  @Test(priority = 1, description = "TC-SEL-01: Create shipment and generate valid tracking ID")
  public void testCreateShipmentAndGenerateTrackingId() {
    TrackingPage trackingPage = new TrackingPage(driver);
    trackingPage.open(baseUrl);

    String trackingId = trackingPage.createShipment(
        "Alice Logistics", "Bob Receiver", "Mumbai Hub", "Pune Center", "2.5");
    test.info("Created shipment with Tracking ID: " + trackingId);

    Assert.assertTrue(
        trackingId.matches("^TRK-\\d{8}-[A-F0-9]{6}$"),
        "Expected generated tracking ID format TRK-YYYYMMDD-XXXXXX, got: " + trackingId);

    List<String> events = trackingPage.getTimelineEventTexts();
    Assert.assertEquals(events.size(), 1, "Initial shipment must contain 1 CREATED event");
    Assert.assertTrue(events.get(0).contains("CREATED"), "Initial timeline event should be CREATED");
  }

  @Test(priority = 2, description = "TC-SEL-02: Complete valid shipment lifecycle and verify tracking timeline")
  public void testCompleteShipmentLifecycleAndTimeline() {
    TrackingPage trackingPage = new TrackingPage(driver);
    trackingPage.open(baseUrl);

    String trackingId = trackingPage.createShipment(
        "Alice Logistics", "Bob Receiver", "Delhi Hub", "Jaipur Center", "4.0");
    test.info("Tracking ID: " + trackingId);

    trackingPage.submitEvent(trackingId, "PICKED_UP", "Delhi Origin Depot", "Picked up", null, null);
    Assert.assertTrue(trackingPage.getEventMessage().contains("PICKED_UP"));

    trackingPage.submitEvent(trackingId, "IN_TRANSIT", "NH48 Transit Hub", "In transit", null, null);
    Assert.assertTrue(trackingPage.getEventMessage().contains("IN_TRANSIT"));

    trackingPage.submitEvent(trackingId, "OUT_FOR_DELIVERY", "Jaipur Van #2", "Out for delivery", null, null);
    Assert.assertTrue(trackingPage.getEventMessage().contains("OUT_FOR_DELIVERY"));

    trackingPage.submitEvent(trackingId, "DELIVERED", "Jaipur Front Desk", "Handed over", "Bob Receiver", "OTP-4821");
    Assert.assertTrue(trackingPage.getEventMessage().contains("DELIVERED"));

    trackingPage.trackParcel(trackingId);
    List<String> events = trackingPage.getTimelineEventTexts();
    Assert.assertEquals(events.size(), 5, "Timeline should display all 5 lifecycle events");
    Assert.assertTrue(events.get(4).contains("DELIVERED"));
    Assert.assertTrue(events.get(4).contains("OTP-4821"));
  }

  @Test(priority = 3, description = "TC-SEL-03: Reject unknown tracking ID lookup")
  public void testUnknownTrackingIdRejected() {
    TrackingPage trackingPage = new TrackingPage(driver);
    trackingPage.open(baseUrl);

    trackingPage.trackParcel("TRK-00000000-UNKNOWN");
    String errMsg = trackingPage.getTrackMessage();
    test.info("Error message observed: " + errMsg);

    Assert.assertTrue(errMsg.contains("TRACKING_ID_NOT_FOUND"),
        "Expected TRACKING_ID_NOT_FOUND error, got: " + errMsg);
  }

  @Test(priority = 4, description = "TC-SEL-04: Reject duplicate shipment status event")
  public void testDuplicateEventRejected() {
    TrackingPage trackingPage = new TrackingPage(driver);
    trackingPage.open(baseUrl);

    String trackingId = trackingPage.createShipment(
        "Alice", "Bob", "Chennai", "Bengaluru", "1.8");

    trackingPage.submitEvent(trackingId, "PICKED_UP", "Chennai Hub", "Picked up", null, null);
    Assert.assertTrue(trackingPage.getEventMessage().contains("PICKED_UP"));

    // Duplicate PICKED_UP event
    trackingPage.submitEvent(trackingId, "PICKED_UP", "Chennai Hub", "Duplicate scan", null, null);
    String errMsg = trackingPage.getEventMessage();
    test.info("Duplicate event error: " + errMsg);

    Assert.assertTrue(errMsg.contains("DUPLICATE_EVENT"),
        "Expected DUPLICATE_EVENT error, got: " + errMsg);
  }

  @Test(priority = 5, description = "TC-SEL-05: Reject out-of-order state transition")
  public void testOutOfOrderTransitionRejected() {
    TrackingPage trackingPage = new TrackingPage(driver);
    trackingPage.open(baseUrl);

    String trackingId = trackingPage.createShipment(
        "Alice", "Bob", "Hyderabad", "Vizag", "3.0");

    // Attempt jump from CREATED directly to DELIVERED
    trackingPage.submitEvent(trackingId, "DELIVERED", "Vizag Hub", "Skipped steps", "Bob", "OTP-1111");
    String errMsg = trackingPage.getEventMessage();
    test.info("Out-of-order transition error: " + errMsg);

    Assert.assertTrue(errMsg.contains("INVALID_STATE_TRANSITION"),
        "Expected INVALID_STATE_TRANSITION error, got: " + errMsg);
  }

  @Test(priority = 6, description = "TC-SEL-06: Reject DELIVERED transition without delivery confirmation")
  public void testMissingDeliveryConfirmationRejected() {
    TrackingPage trackingPage = new TrackingPage(driver);
    trackingPage.open(baseUrl);

    String trackingId = trackingPage.createShipment(
        "Alice", "Bob", "Kolkata", "Patna", "2.2");

    trackingPage.submitEvent(trackingId, "PICKED_UP", "Kolkata Hub", "Picked up", null, null);
    trackingPage.submitEvent(trackingId, "IN_TRANSIT", "Eastern Rail Hub", "In transit", null, null);
    trackingPage.submitEvent(trackingId, "OUT_FOR_DELIVERY", "Patna Van #1", "Out for delivery", null, null);

    // Attempt DELIVERED without receivedBy / confirmationCode
    trackingPage.submitEvent(trackingId, "DELIVERED", "Patna Doorstep", "Missing proof", "", "");
    String errMsg = trackingPage.getEventMessage();
    test.info("Missing confirmation error: " + errMsg);

    Assert.assertTrue(errMsg.contains("MISSING_DELIVERY_CONFIRMATION"),
        "Expected MISSING_DELIVERY_CONFIRMATION error, got: " + errMsg);
  }
}
