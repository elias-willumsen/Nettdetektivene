# Nettdetektivene

## Bidragsytere
- Ida Aspenes-Isaksen ([@idaaspen](https://git.ntnu.no/idaaspen))
- Trang Minh Duong ([@trangmd](https://git.ntnu.no/trangmd))
- Oscar Kehinde Asplin Martins ([@okmartin](https://git.ntnu.no/okmartin))
- Trym Olaf Huneide Pedersen ([@topeders](https://git.ntnu.no/topeders))
- Mahshid Saleh ([@mahshids](https://git.ntnu.no/mahshids))
- Nicoline Lean Tønnessen ([@nicolilt](https://git.ntnu.no/nicolilt))
- Harald Theodor Helland Velde ([@htvelde](https://git.ntnu.no/htvelde))
- Elias André Willumsen ([@eliasaw](https://git.ntnu.no/eliasaw))


## Github Repository 
https://git.ntnu.no/demo-runners-09/idatt2106_2026_09.git

## Prosjektbeskrivelse

Nettdetektivene er en fullstack webapplikasjon for barnas opplæring i internettsikkerhet. Det bidrar til å gjøre læringen morsom ved å gjøre prosessen om til et spill med quizbaserte stoppesteder, tilpassbar og opplåsbar avatar, individuell notatskriving og morsomme visuelle og lydeffekter. Det finnes også et separat grensesnitt for lærere der de kan sjekke, kontrollere og redigere elevenes profiler og notater.


## Innholdsfortegnelse
- [Bidragsytere](#bidragsytere)
- [Prosjekbeskrivelse](#prosjektbeskrivelse)
- [Innholdsfortegnelse](#innholdsfortegnelse)
- [Test Data](#test-data)
- [Brukermanual](#brukermanual)
- [Tech Stack](#tech-stack)
- [Prosjektstruktur](#projektstruktur)
- [Systemarkitektur](#systemarkitektur)
  - [Backend](#backend)
  - [Frontend](#frontend)
  - [Database](#database)
- [Installasjon](#installasjon)
  - [Metode 1: Docker](#metode-1-docker)
  - [Metode 2: Lokal utvikling](#metode-2-lokal-utvikling)
- [Testing](#testing)
  - [Hvordan kjører testen](#hvordan-kjører-testen)
  - [Testdekning](#testdekning)
- [API-dokumentasjon](#api-dokumentasjon)
- [Fremtidige forbedringer](#fremtidige-forbedringer)

## Test Data 
Prosjektet bruker Flyway-migreringer til å opprette skjemaet og sette lokale testdata. Migreringsfiler finnes i `backend/src/main/resources/db/migration`.

Skole:

``

Testkonto:

- Elev: `` / ``
- Lærer: `` / ``


Rollebaserte use cases er illustrert i dette [use-case diagrammet](https://git.ntnu.no/demo-runners-09/idatt2106_2026_09/wiki/System#use-case).

## Brukermanual

For en rask veiledning til applikasjonens hovedarbeidsflyter og rollebasert tilgang, sjekk [brukermanual](https://git.ntnu.no/demo-runners-09/idatt2106_2026_09/wiki/System#brukermanual).

## Tech Stack
- Frontend: Vue 3, Vite, Vue Router, Pinia, Axios
- Backend: Java 21, Spring Boot, Spring Security, Spring Data JPA
- Database: MySQL, Flyway
- Auth: JWT
- Docs: OpenAPI/Swagger
- Testing: Vitest, Cypress, JUnit, Mockito
- Andre: Docker

## Prosjektstruktur
```
idatt2106_2026_09/
├─ backend/
│  ├─ src/
│  │  ├─ main/
│  │  │  ├─ .mvn/wrapper
│  │  │  ├─ java/
│  │  │  └─ resources/
│  │  │     └─ db/migration/
│  │  └─ test/
│  │     ├─ java/
│  │     └─ resources/
│  ├─ Dockerfile
│  └─ pom.xml
├─ database/
├─ frontend/
│  ├─ src/
│  │  ├─ api/
│  │  ├─ assets/
│  │  ├─ components/
│  │  ├─ router/
│  │  ├─ stores/
│  │  ├─ views/
│  │  └─ __tests__/
│  ├─ public/
│  ├─ cypress/
│  ├─ Dockerfile
│  └─ package.json
├─ .github/
├─ docker-compose.yml
├─ README.md
└─ CONTRIBUTING.md
```

## Systemarkitektur
[![Systemarkitektur](https://git.ntnu.no/user-attachments/assets/659647e5-b834-4f28-b483-3fa7b6154dd1)](https://git.ntnu.no/demo-runners-09/idatt2106_2026_09/wiki/System#arkitektur)

[Se systemarkitektur](https://git.ntnu.no/demo-runners-09/idatt2106_2026_09/wiki/System#arkitektur)

### Backend

Backend-systemet bruker en lagdelt Spring Boot-arkitektur. Kontrollere eksponerer HTTP-endepunkter, tjenester implementerer domenelogikk, repositorier håndterer persistens, og JPA-enheter kartlegger relasjonsmodellen. Cross-cutting concerns som validering, unntakshåndtering, JWT-autentisering og autorisasjon på metodenivå håndteres gjennom Spring Security og delte infrastrukturkomponenter.

### Frontend

Frontend-en er et Vue 3 SPA bygget med Vite. Ruting håndteres av Vue Router, applikasjonstilstand av Pinia og serverkommunikasjon med Axios-baserte API-moduler. Kodebasen er delt inn i visninger, gjenbrukbare komponenter, lagre og tjenestelag, slik at brukergrensesnitttilstand, navigasjon og backend-integrasjon forblir atskilt.

### Database

Persistenslaget støttes av MySQL støttes av NTNUs server for lokal utvikling og administreres gjennom Flyway-migreringer. Skjemaet er skoleomfattende og modellerer kjernedata for drift, autentiseringsdata og rapporteringsdata, inkludert brukere, oppgaver, temperaturlogger, avvik, korrigerende tiltak, tokenstatus, arkiverte rapporter og revisjonsposter.

## Komme i gang

### Metode 1: Docker

Krav:
- Docker
- Docker Compose

Docker Compose bruker `backend/.env.example` som standard backend-konfigurasjon for lokal utvikling og demonstrasjon.

Kjør applikasjonen:

```bash
docker compose up --build
```

Dette starter backend-en på `http://localhost:8080` og frontend-en på `http://localhost`.

### Metode 2: Lokal utvikling

Krav:

- Java 21
- Maven
- Node.js 20+
- npm

Sett opp backend-miljøet:

```bash
cp backend/.env.example backend/.env
```

Oppdater `JWT_SECRET` i `backend/.env`.

Installer frontend-avhengiheter:

```bash
cd frontend
npm install
```

Backend-avhengigheter løses automatisk av Maven.

Kjør backend-en:

```bash
cd backend
mvn spring-boot:run
```

Kjør frontend-programmet i en annen terminal:

```bash
cd frontend
npm run dev
```

Frontenden kjører på `http://localhost` og proxyer API-forespørsler til backend på `http://localhost:8080`.

## Testing

### Hvordan kjører testen

**Backend**

Backend-en inkluderer enhets-, repositori-, kontroller-, sikkerhets- og integrasjonstester.

Kjører alle backend-tester:
```bash
cd backend
mvn test
```

**Frontend — Enhetstester (Vitest)**

Frontend-en bruker [Vitest](https://vitest.dev/) for enhets- og komponenttesting. Testfiler ligger under `frontend/src/__tests__/`.

Kjører alle enhetstester en gang:
```bash
cd frontend
npm run test:unit
```

Kjører enhetstester i overvåkingsmodus (kjører på nytt ved filendringer):
```bash
cd frontend
npm test
```

**Frontend — End-to-End Tester (Cypress)**

Frontend-en bruker [Cypress](https://www.cypress.io/) for end-to-end testing. Testspesifikasjonene ligger under `frontend/cypress/e2e/` og dekker alle hovedsidene:

| Spesifikasjonsfil | Hva den dekker |
|---|---|
| `login.cy.js` | Dekker sidegjengivelse, feide-knapp, autentiseringsboks, fanebytte, skjemavalidering, pålogging og registrering |
| `navigation.cy.js` | Dekker omdiriger til innlogging for beskyttede ruter, 404-side, og at rot-URL-en peker til innlogging |
| `pupil.cy.js` | Dekker hovedside, navigasjon til andre sider, hjelpeside og resultattavleside |
| `teacher.cy.js` | Dekker at læreren ruter laster uten å omdirigere til innlogging |

Kjører end-to-end tester i bakgrunnen mot en forhåndsvisning av produksjonsversjonen:
```bash
cd frontend
npm run test:e2e
```

Åpne opp Cypress interaktiv test-runner (se etter endringer)::
```bash
cd frontend
npm run test:e2e:dev
```

> `test:e2e`-kommandoen bygger appen og serverer den på `http://localhost:4173` før Cypress kjøres. Sørg for at **backend kjører** på `http://localhost:8080` slik at API-kall løses riktig under testing.

### Testdekning

**Backend**

Generer backend-dekningsrapporten:

```bash
cd backend
mvn test
```

Backend-dekning kan bli funnet i den genererte JaCoCo-rapporten:

```text
backend/target/site/jacoco/index.html
```

**Frontend — Enhetstester**

Genererer en Vitest-dekningrapport:

```bash
cd frontend
npx vitest run --coverage
```

Dekningsresultatene kan bli funnet i:

```text
frontend/coverage/index.html
```

## API-Dokumentasjon

API-dokumentasjon er tilgjengelig via Swagger UI når backend kjører:

- `http://localhost:8080/swagger-ui/index.html`

## Fremtidige forbedringer 

**Funksjonelle forbedringer**

- Varslingssenteret for lærere å håndtere elevenes upassende språkbruk og atferd
- Bedre filtreringssytem som `fuzzy finder` som gjør det lettere for lærere å finne fram en elev

**Ikke-funksjonelle forbedringer**

- Bedre skalerbarhet og reponsivitet på applikasjonen som retter opp til universell utformingen
