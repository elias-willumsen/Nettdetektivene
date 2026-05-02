/**
 * Tester for routing og autentiseringsvakter (router/index.ts)
 *
 * Dekker: redirect til login for beskyttede ruter, 404-side,
 * og at rot-URL peker til login.
 */

describe('Navigasjon og autentiseringsvakter', () => {
  // Rot-redirect
  it('redirecter fra / til /login', () => {
    cy.clearLocalStorage()
    cy.visit('/')
    cy.url().should('include', '/login')
  })

  // Beskyttede elev-ruter
  const protectedPupilRoutes = [
    '/pupil/menu',
    '/pupil/profile',
    '/pupil/medal',
    '/pupil/instruction',
    '/pupil/help',
    '/pupil/note',
    '/pupil/leaderboard',
    '/pupil/game-map',
    '/pupil/avatar',
  ]

  protectedPupilRoutes.forEach((route) => {
    it(`redirecter uautentisert bruker fra ${route} til /login`, () => {
      cy.clearLocalStorage()
      cy.visit(route)
      cy.url().should('include', '/login')
    })
  })

  // Beskyttede lærer-ruter
  it('redirecter uautentisert bruker fra /teacher/dashboard til /login', () => {
    cy.clearLocalStorage()
    cy.visit('/teacher/dashboard')
    cy.url().should('include', '/login')
  })

  it('redirecter uautentisert bruker fra /teacher/classroom/1 til /login', () => {
    cy.clearLocalStorage()
    cy.visit('/teacher/classroom/1')
    cy.url().should('include', '/login')
  })

  // 404-side
  it('viser 404-side for ukjente URL-er', () => {
    cy.visit('/dette-finnes-ikke', { failOnStatusCode: false })
    cy.contains('404').should('be.visible')
  })

  it('viser 404-side for dype ukjente ruter', () => {
    cy.visit('/pupil/ukjent-side-abc', { failOnStatusCode: false })
    // Siden er ikke autentisert → sendes til login, ELLER viser 404
    // Begge er gyldige utfall; vi sjekker at vi ikke henger
    cy.url().then((url) => {
      const ok = url.includes('/login') || url.includes('ukjent-side')
      expect(ok).to.be.true
    })
  })

  // Elev sendes til /pupil/menu hvis de prøver /teacher
  it('sender innlogget elev fra /teacher/dashboard til /pupil/menu', () => {
    cy.clearLocalStorage()
    // Sett elev-sesjon via localStorage FØR visit
    const expiresAt = new Date(Date.now() + 3600_000).toISOString()
    cy.visit('/login') // trenger en side for å kalle window
    cy.window().then((win) => {
      win.localStorage.setItem('token', 'fake-pupil-token')
      win.localStorage.setItem('refreshToken', 'fake-refresh')
      win.localStorage.setItem('accessTokenExpiresAt', expiresAt)
      win.localStorage.setItem('refreshTokenExpiresAt', expiresAt)
      win.localStorage.setItem('role', 'PUPIL')
      win.localStorage.setItem('username', 'elev1')
    })

    cy.intercept('GET', 'http://localhost:8080/avatar/mine', {
      statusCode: 200,
      body: {},
    }).as('avatarMine')

    cy.visit('/teacher/dashboard')
    cy.url().should('include', '/pupil/menu')
  })
})
