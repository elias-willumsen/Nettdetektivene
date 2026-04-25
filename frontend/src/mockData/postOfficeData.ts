export type AnswerOption = {
  text: string
  correct: boolean
  feedbackKey?: string
}

export type PostOfficeTask = {
  level: number
  description: string
  successTitle: string
  successSubtitle: string
  successMainText: string
  errorTitle: string
  errorSubtitle: string
  errorTipText: string
  noteText: string
  notebookTip: string
  sender: string
  subject: string
  body: string[]
  question: string
  options: AnswerOption[]
}

export type IntroNote = {
    title: string
    text: string
}

export const postOfficeIntroNote: IntroNote = {
  title: 'Lær å oppdage falske og mistenkelige e-poster',
  text: 'Noen e-poster er laget for å lure deg til å trykke på lenker eller dele informasjon. I dette oppdraget skal du lære å kjenne igjen tegn på at en e-post ikke er trygg.'
}

export const postOfficeTasks: PostOfficeTask[] = [
  {
    level: 1,
    description: 'Les e-posten nøye og velg hva du ville gjort.',
    successTitle: 'Fantastisk!',
    successSubtitle: 'Du klarte oppgave 1 av 3',
    successMainText: 'Du avslørte svindelen som en ekte mesterdetektiv!',
    errorTitle: 'Ikke helt riktig!',
    errorSubtitle: 'Vi trenger deg tilbake på saken, detektiv',
    errorTipText: 'Det er ikke trygt å klikke på mistenkelige lenker. Mange prøver å lure deg med premier eller hastverk.',
    noteText: 'Ny kunnskap er lagt til i notatblokken!',
    notebookTip: 'Falske e-poster kan ha rare avsendere, mistenkelige lenker eller be om personlig informasjon.',
    sender: 'giveaway@mrbeast-prize.net',
    subject: 'MRBEAST GAVEAWAY! Du vant 10 000 kr!!!',
    body: [
      'Hei!',
      'Gratulerer! Du er valgt som vinner av 10 000 kr i vår MrBeast giveaway.',
      'For å få premien må du trykke på lenken under og fylle inn navn, adresse og telefonnummer i dag.',
      'https://mrbeast-prize.net/claim-now',
      'Skynd deg! Tilbudet utløper om 1 time!'
    ],
    question: 'Hva er det tryggeste valget?',
    options: [
      {
        text: 'Trykke på lenken for å hente premien',
        correct: false,
        feedbackKey: 'CLICKED_SUSPICIOUS_LINK'
      },
      {
        text: 'Vise e-posten til en voksen før jeg gjør noe',
        correct: true
      },
      {
        text: 'Sende navn og adresse for å få premien',
        correct: false,
        feedbackKey: 'SHARED_PERSONAL_INFORMATION'
      }
    ]
  },
  {
    level: 2,
    description: 'Les e-posten nøye og tenk over om den virker trygg eller ikke.',
    successTitle: 'Fantastisk!',
    successSubtitle: 'Du klarte oppgave 2 av 3',
    successMainText: 'Du avslørte svindelen som en ekte mesterdetektiv!',
    errorTitle: 'Ikke helt riktig!',
    errorSubtitle: 'Vi trenger deg tilbake på saken, detektiv',
    errorTipText: 'Ikke alle e-poster er farlige. Noen er helt vanlige og trygge.',
    noteText: 'Ny kunnskap er lagt til i notatblokken!',
    notebookTip: 'Ikke alle e-poster er farlige. Se på avsender, språk og hva e-posten faktisk ber deg om.',
    sender: 'biblioteket@trondheim.kommune.no',
    subject: 'Påminnelse: Husk å levere boken din',
    body: [
      'Hei!',
      'Dette er en vennlig påminnelse om at boken du lånte på biblioteket må leveres innen fredag.',
      'Hvis du allerede har levert boken, kan du se bort fra denne meldingen.',
      'Med vennlig hilsen',
      'Trondheim folkebibliotek'
    ],
    question: 'Hvordan virker denne e-posten?',
    options: [
      {
        text: 'Denne virker trygg og vanlig',
        correct: true
      },
      {
        text: 'Denne er farlig fordi alle e-poster er mistenkelige',
        correct: false,
        feedbackKey: 'TRUSTED_REAL_EMAIL_IS_FAKE'
      },
      {
        text: 'Jeg burde sende passordet mitt tilbake',
        correct: false,
        feedbackKey: 'REPLIED_WITH_PASSWORD'
      }
    ]
  },
  {
    level: 3,
    description: 'Les meldingen nøye og tenk på hva som er det tryggeste å gjøre.',
    successTitle: 'Fantastisk!',
    successSubtitle: 'Du klarte oppgave 3 av 3',
    successMainText: 'Du avslørte svindelen som en ekte mesterdetektiv!',
    errorTitle: 'Ikke helt riktig!',
    errorSubtitle: 'Vi trenger deg tilbake på saken, detektiv',
    errorTipText: 'Koder du får på mobilen skal aldri deles med andre.',
    noteText: 'Ny kunnskap er lagt til i notatblokken!',
    notebookTip: 'Noen meldinger prøver å få deg til å stole på dem raskt. Det tryggeste valget er ofte å spørre en voksen.',
    sender: 'bestemor.kari.hansen@outlook-help.com',
    subject: 'Hei vennen, kan du hjelpe meg fort?',
    body: [
      'Hei kjære deg.',
      'Det er bestemor. Jeg har fått ny e-post og ny telefon, så jeg får ikke logget inn på tingene mine.',
      'Kan du sende meg telefonnummeret ditt og koden du får på mobilen hvis jeg prøver å logge inn?',
      'Jeg trenger hjelp med en gang, så ikke si det til noen ennå.',
      'Klem, bestemor'
    ],
    question: 'Hva bør du gjøre nå?',
    options: [
      {
        text: 'Svare med en gang, siden det er bestemor',
        correct: false,
        feedbackKey: 'TRUSTED_FAKE_SENDER'
      },
      {
        text: 'Ringe bestemor eller spørre en voksen først',
        correct: true
      },
      {
        text: 'Sende koden hvis hun spør om den',
        correct: false,
        feedbackKey: 'SHARED_SECURITY_CODE'
      }
    ]
  }
]