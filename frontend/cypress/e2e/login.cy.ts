/**
 * test for loginpage (LoginPage.vue)
 *
 * covers: page rendering, feide button, auth box, tab switching,
 * form validation, login and registration (APIs are intercepted)
 */

describe('Innloggingsside', () => {
  beforeEach(() => {
    cy.clearLocalStorage()
    cy.clearCookies()
    cy.viewport(1280, 900)
    cy.visit('/login')
  })

  function openAuthBox() {
    cy.contains('button', 'Logg inn med Feide').click()
    cy.get('.auth-box').should('exist')
  }

  function switchToRegister() {
    openAuthBox()
    cy.contains('button.tab-button', 'Registrer').click()
    cy.contains('button.tab-button', 'Registrer').should('have.class', 'active')
  }

  function submitForm() {
    cy.contains('button', 'Gå videre').scrollIntoView().click({ force: true })
  }

  function clearLoginFields() {
    cy.contains('label', 'Brukernavn').find('input').clear()
    cy.contains('label', 'Passord').find('input').clear()
  }

  // basic page
  it('viser tittelen «Nettdetektivene»', () => {
    cy.contains('h1', 'Nettdetektivene').should('be.visible')
  })

  it('viser Feide-knappen', () => {
    cy.contains('button', 'Logg inn med Feide').should('be.visible')
  })

  it('viser ikke auth-boksen før Feide-knappen trykkes', () => {
    cy.get('.auth-box').should('not.exist')
  })

  // open auth box
  it('viser auth-boksen etter klikk på Feide-knappen', () => {
    openAuthBox()
    cy.get('.auth-box').should('be.visible')
  })

  it('starter i innloggings-modus med riktig aktiv fane', () => {
    openAuthBox()

    cy.contains('button.tab-button', 'Logg inn').should('have.class', 'active')
    cy.contains('button.tab-button', 'Registrer').should('not.have.class', 'active')
  })

  // tab switching
  it('bytter til registreringsfane ved klikk', () => {
    switchToRegister()

    cy.contains('button.tab-button', 'Registrer').should('have.class', 'active')
    cy.contains('button.tab-button', 'Logg inn').should('not.have.class', 'active')
  })

  it('viser ekstra felter i registreringsfanen', () => {
    switchToRegister()

    cy.contains('label', 'Fornavn').should('exist').scrollIntoView()
    cy.contains('label', 'Etternavn').should('exist').scrollIntoView()
    cy.contains('label', 'Rolle').should('exist').scrollIntoView()
    cy.contains('label', 'Skoler').should('exist').scrollIntoView()
  })

  it('skjuler ekstra registreringsfelter i innloggingsfanen', () => {
    openAuthBox()

    cy.contains('label', 'Fornavn').should('not.exist')
    cy.contains('label', 'Etternavn').should('not.exist')
    cy.contains('label', 'Rolle').should('not.exist')
    cy.contains('label', 'Skoler').should('not.exist')
  })

  // form-validation: login
  it('viser feilmelding ved tom innlogging', () => {
    openAuthBox()
    clearLoginFields()

    submitForm()

    cy.contains('Skriv inn brukernavn og passord').should('exist').scrollIntoView()
  })

  it('viser feilmelding ved tomt passord', () => {
    openAuthBox()
    clearLoginFields()

    cy.contains('label', 'Brukernavn').find('input').type('testbruker')

    submitForm()

    cy.contains('Skriv inn brukernavn og passord').should('exist').scrollIntoView()
  })

  // form-validation: registring
  it('viser feilmelding ved ufullstendig registreringsskjema', () => {
    switchToRegister()

    cy.contains('label', 'Brukernavn').find('input').clear().type('nybruker')
    cy.contains('label', 'Passord').find('input').clear().type('passord123')

    submitForm()

    cy.contains('Fyll ut alle feltene').should('exist').scrollIntoView()
  })

  // successful login (API-stub)
  it('sender bruker til /pupil/menu etter vellykket innlogging som elev', () => {
    cy.intercept('POST', '**/auth/login', {
      statusCode: 200,
      body: {
        accessToken: 'mocked-token',
        refreshToken: 'mocked-refresh',
        accessTokenExpiresAt: new Date(Date.now() + 3600_000).toISOString(),
        refreshTokenExpiresAt: new Date(Date.now() + 7200_000).toISOString(),
        username: 'elev1',
        role: 'PUPIL',
      },
    }).as('loginRequest')

    cy.intercept('GET', '**/avatar/mine', {
      statusCode: 200,
      body: {},
    }).as('avatarMine')

    openAuthBox()
    clearLoginFields()

    cy.contains('label', 'Brukernavn').find('input').type('elev1')
    cy.contains('label', 'Passord').find('input').type('passord123')

    submitForm()

    cy.wait('@loginRequest')
    cy.url().should('include', '/pupil/menu')
  })

  it('sender lærer til /teacher/dashboard etter vellykket innlogging', () => {
    cy.intercept('POST', '**/auth/login', {
      statusCode: 200,
      body: {
        accessToken: 'mocked-token',
        refreshToken: 'mocked-refresh',
        accessTokenExpiresAt: new Date(Date.now() + 3600_000).toISOString(),
        refreshTokenExpiresAt: new Date(Date.now() + 7200_000).toISOString(),
        username: 'laerer1',
        role: 'TEACHER',
      },
    }).as('loginRequest')

    cy.intercept('GET', '**/classroom**', {
      statusCode: 200,
      body: [],
    }).as('classrooms')

    cy.intercept('GET', '**/classrooms**', {
      statusCode: 200,
      body: [],
    }).as('classroomsPlural')

    openAuthBox()
    clearLoginFields()

    cy.contains('label', 'Brukernavn').find('input').type('laerer1')
    cy.contains('label', 'Passord').find('input').type('passord123')

    submitForm()

    cy.wait('@loginRequest')
    cy.url().should('include', '/teacher/dashboard')
  })

  it('viser feilmelding fra API ved feil passord', () => {
    cy.intercept('POST', '**/auth/login', {
      statusCode: 401,
      body: { message: 'Feil brukernavn eller passord.' },
    }).as('loginFailed')

    openAuthBox()
    clearLoginFields()

    cy.contains('label', 'Brukernavn').find('input').type('elev1')
    cy.contains('label', 'Passord').find('input').type('feilpassord')

    submitForm()

    cy.wait('@loginFailed')
    cy.get('.error-message').should('exist').scrollIntoView()
  })

  // successful registring (API-stub)
  it('viser suksessmelding og bytter til innloggingsfane etter registrering', () => {
    cy.intercept('POST', '**/auth/register', {
      statusCode: 200,
      body: { message: 'Bruker registrert. Du kan nå logge inn.' },
    }).as('registerRequest')

    switchToRegister()

    cy.contains('label', 'Fornavn').find('input').clear().type('Ola')
    cy.contains('label', 'Etternavn').find('input').clear().type('Nordmann')
    cy.contains('label', 'Brukernavn').find('input').clear().type('ola123')
    cy.contains('label', 'Passord').find('input').clear().type('passord123')
    cy.contains('label', 'Rolle').find('select').select('TEACHER')
    cy.contains('label', 'Skoler').find('input').clear().type('Trondheim skole')

    submitForm()

    cy.wait('@registerRequest')
    cy.get('.success-message').should('exist').scrollIntoView()
    cy.contains('button.tab-button', 'Logg inn').should('have.class', 'active')
  })
})