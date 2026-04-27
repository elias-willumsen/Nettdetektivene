export type NewsArticle = {
  title: string
  text: string
  image?: string
  source: string
  explanation: string
  real: boolean
}

export type NewsTask = {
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
  notebookTip: string
  newsCollection: NewsArticle[]
}

export type IntroNote = {
  title: string;
  text: string;
}

export const newsQuarterIntroNote: IntroNote = {
  title: 'Lær å kjenne igjen ekte og falske nyheter',
  text: 'Ikke alt du leser på nettet er sant. Noen nyheter er laget for å lure deg eller få deg til å reagere raskt. I dette oppdraget skal du øve på å skille mellom troverdige og useriøse nyheter.'
};

export const newsQuarterTasks: NewsTask[] = [
    {
        level: 1,
        description: 'Finn den ekte artikkelen (nivå 1)!',
        color: '#8BEB75',
        successTitle: 'Helt rett!',
        successSubtitle: 'Godt jobbet, detektiv!',
        successMainText: 'Du fant den ekte nyheten.',
        errorTitle: 'Ikke helt...',
        errorSubtitle: 'Denne nyheten var nok falsk.',
        errorTipText: 'Se på kilden og om innholdet virker troverdig.',
        noteText: 'Ny kunnskap er lagt til i notatblokken!',
        notebookTip: 'En ekte nyhet kommer ofte fra en kjent og troverdig kilde.',
        newsCollection: [
            {
                title: "Stein-dietten fungerer",
                text: "En ny studie viser at småstein kan gi deg superkrefter...",
                source: "The Onion",
                explanation: "Dette er satire fra The Onion",
                real: false
            },
            {
                title: "Laks er sunt",
                text: "Helsedirektoratet bekrefter at fet fisk er bra for hjernen...",
                source: "Supernytt",
                explanation: "Dette er en offisiell anbefaling",
                real: true
            }
        ]
    },
    {
        level: 2,
        description: 'Hvilken nyhet er faktisk sann? (nivå 2)',
        color: '#8BEB75',
        successTitle: 'Bra jobbet!',
        successSubtitle: 'Du avslørte den useriøse artikkelen.',
        successMainText: 'Du blir flinkere til å lese kritisk.',
        errorTitle: 'Ikke helt...',
        errorSubtitle: 'Prøv igjen og tenk på hva som virker usannsynlig.',
        errorTipText: 'Hvis en overskrift virker for utrolig, bør du være ekstra kritisk.',
        noteText: 'Ny kunnskap er lagt til i notatblokken!',
        notebookTip: 'Clickbait-overskrifter prøver ofte å sjokkere eller overdrive.',
        newsCollection: [
            {
                title: "Månen er laget av ost",
                text: "Nye bilder fra NASA bekrefter at kjernen består av Jarlsberg.",
                source: "SpaceNews",
                explanation: "Astronomi fungerer ikke slik.",
                real: false
            },
            {
                title: "Hunder kan lære 100 ord",
                text: "Forskere har funnet ut at Border Collier kan forstå over hundre menneskeord.",
                source: "Vitenskap.no",
                explanation: "Dette er vitenskapelig bevist.",
                real: true
            }
        ]
    },
    {
        level: 3,
        description: 'Ekspert-nivå: Se etter kildekritikk!',
        color: '8BEB75',
        successTitle: 'Supert!',
        successSubtitle: 'Du vurderte nyheten kritisk.',
        successMainText: 'Nå er du enda bedre til å kjenne igjen falske nyheter.',
        errorTitle: 'Ikke helt...',
        errorSubtitle: 'Tenk på kilde, innhold og om påstanden virker realistisk.',
        errorTipText: 'Falske nyheter bruker ofte sterke følelser og lite troverdig informasjon.',
        noteText: 'Ny kunnskap er lagt til i notatblokken!',
        notebookTip: 'Det er smart å sjekke både kilde, overskrift og innhold før du tror på en nyhet.',
        newsCollection: [
            {
                title: "Sjokolade gjør deg usynlig",
                text: "Spiser du nok mørk sjokolade vil lyset bøye seg rundt deg.",
                source: "FakeFacts",
                explanation: "Sjokolade er godt, men gir ikke superkrefter.",
                real: false
            },
            {
                title: "Norge vant Melodi Grand Prix",
                text: "Etter en spennende avstemning stakk Norge av med seieren.",
                source: "NRK",
                explanation: "Dette har skjedd flere ganger i historien.",
                real: true
            }
        ]
    } 
]