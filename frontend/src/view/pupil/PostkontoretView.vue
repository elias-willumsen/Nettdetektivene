<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import MainLayout from '@/view/layouts/MainLayout.vue'
import { gameApi } from '@/api/services'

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

const task = ref<EmailTask>({
  taskNumber: 1,
  sender: 'no-reply@vipps-betaling.co',
  subject: 'VIKTIG: Kontoen din blir sperret!',
  body: [
    'Hei!',
    'Vi har oppdaget mistenkelig aktivitet på kontoen din.',
    'Klikk på lenken under for å bekrefte kontoen din innen 24 timer.',
    'http://vipps-sikker.xyz/bekreft',
    'Hilsen Vips Sikkerhetsteam'
  ],
  question: 'Hva bør du gjøre?',
  options: [
    {
      text: 'Klikke på lenken med en gang',
      correct: false,
      feedbackKey: 'CLICKED_SUSPICIOUS_LINK'
    },
    {
      text: 'Slette e-posten og spørre en voksen',
      correct: true
    },
    {
      text: 'Svare på e-posten med passordet mitt',
      correct: false,
      feedbackKey: 'REPLIED_WITH_PASSWORD'
    }
  ]
})

const sessionId = ref<string | null>(null)
const selectedOptionIndex = ref<number | null>(null)
const hasSubmitted = ref(false)
const isSubmitting = ref(false)
const backendExplanation = ref('')
const backendSuccess = ref<boolean | null>(null)
const stopPointCompleted = ref(false)
const errorMessage = ref('')

const selectedOption = computed(() =>
  selectedOptionIndex.value !== null
    ? task.value.options[selectedOptionIndex.value]
    : null
)

const feedbackTitle = computed(() => {
  if (!hasSubmitted.value) return ''
  return backendSuccess.value ? 'Riktig!' : 'Ikke helt riktig'
})

const fallbackFeedbackText = computed(() => {
  if (!selectedOption.value) return ''

  if (selectedOption.value.correct) {
    return 'Bra jobbet! Denne e-posten ser mistenkelig ut, og det er smart å spørre en voksen i stedet for å klikke på lenker.'
  }

  switch (selectedOption.value.feedbackKey) {
    case 'CLICKED_SUSPICIOUS_LINK':
      return 'Det er ikke trygt å klikke på mistenkelige lenker. Sjekk alltid avsender og spør en voksen hvis du er usikker.'
    case 'REPLIED_WITH_PASSWORD':
      return 'Du skal aldri sende passordet ditt på e-post. Passord er hemmelige og skal ikke deles med andre.'
    default:
      return 'Prøv igjen og tenk over hva som er tryggest å gjøre.'
  }
})

const feedbackText = computed(() => {
  return backendExplanation.value || fallbackFeedbackText.value
})

onMounted(async () => {
  // we just pretend in mock mode that we already have a valid session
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
  if (hasSubmitted.value || isSubmitting.value) return
  selectedOptionIndex.value = index
}

async function submitAnswer() {
  if (selectedOptionIndex.value === null || !selectedOption.value || !sessionId.value) return

  isSubmitting.value = true
  errorMessage.value = ''

  try {
    const selected = selectedOption.value

    // mock mode: no real api call, just use local logic
    if (useMockMode) {
      backendSuccess.value = selected.correct
      backendExplanation.value = fallbackFeedbackText.value
      stopPointCompleted.value = false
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

function tryAgain() {
  selectedOptionIndex.value = null
  hasSubmitted.value = false
  backendExplanation.value = ''
  backendSuccess.value = null
  errorMessage.value = ''
}
</script>

<template>
  <MainLayout>
    <div class="post-office-view">
      <div class="header-section">
        <p class="step-label">Steg {{ task.taskNumber }} av 3</p>
        <h1>Postkontoret</h1>
        <p class="intro-text">
          Les e-posten nøye og velg hva du ville gjort.
        </p>
      </div>

      <p v-if="errorMessage" class="error-text">
        {{ errorMessage }}
      </p>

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
              disabled: hasSubmitted || isSubmitting
            }"
            :disabled="hasSubmitted || isSubmitting"
            @click="selectOption(index)"
          >
            {{ option.text }}
          </button>
        </div>

        <button
          class="submit-button"
          :disabled="selectedOptionIndex === null || hasSubmitted || isSubmitting"
          @click="submitAnswer"
        >
          {{ isSubmitting ? 'Sender...' : 'Sjekk svar' }}
        </button>
      </section>

      <section v-if="hasSubmitted" class="feedback-box">
        <h3>{{ feedbackTitle }}</h3>
        <p>{{ feedbackText }}</p>

        <p v-if="stopPointCompleted" class="completed-text">
          Du har fullført Postkontoret!
        </p>

        <button
          v-if="backendSuccess === false"
          class="retry-button"
          @click="tryAgain"
        >
          Prøv igjen
        </button>
      </section>
    </div>
  </MainLayout>
</template>

<style scoped>
.post-office-view {
  max-width: 900px;
  margin: 0 auto;
  padding: 12px 0 24px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.header-section {
  text-align: center;
}

.step-label {
  margin: 0 0 6px;
  font-size: 0.95rem;
  font-weight: 700;
  color: #8b6f00;
}

h1 {
  margin: 0;
  font-size: 2rem;
  color: #7a5c00;
}

.intro-text {
  margin: 8px 0 0;
  font-size: 1rem;
  color: #5f5f5f;
}

.error-text {
  margin: 0;
  padding: 12px 16px;
  border-radius: 12px;
  background: #fde8e8;
  color: #9b1c1c;
  font-weight: 600;
}

.email-card {
  background: #ffffff;
  border: 3px solid #e2d7a8;
  border-radius: 18px;
  overflow: hidden;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.08);
}

.email-meta {
  background: #f6f1d8;
  padding: 16px 20px;
  border-bottom: 2px solid #e8dfba;
}

.email-meta p {
  margin: 6px 0;
  word-break: break-word;
}

.email-meta span {
  font-weight: 700;
  color: #7a5c00;
}

.email-body {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.email-body p {
  margin: 0;
  line-height: 1.5;
  color: #333333;
}

.question-section {
  background: #fffaf0;
  border: 2px solid #eadfb7;
  border-radius: 18px;
  padding: 20px;
}

.question-section h2 {
  margin: 0 0 16px;
  font-size: 1.2rem;
  color: #7a5c00;
}

.options {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.option-button {
  width: 100%;
  padding: 14px 16px;
  border: 2px solid #d8c98f;
  border-radius: 14px;
  background: white;
  text-align: left;
  font-size: 1rem;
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

.submit-button,
.retry-button {
  margin-top: 16px;
  padding: 12px 18px;
  border: none;
  border-radius: 999px;
  font-size: 1rem;
  font-weight: 700;
  cursor: pointer;
}

.submit-button {
  background: #4caf50;
  color: white;
}

.submit-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.retry-button {
  background: #f0c419;
  color: #333;
}

.feedback-box {
  background: #ffffff;
  border: 2px solid #dedede;
  border-radius: 18px;
  padding: 18px 20px;
}

.feedback-box h3 {
  margin: 0 0 8px;
  color: #7a5c00;
}

.feedback-box p {
  margin: 0;
  line-height: 1.5;
}

.completed-text {
  margin-top: 12px !important;
  font-weight: 700;
  color: #2e7d32;
}

@media (max-width: 768px) {
  .post-office-view {
    padding: 8px 0 20px;
  }

  h1 {
    font-size: 1.6rem;
  }

  .question-section,
  .email-body,
  .email-meta {
    padding: 16px;
  }
}
</style>