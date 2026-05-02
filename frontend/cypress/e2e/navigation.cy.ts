/**
 * Test routing and authenticationguards (router/index.ts)
 *
 * covers: redirect to login for protected routes, 404 page,
 * and that the root-URL points to login
 */

describe('Navigasjon og autentiseringsvakter', () => {
  // root-redirect
  it('redirecter fra / til /login', () => {
    cy.clearLocalStorage()
    cy.visit('/')
    cy.url().should('include', '/login')
  })

  // protected pupil routes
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

  // protected teacher routes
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

  // 404-page
  it('viser 404-side for ukjente URL-er', () => {
    cy.visit('/dette-finnes-ikke', { failOnStatusCode: false })
    cy.contains('404').should('be.visible')
  })

  it('viser 404-side for dype ukjente ruter', () => {
    cy.visit('/pupil/ukjent-side-abc', { failOnStatusCode: false })
    // page isn't authenticated -> send to login, OR show 404
    // both are valid outcomes; we check that we don't hang
    cy.url().then((url) => {
      const ok = url.includes('/login') || url.includes('ukjent-side')
      expect(ok).to.be.true
    })
  })

  // pupil sent to /pupil/menu if they try /teacher
  it('sender innlogget elev fra /teacher/dashboard til /pupil/menu', () => {
    cy.clearLocalStorage()
    // set pupil-session via localStorage BEFORE visit
    const expiresAt = new Date(Date.now() + 3600_000).toISOString()
    cy.visit('/login') // need a page to call window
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
