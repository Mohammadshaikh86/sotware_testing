# Requirements Traceability Matrix (RTM) — Project 14: Courier Shipment Tracking

| Req ID | Requirement / Testing Focus | Deliverable / Tool | Test Case ID | Artifact / File |
| --- | --- | --- | --- | --- |
| **REQ-01** | Create shipment with parcel metadata | Selenium POM | `TC-SEL-01` | `selenium/.../CourierTrackingTest.java` |
| **REQ-02** | Generate unique demo tracking ID (`TRK-YYYYMMDD-XXXXXX`) | Selenium POM / JMeter | `TC-SEL-01`, `JM-01` | `CourierTrackingTest.java`, `jmeter/01_create_shipment_load.jmx` |
| **REQ-03** | Update shipment events across lifecycle states | Selenium POM / Cypress / JMeter | `TC-SEL-02`, `TC-CYP-01`, `JM-03` | `CourierTrackingTest.java`, `courier_tracking.cy.js`, `03_update_events_stress.jmx` |
| **REQ-04** | Show chronological tracking timeline | Selenium POM / Cypress / JMeter | `TC-SEL-02`, `TC-CYP-01`, `JM-02` | `CourierTrackingTest.java`, `courier_tracking.cy.js`, `02_track_timeline_load.jmx` |
| **REQ-05** | Reject invalid state transitions | Selenium POM | `TC-SEL-05` | `selenium/.../CourierTrackingTest.java` |
| **TF-01** | Unknown tracking ID returns `TRACKING_ID_NOT_FOUND` (404) | Selenium POM | `TC-SEL-03` | `selenium/.../CourierTrackingTest.java` |
| **TF-02** | Duplicate event returns `DUPLICATE_EVENT` (409) | Selenium POM / JMeter | `TC-SEL-04`, `JM-03` | `CourierTrackingTest.java`, `jmeter/03_update_events_stress.jmx` |
| **TF-03** | Out-of-order transition returns `INVALID_STATE_TRANSITION` (400) | Selenium POM | `TC-SEL-05` | `selenium/.../CourierTrackingTest.java` |
| **TF-04** | Missing delivery confirmation returns `MISSING_DELIVERY_CONFIRMATION` (400) | Selenium POM / Defect Report | `TC-SEL-06`, `DEF-014-01` | `CourierTrackingTest.java`, `docs/DEFECT_REPORT.md` |
| **INF-01** | Extent Reports, Screenshots & Logging | ExtentReports + Log4j2 | All `TC-SEL-*` | `selenium/reports/extent-report.html`, `selenium/screenshots/`, `selenium/logs/automation.log` |
| **INF-02** | CI/CD automation pipeline | Jenkins | All Stages | `Jenkinsfile` |
