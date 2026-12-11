# Defect Report — Project 14: Courier Shipment Tracking

| Field | Details |
| --- | --- |
| **Defect ID** | `DEF-014-01` |
| **Title** | Parcel allowed to transition from `OUT_FOR_DELIVERY` to `DELIVERED` without delivery confirmation |
| **Severity** | High |
| **Priority** | P1 |
| **Status** | Closed (Verified Fixed) |
| **Environment** | Node.js v22.18.0, Express REST API, Chrome (Selenium 4.27.0) |
| **Component** | `ShipmentService.addShipmentEvent` (`src/domain/shipmentService.ts`) & `POST /api/shipments/:trackingId/events` |
| **Linked Test Cases** | `TC-SEL-06` (`CourierTrackingTest.java`) |

---

## Preconditions
A parcel shipment exists in `OUT_FOR_DELIVERY` state (`CREATED -> PICKED_UP -> IN_TRANSIT -> OUT_FOR_DELIVERY`).

## Steps to Reproduce
1. Open the Courier Shipment Tracking UI (`http://localhost:3000`).
2. Create a shipment and advance its status through `PICKED_UP`, `IN_TRANSIT`, and `OUT_FOR_DELIVERY`.
3. Select `DELIVERED` in the **Update Shipment Event** form, enter a location, leave **Received By** and **Confirmation Code** empty, and click **Record Event**.

## Expected Result
The backend rejects the transition with HTTP `400 Bad Request` (`MISSING_DELIVERY_CONFIRMATION`), displays an error message in the UI, and keeps the parcel in `OUT_FOR_DELIVERY`.

## Actual Result (Before Fix)
The state machine only checked `ALLOWED_TRANSITIONS['OUT_FOR_DELIVERY'].includes('DELIVERED')` and marked the parcel as `DELIVERED` without recipient signature/confirmation proof.

## Root Cause
`ShipmentService.addShipmentEvent` lacked a guard validating non-empty `deliveryConfirmation.receivedBy` and `deliveryConfirmation.confirmationCode` when `input.status === 'DELIVERED'`.

## Fix & Verification
- **Resolution:** Added validation in `src/domain/shipmentService.ts` throwing `ShipmentError(400, 'MISSING_DELIVERY_CONFIRMATION', ...)` if `receivedBy` or `confirmationCode` is missing or whitespace-only.
- **Verification:** Executed `TC-SEL-06` in `selenium/src/test/java/com/courier/sqa/tests/CourierTrackingTest.java`; confirmed `[MISSING_DELIVERY_CONFIRMATION]` error is rendered, screenshot captured in `selenium/screenshots/`, and logged in `selenium/logs/automation.log`.
