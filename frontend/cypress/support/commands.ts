/// <reference types="cypress" />

declare global {
  namespace Cypress {
    interface Chainable {
      /** Setter opp en falsk elev-sesjon i localStorage */
      loginAsPupil(): Chainable<void>
      /** Setter opp en falsk lærer-sesjon i localStorage */
      loginAsTeacher(): Chainable<void>
    }
  }
}

Cypress.Commands.add('loginAsPupil', () => {
  const expiresAt = new Date(Date.now() + 60 * 60 * 1000).toISOString()
  cy.window().then((win) => {
    win.localStorage.setItem('token', 'fake-pupil-token')
    win.localStorage.setItem('refreshToken', 'fake-pupil-refresh-token')
    win.localStorage.setItem('accessTokenExpiresAt', expiresAt)
    win.localStorage.setItem('refreshTokenExpiresAt', expiresAt)
    win.localStorage.setItem('role', 'PUPIL')
    win.localStorage.setItem('username', 'test-elev')
  })
})

Cypress.Commands.add('loginAsTeacher', () => {
  const expiresAt = new Date(Date.now() + 60 * 60 * 1000).toISOString()
  cy.window().then((win) => {
    win.localStorage.setItem('token', 'fake-teacher-token')
    win.localStorage.setItem('refreshToken', 'fake-teacher-refresh-token')
    win.localStorage.setItem('accessTokenExpiresAt', expiresAt)
    win.localStorage.setItem('refreshTokenExpiresAt', expiresAt)
    win.localStorage.setItem('role', 'TEACHER')
    win.localStorage.setItem('username', 'test-laerer')
  })
})

export {}
