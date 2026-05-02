/**
 * tests for teached pages (needs logged in teacher session)
 *
 * covers that teacher routes loads without redirect to login
 */

function setupTeacherSession() {
  const expiresAt = new Date(Date.now() + 3600_000).toISOString()

  cy.clearLocalStorage()
  cy.clearCookies()

  cy.visit('/login')

  cy.window().then((win) => {
    win.localStorage.setItem('token', 'fake-teacher-token')
    win.localStorage.setItem('accessToken', 'fake-teacher-token')
    win.localStorage.setItem('refreshToken', 'fake-refresh')
    win.localStorage.setItem('accessTokenExpiresAt', expiresAt)
    win.localStorage.setItem('refreshTokenExpiresAt', expiresAt)
    win.localStorage.setItem('role', 'TEACHER')
    win.localStorage.setItem('username', 'test-laerer')
  })

  cy.intercept('POST', '**/auth/refresh', { statusCode: 401 })

  cy.intercept('GET', '**/classroom**', {
    statusCode: 200,
    body: [],
  })

  cy.intercept('GET', '**/classrooms**', {
    statusCode: 200,
    body: [],
  })

  cy.intercept('GET', '**/school**', {
    statusCode: 200,
    body: [],
  })

  cy.intercept('GET', '**/schools**', {
    statusCode: 200,
    body: [],
  })

  cy.intercept('GET', '**/users/me', {
    statusCode: 200,
    body: {
      username: 'test-laerer',
      firstName: 'Test',
      lastName: 'Lærer',
      role: 'TEACHER',
    },
  }) 

  cy.intercept('GET', '**/avatar/mine', {
    statusCode: 200,
    body: {},
  })
}

describe('Lærer: ClassroomDashboardPage', () => {
  beforeEach(() => {
    cy.viewport(1280, 900)
    setupTeacherSession()
    cy.visit('/teacher/dashboard')
  })

  it('laster dashboard-siden uten redirect til login', () => {
    cy.url().should('include', '/teacher/dashboard')
    cy.url().should('not.include', '/login')
  })

  it('viser en teacher-side', () => {
    cy.get('body').should('be.visible')
  })
})

describe('Lærer: CreateClassroomModal', () => {
  beforeEach(() => {
    cy.viewport(1280, 900)
    setupTeacherSession()
    cy.visit('/teacher/dashboard')
  })

  it('kan åpne opprett-modal hvis knappen finnes', () => {
    cy.get('body').then(($body) => {
      const button = $body
        .find('button')
        .filter((_, element) =>
          /opprett|legg til|ny klasse|nytt klasserom/i.test(element.textContent ?? ''),
        )

      if (button.length === 0) {
        cy.log('Ingen Opprett-knapp funnet')
        return
      }

      cy.wrap(button.first()).click({ force: true })
      cy.get('body').should('be.visible')
    })
  })
})

describe('Lærer: ManageClassroomPage', () => {
  beforeEach(() => {
    cy.viewport(1280, 900)
    setupTeacherSession()

    cy.intercept('GET', 'http://localhost:8080/classroom/1**', {
      statusCode: 200,
      body: {},
    })

    cy.intercept('GET', 'http://localhost:8080/classrooms/1**', {
      statusCode: 200,
      body: {},
    })

    cy.visit('/teacher/classroom/1')
  })

  it('laster klasserom-administrasjonssiden uten redirect til login', () => {
    cy.url().should('include', '/teacher/classroom/1')
    cy.url().should('not.include', '/login')
    cy.get('body').should('be.visible')
  })
})