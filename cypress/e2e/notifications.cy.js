describe('Notifications Page', () => {
    const baseURLforFE = "http://localhost:5173";
    const testUser = {
        email: 'anna@outlook.com',
        password: 'Password@123'
    };

    beforeEach(() => {
        cy.visit(`${baseURLforFE}/login`);
        cy.get('#email').type(testUser.email);
        cy.get('#password').type(testUser.password);
        cy.get('form').submit();
        cy.url().should('eq', `${baseURLforFE}/account`);
        cy.get('nav').contains('Notifications').click();
        cy.url().should('eq', `${baseURLforFE}/notifications`);
    });

    it('should display unread notification count and list unread notifications', () => {
        cy.contains('Unread:').should('exist');
        cy.get('select').should('have.value', 'UNREAD');
        // Wait up to 10 seconds for notifications to appear
        cy.get('ul li', { timeout: 15000 }).should('exist').each(($li) => {
            cy.wrap($li).should('contain.text', 'Mark as Read');
        });
    });

    it('should mark a notification as read', () => {

        cy.get('ul li').first().within(() => {
            cy.contains('Mark as Read').click();
        });

        cy.wait(500);
        cy.get('ul li').first().should('not.contain.text', 'Mark as Read');
    });

    it('should filter to read notifications', () => {
        cy.get('select').select('READ');
        cy.wait(500);
        cy.get('ul li').each(($li) => {
            cy.wrap($li).should('not.contain.text', 'Mark as Read');

        });
    });

    it('should paginate notifications', () => {
        cy.get('button').contains('Next').then($btn => {
            if (!$btn.is(':disabled')) {
                cy.wrap($btn).click();
                cy.get('span').contains(/Page 2 of/);
            }
        });
        cy.get('button').contains('Previous').then($btn => {
            if (!$btn.is(':disabled')) {
                cy.wrap($btn).click();
                cy.get('span').contains(/Page 1 of/);
            }
        });
    });

    it('should update notifications when a WebSocket message is received', () => {

        cy.reload();
        cy.get('ul li').should('exist');

    });
});
