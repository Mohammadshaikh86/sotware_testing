# Project 14: Courier Shipment Tracking — SQA Deliverables

**Objective:** Track a parcel using a generated demo tracking number (`TRK-YYYYMMDD-XXXXXX`), update shipment events, display the tracking timeline, and reject invalid transitions.

## Deliverables Checklist
1. **Selenium POM Framework (6 Critical Scenarios):** `selenium/src/test/java/com/courier/sqa/` (`TC-SEL-01` to `TC-SEL-06`)
2. **Cypress E2E Test (1 Scenario):** `cypress/e2e/courier_tracking.cy.js` (`TC-CYP-01`)
3. **JMeter Load Tests (3 Scenarios):**
   - `jmeter/01_create_shipment_load.jmx`
   - `jmeter/02_track_timeline_load.jmx`
   - `jmeter/03_update_events_stress.jmx`
4. **Extent Reports:** `selenium/reports/extent-report.html`
5. **Screenshots & Logging:** `selenium/screenshots/*.png` and `selenium/logs/automation.log`
6. **Defect Report:** `docs/DEFECT_REPORT.md`
7. **Traceability Matrix:** `docs/TRACEABILITY_MATRIX.md`
8. **Jenkins Pipeline:** `Jenkinsfile`

## Running Locally

1. **Install dependencies & start the Courier Tracking server:**
   ```bash
   npm install
   npm start
   ```
2. **Run Selenium POM suite (generates Extent Report, screenshots, and logs):**
   ```bash
   cd selenium && mvn test -DbaseUrl=http://localhost:3000 -Dheadless=true
   ```
3. **Run Cypress scenario:**
   ```bash
   npm run test:cypress
   ```
4. **Run 3 JMeter load test scenarios:**
   ```bash
   mkdir -p jmeter/results
   jmeter -n -t jmeter/01_create_shipment_load.jmx -l jmeter/results/01_create.jtl
   jmeter -n -t jmeter/02_track_timeline_load.jmx -l jmeter/results/02_track.jtl
   jmeter -n -t jmeter/03_update_events_stress.jmx -l jmeter/results/03_events.jtl
   ```
