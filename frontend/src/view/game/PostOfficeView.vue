<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import MainLayout from '@/view/layouts/MainLayout.vue'
import TaskResultPopup from '@/components/game/TaskResultPopup.vue'
import { gameApi } from '@/api/services.ts'

const router = useRouter()

// temp mock mode
// set this to false when backend works so we can actually use the api
const useMockMode = true

interface AnswerOption {
  text: string
  correct: boolean
  feedbackKey?: string
}

interface EmailTask {
  taskNumber: number
  sender: string
  subject: string
  body: string[]
  question: string
  options: AnswerOption[]
}

const tasks: EmailTask[] = [
  {
    taskNumber: 1,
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
    taskNumber: 2,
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
    taskNumber: 3,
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

const sessionId = ref<string | null>(null)
const currentTaskIndex = ref(0)
const selectedOptionIndex = ref<number | null>(null)
const hasSubmitted = ref(false)
const isSubmitting = ref(false)
const backendExplanation = ref('')
const backendSuccess = ref<boolean | null>(null)
const stopPointCompleted = ref(false)
const errorMessage = ref('')

const task = computed(() => tasks[currentTaskIndex.value])

const selectedOption = computed(() =>
  selectedOptionIndex.value !== null
    ? task.value.options[selectedOptionIndex.value]
    : null
)

const isLastTask = computed(() => currentTaskIndex.value === tasks.length - 1)

const popupTitle = computed(() => {
  if (!hasSubmitted.value) return ''
  return backendSuccess.value ? 'Fantastisk!' : 'Ikke helt riktig'
})

const fallbackFeedbackText = computed(() => {
  if (!selectedOption.value) return ''

  if (selectedOption.value.correct) {
    if (task.value.taskNumber === 2) {
      return 'Bra jobbet! Ikke alle e-poster er falske. Denne ser vanlig og trygg ut, og ber ikke om passord eller hemmelig informasjon.'
    }

    return 'Bra jobbet! Det tryggeste er å stoppe opp og sjekke med en voksen eller kontakte personen på en annen måte først.'
  }

  switch (selectedOption.value.feedbackKey) {
    case 'CLICKED_SUSPICIOUS_LINK':
      return 'Det er ikke trygt å klikke på mistenkelige lenker. Mange prøver å lure deg med premier eller hastverk.'
    case 'REPLIED_WITH_PASSWORD':
      return 'Du skal aldri sende passordet ditt på e-post. Passord er hemmelige og skal ikke deles.'
    case 'SHARED_PERSONAL_INFORMATION':
      return 'Du skal være forsiktig med å dele navn, adresse og annen personlig informasjon.'
    case 'TRUSTED_FAKE_SENDER':
      return 'Bare fordi noen sier at de er en du kjenner, betyr det ikke at det stemmer. Sjekk på en annen måte først.'
    case 'SHARED_SECURITY_CODE':
      return 'Koder du får på mobilen skal aldri deles med andre.'
    case 'TRUSTED_REAL_EMAIL_IS_FAKE':
      return 'Ikke alle e-poster er farlige. Noen er helt vanlige og trygge.'
    default:
      return 'Prøv igjen og tenk over hva som er tryggest å gjøre.'
  }
})

const popupText = computed(() => {
  return backendExplanation.value || fallbackFeedbackText.value
})

const popupSubText = computed(() => {
  if (!hasSubmitted.value) return ''
  return backendSuccess.value
    ? `Du klarte oppgave ${task.value.taskNumber} av ${tasks.length}`
    : 'Vi trenger deg tilbake på saken, detektiv'
})

const popupMainText = computed(() => {
  if (!backendSuccess.value) return ''
  return 'Du avslørte svindelen som en ekte mesterdetektiv!'
})

const popupPrimaryButtonText = computed(() => {
  if (backendSuccess.value) {
    return isLastTask.value ? 'Tilbake til kartet' : 'Neste oppdrag →'
  }

  return 'Prøv på nytt'
})

onMounted(async () => {
  if (useMockMode) {
    sessionId.value = 'mock-session-id'
    return
  }

  try {
    const storedSessionId = sessionStorage.getItem('gameSessionId')

    if (storedSessionId) {
      sessionId.value = storedSessionId
      return
    }

    const res = await gameApi.startSession()
    sessionId.value = res.data.id
    sessionStorage.setItem('gameSessionId', res.data.id)
  } catch (error) {
    console.error('Could not start game session:', error)
    errorMessage.value = 'Kunne ikke starte spillsesjonen.'
  }
})

function selectOption(index: number) {
  if (hasSubmitted.value || isSubmitting.value || stopPointCompleted.value) return
  selectedOptionIndex.value = index
}

async function submitAnswer() {
  if (selectedOptionIndex.value === null || !selectedOption.value || !sessionId.value) return

  isSubmitting.value = true
  errorMessage.value = ''

  try {
    const selected = selectedOption.value

    if (useMockMode) {
      backendSuccess.value = selected.correct
      backendExplanation.value = fallbackFeedbackText.value
      stopPointCompleted.value = selected.correct && isLastTask.value
      hasSubmitted.value = true
      return
    }

    const payload = {
      stopPointIndex: 2,
      taskNumber: task.value.taskNumber,
      correct: selected.correct,
      ...(selected.correct ? {} : { feedbackKey: selected.feedbackKey })
    }

    const res = await gameApi.submitTask(sessionId.value, payload)

    backendSuccess.value = res.data.success
    backendExplanation.value = res.data.explanation
    stopPointCompleted.value = res.data.stopPointCompleted
    hasSubmitted.value = true
  } catch (error) {
    console.error('Failed to submit task:', error)
    errorMessage.value = 'Noe gikk galt da svaret skulle sendes inn.'
  } finally {
    isSubmitting.value = false
  }
}

function resetPopupState() {
  selectedOptionIndex.value = null
  hasSubmitted.value = false
  backendExplanation.value = ''
  backendSuccess.value = null
  errorMessage.value = ''
}

function closeWrongPopupAndRetry() {
  resetPopupState()
}

function goToNextTask() {
  if (!backendSuccess.value || isLastTask.value) return

  currentTaskIndex.value += 1
  resetPopupState()
}

function goToMap() {
  router.push('/pupilGameMap')
}

function handlePrimaryAction() {
  if (backendSuccess.value) {
    if (isLastTask.value) {
      goToMap()
    } else {
      goToNextTask()
    }
  } else {
    closeWrongPopupAndRetry()
  }
}
</script>

<template>
  <MainLayout>
    <div class="post-office-view">
      <div class="header-section">
        <p class="step-label">Steg {{ task.taskNumber }} av {{ tasks.length }}</p>
        <h1>Postkontoret</h1>
        <p class="intro-text">
          Les e-posten nøye og velg hva du ville gjort.
        </p>
      </div>

      <p v-if="errorMessage" class="error-text">
        {{ errorMessage }}
      </p>

      <section class="game-frame">
        <section class="email-card">
          <div class="email-meta">
            <p><span>Fra:</span> {{ task.sender }}</p>
            <p><span>Emne:</span> {{ task.subject }}</p>
          </div>

          <div class="email-body">
            <p v-for="(line, index) in task.body" :key="index">
              {{ line }}
            </p>
          </div>
        </section>

        <section class="question-section">
          <h2>{{ task.question }}</h2>

          <div class="options">
            <button
              v-for="(option, index) in task.options"
              :key="index"
              class="option-button"
              :class="{
                selected: selectedOptionIndex === index,
                disabled: hasSubmitted || isSubmitting || stopPointCompleted
              }"
              :disabled="hasSubmitted || isSubmitting || stopPointCompleted"
              @click="selectOption(index)"
            >
              {{ option.text }}
            </button>
          </div>

          <button
            class="submit-button"
            :disabled="selectedOptionIndex === null || hasSubmitted || isSubmitting || stopPointCompleted"
            @click="submitAnswer"
          >
            {{ isSubmitting ? 'Sender...' : 'Sjekk svar' }}
          </button>
        </section>
      </section>

      <TaskResultPopup
        :visible="hasSubmitted"
        :is-correct="backendSuccess === true"
        :title="popupTitle"
        :subtitle="popupSubText"
        :main-text="popupMainText"
        :tip-text="backendSuccess ? '' : popupText"
        note-text="Ny kunnskap er lagt til i notatblokken din!"
        :primary-button-text="popupPrimaryButtonText"
        :secondary-button-text="backendSuccess && isLastTask ? undefined : 'Tilbake til kartet'"
        @primary="handlePrimaryAction"
        @secondary="goToMap"
      />
    </div>
  </MainLayout>
</template>

<style scoped>
.post-office-view {
  height: 100%;
  display: grid;
  grid-template-rows: auto auto 1fr;
  gap: 12px;
  max-width: 1100px;
  margin: 0 auto;
  padding: 8px 0 12px;
  box-sizing: border-box;
  position: relative;
}

.header-section {
  text-align: center;
}

.step-label {
  margin: 0 0 2px;
  font-size: 0.9rem;
  font-weight: 700;
  color: #8b6f00;
}

h1 {
  margin: 0;
  font-size: 1.8rem;
  line-height: 1.1;
  color: #7a5c00;
}

.intro-text {
  margin: 4px 0 0;
  font-size: 0.95rem;
  color: #5f5f5f;
}

.error-text {
  margin: 0;
  padding: 10px 14px;
  border-radius: 12px;
  background: #fde8e8;
  color: #9b1c1c;
  font-weight: 600;
}

.game-frame {
  min-height: 0;
  display: grid;
  grid-template-columns: 1.1fr 0.9fr;
  gap: 14px;
  align-items: stretch;
}

.email-card {
  background: #ffffff;
  border: 3px solid #e2d7a8;
  border-radius: 18px;
  overflow: hidden;
  display: grid;
  grid-template-rows: auto 1fr;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.08);
}

.email-meta {
  background: #f6f1d8;
  padding: 12px 16px;
  border-bottom: 2px solid #e8dfba;
}

.email-meta p {
  margin: 4px 0;
  font-size: 0.95rem;
  word-break: break-word;
}

.email-meta span {
  font-weight: 700;
  color: #7a5c00;
}

.email-body {
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.email-body p {
  margin: 0;
  font-size: 1rem;
  line-height: 1.4;
  color: #333333;
  word-break: break-word;
}

.question-section {
  background: #fffaf0;
  border: 2px solid #eadfb7;
  border-radius: 18px;
  padding: 16px;
  display: grid;
  grid-template-rows: auto 1fr auto;
  gap: 14px;
}

.question-section h2 {
  margin: 0;
  font-size: 1.15rem;
  line-height: 1.2;
  color: #7a5c00;
}

.options {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.option-button {
  width: 100%;
  padding: 12px 14px;
  border: 2px solid #d8c98f;
  border-radius: 14px;
  background: white;
  text-align: left;
  font-size: 0.98rem;
  line-height: 1.25;
  cursor: pointer;
  transition: 0.15s ease;
}

.option-button:hover:not(:disabled) {
  border-color: #caa400;
  background: #fff8dc;
}

.option-button.selected {
  border-color: #3b82f6;
  background: #eaf2ff;
}

.option-button.disabled {
  cursor: default;
}

.submit-button {
  padding: 12px 18px;
  border: none;
  border-radius: 999px;
  font-size: 1rem;
  font-weight: 700;
  cursor: pointer;
  background: #4caf50;
  color: white;
  justify-self: start;
}

.submit-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

@media (max-width: 900px) {
  .game-frame {
    grid-template-columns: 1fr;
  }
}
</style>