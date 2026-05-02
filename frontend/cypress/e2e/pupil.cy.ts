/**
 * Tester for elev-visninger (krever innlogget sesjon)
 *
 * Dekker: Hovedmeny, navigasjon til undersider, HjelpSide og LeaderboardSide.
 * Auth simuleres via localStorage før cy.visit().
 */

const BASE = 'http://localhost:8080'

/** Hjelper: setter elev-sesjon og stuber nødvendige API-kall */
function setupPupilSession() {
  const expiresAt = new Date(Date.now() + 3600_000).toISOString()

  cy.clearLocalStorage()
  cy.clearCookies()

  cy.visit('/login')

  cy.window().then((win) => {
    win.localStorage.setItem('token', 'fake-pupil-token')
    win.localStorage.setItem('accessToken', 'fake-pupil-token')
    win.localStorage.setItem('refreshToken', 'fake-refresh')
    win.localStorage.setItem('accessTokenExpiresAt', expiresAt)
    win.localStorage.setItem('refreshTokenExpiresAt', expiresAt)
    win.localStorage.setItem('role', 'PUPIL')
    win.localStorage.setItem('username', 'test-elev')
  })

  cy.intercept('GET', `${BASE}/avatar/mine`, {
    statusCode: 200,
    body: { gender: 'Jente', skinColor: '#f5cba7' },
  }).as('avatarMine')

  cy.intercept('GET', `${BASE}/avatar**`, { statusCode: 200, body: {} }).as('avatar')
  cy.intercept('GET', `${BASE}/user**`, { statusCode: 200, body: {} }).as('user')
  cy.intercept('GET', `${BASE}/users**`, { statusCode: 200, body: {} }).as('users')
  cy.intercept('GET', `${BASE}/level**`, { statusCode: 200, body: {} }).as('levels')
  cy.intercept('GET', `${BASE}/leaderboard**`, { statusCode: 200, body: [] }).as('leaderboard')
  cy.intercept('GET', `${BASE}/notebook**`, { statusCode: 200, body: [] }).as('notebook')
  cy.intercept('POST', `${BASE}/auth/refresh`, { statusCode: 401 }).as('refresh')

  // Brukes av spillkartet
  cy.intercept('POST', `${BASE}/stop/available`, {
    statusCode: 200,
    body: [
      {
        title: 'Detektivkontoret',
        assetUrl: '/images/default.png',
        locked: false,
      },
      {
        title: 'Nyhetskvartalet',
        assetUrl: '/images/default.png',
        locked: false,
      },
      {
        title: 'Fotografen',
        assetUrl: '/images/default.png',
        locked: true,
      },
      {
        title: 'Postkontoret',
        assetUrl: '/images/default.png',
        locked: true,
      },
    ],
  }).as('availableStops')

  cy.intercept('POST', '**/stop/available', {
    statusCode: 200,
    body: [
      {
        title: 'Detektivkontoret',
        assetUrl: '/images/default.png',
        locked: false,
      },
      {
        title: 'Nyhetskvartalet',
        assetUrl: '/images/default.png',
        locked: false,
      },
      {
        title: 'Fotografen',
        assetUrl: '/images/default.png',
        locked: true,
      },
      {
        title: 'Postkontoret',
        assetUrl: '/images/default.png',
        locked: true,
      },
    ],
  }).as('availableStopsWildcard')
}

function clickCovered(selector: string) {
  cy.get(selector).scrollIntoView().click({ force: true })
}

// Hovedmeny

describe('Elev: Hovedmeny (MainMenuPage)', () => {
  beforeEach(() => {
    cy.viewport(1280, 900)
    setupPupilSession()
    cy.visit('/pupil/menu')
  })

  it('laster /pupil/menu uten redirect til login', () => {
    cy.url().should('include', '/pupil/menu')
  })

  it('viser «Medaljer»-lenken', () => {
    cy.contains('Medaljer').should('be.visible')
  })

  it('viser «Ditt oppdrag»-lenken', () => {
    cy.contains('Ditt oppdrag').should('be.visible')
  })

  it('viser «Spillmeny»-lenken', () => {
    cy.contains('Spillmeny').should('be.visible')
  })

  it('viser «Hjelp»-lenken', () => {
    cy.contains('Hjelp').should('be.visible')
  })

  it('viser «Ledertavle»-lenken', () => {
    cy.contains('Ledertavle').should('be.visible')
  })

  it('viser «Ukens mysterium»-lenken', () => {
    cy.contains('Ukens mysterium').should('be.visible')
  })

  it('viser «Mine notater»-lenken', () => {
    cy.contains('Mine notater').should('be.visible')
  })

  it('viser «Min Profil»-teksten', () => {
    cy.contains('Min Profil').should('be.visible')
  })

  it('navigerer til /pupil/medal ved klikk på Medaljer', () => {
    clickCovered('#divMedal img')
    cy.url().should('include', '/pupil/medal')
  })

  it('navigerer til /pupil/instruction ved klikk på Ditt oppdrag', () => {
    clickCovered('#divTask img')
    cy.url().should('include', '/pupil/instruction')
  })

  it('navigerer til /pupil/leaderboard ved klikk på Ledertavle', () => {
    clickCovered('#divLeader img')
    cy.url().should('include', '/pupil/leaderboard')
  })

  it('navigerer til /pupil/note ved klikk på Mine notater', () => {
    clickCovered('#divNote img')
    cy.url().should('include', '/pupil/note')
  })

  it('navigerer til /pupil/mystery ved klikk på Ukens mysterium', () => {
    clickCovered('#divMystery img')
    cy.url().should('include', '/pupil/mystery')
  })

  it('navigerer til /pupil/game-map ved klikk på Spillmeny', () => {
    clickCovered('#picMap')
    cy.url().should('include', '/pupil/game-map')
  })

  it('navigerer til /pupil/profile ved klikk på Min Profil', () => {
    clickCovered('#polaroid')
    cy.url().should('include', '/pupil/profile')
  })
})

// PupilNavbar (footer)

describe('Elev: PupilNavbar', () => {
  beforeEach(() => {
    cy.viewport(1280, 900)
    setupPupilSession()
    cy.visit('/pupil/menu')
  })

  it('viser navigasjons-baren nederst', () => {
    cy.get('.bottom-bar').should('be.visible')
  })

  it('viser musikk-knappen', () => {
    cy.get('button[aria-label*="musikk"]').should('exist')
  })

  it('viser opplesings-knappen', () => {
    cy.get('button[aria-label*="opplesing"]').should('exist')
  })

  it('viser profil-lenken i navbaren', () => {
    cy.get('a[href="/pupil/profile"]').should('exist')
  })
})

// HjelpSide

describe('Elev: HelpPage', () => {
  beforeEach(() => {
    cy.viewport(1280, 900)
    setupPupilSession()
    cy.visit('/pupil/help')
  })

  it('laster hjelpesiden', () => {
    cy.url().should('include', '/pupil/help')
  })
})

// Instruksjonssside

describe('Elev: InstructionPage', () => {
  beforeEach(() => {
    cy.viewport(1280, 900)
    setupPupilSession()
    cy.intercept('GET', `${BASE}/game**`, { statusCode: 200, body: {} }).as('game')
    cy.visit('/pupil/instruction')
  })

  it('laster instruksjonssiden', () => {
    cy.url().should('include', '/pupil/instruction')
  })
})