import step1Ai from '@/assets/images/photographer/step1-ai.png'
import step1Real from '@/assets/images/photographer/step1-real.png'
import step2Manipulated from '@/assets/images/photographer/step2-manipulated.png'
import step2Real from '@/assets/images/photographer/step2-real.png'
import step3Ai from '@/assets/images/photographer/step3-ai.png'
import step3Manipulated from '@/assets/images/photographer/step3-manipulated.png'
import step3Real from '@/assets/images/photographer/step3-real.png'

export type PhotographerCard = {
    id: string
    imageUrl: string
    options: string[]
    correctOption: string
}

export type PhotographerTask = {
  level: number
  description: string
  color: string
  successTitle: string
  successSubtitle: string
  successMainText: string
  errorTitle: string
  errorSubtitle: string
  errorTipText: string
  noteText: string
  notebookTip: String
  cards: PhotographerCard[]
}

export type IntroNote = {
  title: string
  text: string
}

export const photographerIntroNote: IntroNote = {
  title: 'Lær å oppdage ekte, KI, manipulerte bilder',
  text: 'På nettet finnes både ekte bilder og bilder laget av kunstig intelligens (KI). Se nøye etter små feil i bildene, det er som en morsom detektivjobb.'
}

export const photographerTasks: PhotographerTask[] = [
  {
    level: 1,
    description:'Analyser bildene og finn det KI-genererte bildet og det ekte bildet. Velg ett riktig alternativ under hvert bilde.',
    color: '#4F86C6',
    successTitle: 'Helt rett!',
    successSubtitle: 'Du fant både KI-bildet og det ekte bildet!',
    successMainText: 'Godt jobbet, detektiv!',
    errorTitle: 'Ikke helt...',
    errorSubtitle: 'Se nøye på ansikt, hender og bakgrunn.',
    errorTipText: 'KI-bilder har ofte små detaljer som ser unaturlige ut.',
    noteText: 'Ny kunnskap er lagt til i notatblokken!',
    notebookTip: 'KI lager bilder ved å analysere store mengder bilder fra internett.',
    cards: [
      {
        id: 'left',
        imageUrl: step1Ai,
        options: [
          'KI fordi ansiktet ser unaturlig ut',
          'Ekte fordi noe i bakgrunnen ser normal ut',
          'KI fordi noe i bildet ser unaturlig ut'
        ],
        correctOption: 'KI fordi ansiktet ser unaturlig ut'
      },
      {
        id: 'right',
        imageUrl: step1Real,
        options: [
          'Ekte fordi ansiktet ser naturlig ut',
          'KI fordi lys og bakgrunn ser unaturlige ut',
          'KI fordi noe i bildet ser kunstig ut'
        ],
        correctOption: 'Ekte fordi ansiktet ser naturlig ut'
      }
    ]
  },
  {
    level: 2,
    description:
      'Finn det manipulerte bildet og det ekte bildet. Velg riktige begrunnelser.',
    color: '#4F86C6',
    successTitle: 'Helt rett!',
    successSubtitle: 'Du fant både det manipulerte og ekte bildet!',
    successMainText: 'Bra jobbet!',
    errorTitle: 'Ikke helt...',
    errorSubtitle: 'Se etter ting som virker lagt til eller endret.',
    errorTipText: 'Et manipulert bilde kan være ekte i bunnen, men noen deler kan være endret.',
    noteText: 'Ny kunnskap er lagt til i notatblokken!',
    notebookTip: 'Et manipulert bilde blir laget ved å flytte på deler av et bilde, endre størrelse eller farger.',
    cards: [
      {
        id: 'left',
        imageUrl: step2Manipulated,
        options: [
          'Manipulert fordi noe i bildet virker lagt til',
          'Ekte fordi alt ser vanlig ut',
          'KI fordi hele bildet ser tegnet ut'
        ],
        correctOption: 'Manipulert fordi noe i bildet virker lagt til'
      },
      {
        id: 'right',
        imageUrl: step2Real,
        options: [
          'Ekte fordi bildet ser naturlig ut',
          'Manipulert fordi bakgrunnen er lys',
          'KI fordi bildet er veldig tydelig'
        ],
        correctOption: 'Ekte fordi bildet ser naturlig ut'
      }
    ]
  },
  {
    level: 3,
    description: 'Se nøye på bildene og velg hva som passer best: ekte, KI-generert eller manipulert.',
    color: '#4F86C6',
    successTitle: 'Supert!',
    successSubtitle: 'Du klarte siste nivå!',
    successMainText: 'Nå kan du lettere kjenne igjen ulike typer bilder.',
    errorTitle: 'Ikke helt...',
    errorSubtitle: 'Prøv igjen og bruk detaljene i bildet.',
    errorTipText: 'Sjekk lys, bakgrunn og andre detaljene.',
    noteText: 'Ny kunnskap er lagt til i notatblokken!',
    notebookTip: 'KI kan gjøre små feil i detaljer, proporsjoner og bakgrunnen.',
    cards: [
      {
        id: 'left',
        imageUrl: step3Ai,
        options: [
          'KI-generert fordi detaljene ser unaturlige ut',
          'Ekte fordi bildet er skarpt',
          'Manipulert fordi bare bakgrunnen er endret'
        ],
        correctOption: 'KI-generert fordi detaljene ser unaturlige ut'
      },
      {
        id: 'middle',
        imageUrl: step3Manipulated,
        options: [
          'Ekte fordi bildet er skarpt',
          'Manipulert fordi noe virker endret i bildet',
          'KI-generert fordi bildet er fargerikt'
        ],
        correctOption: 'Manipulert fordi noe virker endret i bildet'
      },
      {
        id: 'right',
        imageUrl: step3Real,
        options: [
          'KI-generert fordi bildet er pent',
          'Manipulert fordi lyset er sterkt',
          'Ekte fordi bildet ser naturlig ut'
        ],
        correctOption: 'Ekte fordi bildet ser naturlig ut'
      }
    ]
  }
]