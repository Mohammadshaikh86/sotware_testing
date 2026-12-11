describe('Courier Shipment Tracking - Cypress E2E Scenario', () => {
  it('TC-CYP-01: creates a shipment, updates tracking events, and verifies the parcel timeline', () => {
    cy.visit('/');

    // 1. Create shipment and verify generated tracking ID
    cy.get('#senderName').type('Cypress Express');
    cy.get('#recipientName').type('Dana Customer');
    cy.get('#origin').type('Bangalore Hub');
    cy.get('#destination').type('Chennai Center');
    cy.get('#weightKg').clear().type('3.5');
    cy.get('#createForm button[type="submit"]').click();

    cy.get('#createMsg')
      .should('be.visible')
      .invoke('text')
      .should('match', /^Created shipment: TRK-\d{8}-[A-F0-9]{6}$/);

    // 2. Update event to PICKED_UP
    cy.get('#eventStatus').select('PICKED_UP');
    cy.get('#eventLocation').type('Bangalore Origin Hub');
    cy.get('#eventDescription').type('Parcel picked up by Cypress courier');
    cy.get('#eventForm button[type="submit"]').click();
    cy.get('#eventMsg').should('contain', 'to PICKED_UP');

    // 3. Update event to IN_TRANSIT
    cy.get('#eventStatus').select('IN_TRANSIT');
    cy.get('#eventLocation').clear().type('Krishnagiri Highway Hub');
    cy.get('#eventDescription').clear().type('In transit toward Chennai');
    cy.get('#eventForm button[type="submit"]').click();
    cy.get('#eventMsg').should('contain', 'to IN_TRANSIT');

    // 4. Track parcel and verify full timeline
    cy.get('#trackForm button[type="submit"]').click();
    cy.get('#timelineBox').should('contain', 'IN_TRANSIT');
    cy.get('#timelineBox .timeline li').should('have.length', 3);
    cy.get('#timelineBox .timeline li').eq(0).should('contain', 'CREATED');
    cy.get('#timelineBox .timeline li').eq(1).should('contain', 'PICKED_UP');
    cy.get('#timelineBox .timeline li').eq(2).should('contain', 'IN_TRANSIT');
  });
});
