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
  cards: PhotographerCard[]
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
    cards: [
      {
        id: 'left',
        imageUrl: 'src/assets/images/photographer/step1-ai.png',
        options: [
          'KI fordi ansiktet ser unaturlig ut',
          'Ekte fordi noe i bakgrunnen ser normal ut',
          'KI fordi noe i bildet ser unaturlig ut'
        ],
        correctOption: 'KI fordi ansiktet ser unaturlig ut'
      },
      {
        id: 'right',
        imageUrl: 'src/assets/images/photographer/step1-real.png',
        options: [
          'Ekte fordi ansiktet ser naturlig ut',
          'Ekte fordi lys og bakgrunn ser naturlige ut',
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
    successSubtitle: 'Du fant det manipulerte bildet!',
    successMainText: 'Bra jobbet!',
    errorTitle: 'Ikke helt...',
    errorSubtitle: 'Se etter ting som virker lagt til eller endret.',
    errorTipText: 'Et manipulert bilde kan være ekte i bunnen, men noen deler kan være endret.',
    noteText: 'Ny kunnskap er lagt til i notatblokken!',
    cards: [
      {
        id: 'left',
        imageUrl: 'src/assets/images/photographer/step2-manipulated.png',
        options: [
          'Manipulert fordi noe i bildet virker lagt til',
          'Ekte fordi alt ser vanlig ut',
          'KI fordi hele bildet ser tegnet ut'
        ],
        correctOption: 'Manipulert fordi noe i bildet virker lagt til'
      },
      {
        id: 'right',
        imageUrl: 'src/assets/images/photographer/step2-real.png',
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
    errorTipText: 'Sjekk lys, ansikter, fingre og bakgrunn.',
    noteText: 'Ny kunnskap er lagt til i notatblokken!',
    cards: [
      {
        id: 'left',
        imageUrl: 'src/assets/images/photographer/step3-ai.png',
        options: [
          'KI-generert fordi detaljene ser unaturlige ut',
          'Ekte fordi ansiktet ser glad ut',
          'Manipulert fordi bare bakgrunnen er endret'
        ],
        correctOption: 'KI-generert fordi detaljene ser unaturlige ut'
      },
      {
        id: 'middle',
        imageUrl: 'src/assets/images/photographer/step3-manipulated.png',
        options: [
          'Ekte fordi bildet er skarpt',
          'Manipulert fordi noe virker endret i bildet',
          'KI-generert fordi bildet er fargerikt'
        ],
        correctOption: 'Manipulert fordi noe virker endret i bildet'
      },
      {
        id: 'right',
        imageUrl: 'src/assets/images/photographer/step3-real.png',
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