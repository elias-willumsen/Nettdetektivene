<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import TaskResultPopup from '@/components/game/TaskResultPopup.vue'
import GameHeader from '@/components/game/GameHeader.vue'
import { useGameStore } from '@/stores/gameStore'
import { useLevelStore, type EmailContent, type AnswerOption } from '@/stores/levelStore.ts'
import IntroPopup from '@/components/game/IntroNotePopup.vue'
import { useHelpStore } from '@/stores/helpStore'

const router = useRouter()
const levelStore = useLevelStore()
const helpStore = useHelpStore()
const gameStore = useGameStore()

const LOCATION_ID = 1
const STOP_POINT_INDEX = 2
const TOTAL_LEVELS = 3

const showPopup = ref(false)
const showIntroPopup = ref(false)
const isCorrect = ref<boolean | null>(null)
const currentLevelNumber = ref(1)
const currentEmailIndex = ref(0)
const currentExplanation = ref('')
const isSubmitting = ref(false)
const isReplayMode = ref(false)

interface EmailState {
  clickedFields: string[]
  selectedOptionIndex: number | null
  hasSubmitted: boolean
}

const emailStates = ref<EmailState[]>([])

const emails = computed<EmailContent[]>(() => {
  if (levelStore.currentLevel?.taskType === 'EMAIL_DETECTOR') {
    return levelStore.currentLevel.content as EmailContent[]
  }
  return []
})

const currentEmail = computed(() => emails.value[currentEmailIndex.value] ?? null)
const currentState = computed(() => emailStates.value[currentEmailIndex.value] ?? null)
const isLastEmail = computed(() => currentEmailIndex.value === emails.value.length - 1)
const isLastLevel = computed(() => currentLevelNumber.value === TOTAL_LEVELS)

function initEmailStates() {
  emailStates.value = emails.value.map(() => ({
    clickedFields: [],
    selectedOptionIndex: null,
    hasSubmitted: false,
  }))
  currentEmailIndex.value = 0
}

onMounted(async () => {
  await gameStore.loadProgress()

  isReplayMode.value = gameStore.isStopPointCompleted(STOP_POINT_INDEX)
  currentLevelNumber.value = isReplayMode.value
    ? 1
    : gameStore.getCurrentTaskNumber(STOP_POINT_INDEX, 1)

  await levelStore.fetchIntroNote(LOCATION_ID)
  
  if (levelStore.introNote) {
    showIntroPopup.value = true
  
    helpStore.setHelpContent({
      title: levelStore.introNote.title,
      text: levelStore.introNote.text,
      img: levelStore.introNote.img,
      buttonColor: '#DEC85BFF',
      backgroundColor: '#fff8cf',
    })
  }

  await loadCurrentLevel()
})

async function loadCurrentLevel() {
  await levelStore.fetchLevel(LOCATION_ID, currentLevelNumber.value)
  initEmailStates()
}

function clickField(field: string) {
  const state = currentState.value
  if (!state || state.hasSubmitted) return

  if (!state.clickedFields.includes(field)) {
    state.clickedFields.push(field)
  }
}

function isFieldClicked(field: string): boolean {
  return currentState.value?.clickedFields.includes(field) ?? false
}

function isSuspiciousField(field: string): boolean {
  return currentEmail.value?.suspiciousItems?.some((i) => i.field === field) ?? false
}

function getFieldReason(field: string): string {
  return currentEmail.value?.suspiciousItems?.find((i) => i.field === field)?.reason ?? ''
}

function getFieldClass(field: string) {
  const clicked = isFieldClicked(field)
  const submitted = currentState.value?.hasSubmitted ?? false

  return {
    'clickable-field--clicked': clicked,
    'clickable-field--suspicious': clicked && isSuspiciousField(field),
    'clickable-field--ok': clicked && !isSuspiciousField(field),
    'clickable-field--submitted': submitted,
  }
}

function selectOption(index: number) {
  const state = currentState.value
  if (!state || state.hasSubmitted) return

  state.selectedOptionIndex = index
}

function submitAnswer() {
  const state = currentState.value
  const email = currentEmail.value

  if (!state || state.selectedOptionIndex === null || !email) return

  const selected: AnswerOption | undefined = email.options[state.selectedOptionIndex]

  if (selected) {
    isCorrect.value = selected.isCorrect
    state.hasSubmitted = true
    currentExplanation.value = email.explanation
    showPopup.value = true
  }
}

async function completeCurrentLevelInBackend() {
  const taskNumberToSubmit = gameStore.getCurrentTaskNumber(
    STOP_POINT_INDEX,
    currentLevelNumber.value,
  )

  await gameStore.submitTask(STOP_POINT_INDEX, taskNumberToSubmit, true)
}

async function goToNextLevelOrMap() {
  if (!isLastLevel.value) {
    currentLevelNumber.value++
    isCorrect.value = null
    await loadCurrentLevel()
    return
  }

  router.replace('/pupil/game-map')
}

async function handlePrimaryAction() {
  showPopup.value = false

  if (!isCorrect.value) {
    emailStates.value[currentEmailIndex.value] = {
      clickedFields: [],
      selectedOptionIndex: null,
      hasSubmitted: false,
    }

    isCorrect.value = null
    return
  }

  if (!isLastEmail.value) {
    currentEmailIndex.value++
    isCorrect.value = null
    return
  }

  if (isSubmitting.value) return
  isSubmitting.value = true

  try {
    if (isReplayMode.value) {
      await goToNextLevelOrMap()
      return
    }

    await completeCurrentLevelInBackend()

    if (!isLastLevel.value) {
      currentLevelNumber.value = gameStore.getCurrentTaskNumber(
        STOP_POINT_INDEX,
        currentLevelNumber.value + 1,
      )
      isCorrect.value = null
      await loadCurrentLevel()
      return
    }

    router.replace('/pupil/game-map')
  } finally {
    isSubmitting.value = false
  }
}


const handleSecondaryAction = async () => {
  if (isSubmitting.value) return
  isSubmitting.value = true

  try {
    if (!isReplayMode.value) {
      await completeCurrentLevelInBackend()
    }
  } finally {
    isSubmitting.value = false
  }

  router.replace('/pupil/game-map')
}

const closeIntroPopup = () => {
  showIntroPopup.value = false
}

const popupSubtitle = computed(() => {
  if (isCorrect.value) {
    if (isLastEmail.value && isLastLevel.value) {
      return 'Du har sjekket all posten og avslørt svindlerne!'
    }

    if (isLastEmail.value) {
      return `Du fullførte nivå ${currentLevelNumber.value} av ${TOTAL_LEVELS}!`
    }

    return 'Bra jobba! Gå videre til neste e-post.'
  }

  return 'Prøv igjen, se nøye på detaljene i e-posten.'
})

const popupPrimaryText = computed(() => {
  if (!isCorrect.value) return 'Prøv igjen'
  if (isLastEmail.value && isLastLevel.value) return 'Ferdig'
  if (isLastEmail.value) return 'Neste oppgave'
  return `Neste e-post (${currentEmailIndex.value + 2} av ${emails.value.length})`
})
</script>

<template>
  <section class="profile-page postoffice-view">
    <div class="post-office-view" v-if="levelStore.currentLevel && emails.length && currentEmail">
      <GameHeader
        title="Postkontoret"
        :level="currentLevelNumber"
        :total-levels="TOTAL_LEVELS"
        :desc="levelStore.currentLevel.description || 'Vurder e-postene i telefonen.'"
        color="#ffe15c"
      />

      <p v-if="levelStore.error" class="error-text">
        {{ levelStore.error }}
      </p>

      <!-- Email pager dots (only shown when there are multiple emails) -->
      <div class="email-pager" v-if="emails.length > 1">
        <span class="pager-label">E-post {{ currentEmailIndex + 1 }} av {{ emails.length }}</span>
        <div class="pager-dots">
          <span
            v-for="(_, i) in emails"
            :key="i"
            class="pager-dot"
            :class="{
              'pager-dot--active': i === currentEmailIndex,
              'pager-dot--done': emailStates[i]?.hasSubmitted && i !== currentEmailIndex,
            }"
          />
        </div>
      </div>

      <section class="content-grid">
        <!-- Phone display -->
        <section class="phone-wrapper">
          <div class="phone-frame">
            <div class="phone-speaker left"></div>
            <div class="phone-speaker right"></div>
            <div class="phone-camera"></div>
            <div class="phone-notch"></div>

            <div class="phone-screen">
              <div class="email-card">
                <!-- Meta section: sender + subject (each clickable) -->
                <div class="email-meta">
                  <div
                    class="clickable-field"
                    :class="getFieldClass('sender')"
                    @click="clickField('sender')"
                  >
                    <p><span>Fra:</span> {{ currentEmail.sender }}</p>
                    <div v-if="isFieldClicked('sender')" class="field-chip">
                      <span v-if="isSuspiciousField('sender')" class="chip chip--suspicious">
                        ⚠️ {{ getFieldReason('sender') }}
                      </span>
                      <span v-else class="chip chip--ok">✓ Ser greit ut</span>
                    </div>
                  </div>

                  <div
                    class="clickable-field"
                    :class="getFieldClass('title')"
                    @click="clickField('title')"
                  >
                    <p><span>Emne:</span> {{ currentEmail.title }}</p>
                    <div v-if="isFieldClicked('title')" class="field-chip">
                      <span v-if="isSuspiciousField('title')" class="chip chip--suspicious">
                        ⚠️ {{ getFieldReason('title') }}
                      </span>
                      <span v-else class="chip chip--ok">✓ Ser greit ut</span>
                    </div>
                  </div>
                </div>

                <!-- Body section: text + link (each clickable) -->
                <div class="email-body">
                  <div
                    class="clickable-field"
                    :class="getFieldClass('text')"
                    @click="clickField('text')"
                  >
                    <p>{{ currentEmail.text }}</p>
                    <div v-if="isFieldClicked('text')" class="field-chip">
                      <span v-if="isSuspiciousField('text')" class="chip chip--suspicious">
                        ⚠️ {{ getFieldReason('text') }}
                      </span>
                      <span v-else class="chip chip--ok">✓ Ser greit ut</span>
                    </div>
                  </div>

                  <div
                    v-if="currentEmail.link"
                    class="clickable-field"
                    :class="getFieldClass('link')"
                    @click="clickField('link')"
                  >
                    <p class="link-line">{{ currentEmail.link }}</p>
                    <div v-if="isFieldClicked('link')" class="field-chip">
                      <span v-if="isSuspiciousField('link')" class="chip chip--suspicious">
                        ⚠️ {{ getFieldReason('link') }}
                      </span>
                      <span v-else class="chip chip--ok">✓ Ser greit ut</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            <div class="phone-home-indicator"></div>
          </div>
        </section>

        <!-- Question section -->
        <section class="question-section">
          <h2>Hva vil du gjøre?</h2>
          <p class="click-hint">🔍 Trykk på delene av e-posten til venstre for å undersøke dem</p>

          <div class="options">
            <button
              v-for="(option, index) in currentEmail.options"
              :key="index"
              class="option-button"
              :class="{
                selected: currentState?.selectedOptionIndex === index,
                disabled: currentState?.hasSubmitted || levelStore.isLoading,
              }"
              :disabled="currentState?.hasSubmitted || levelStore.isLoading"
              @click="selectOption(index)"
            >
              {{ option.text }}
            </button>
          </div>

          <button
            class="submit-button"
            :disabled="currentState?.selectedOptionIndex === null || currentState?.hasSubmitted || levelStore.isLoading || isSubmitting"
            @click="submitAnswer"
          >
            {{ levelStore.isLoading ? 'Laster...' : 'Sjekk e-post' }}
          </button>
        </section>
      </section>

      <IntroPopup
        :visible="showIntroPopup"
        :title="levelStore.introNote?.title || ''"
        :text="levelStore.introNote?.text || ''"
        :img="levelStore.introNote?.img || ''"
        button-color="#DEC85BFF"
        @start="showIntroPopup = false"
      />

      <TaskResultPopup
        :visible="showPopup"
        :is-correct="isCorrect ?? false"
        :title="isCorrect ? 'Riktig!' : 'Ikke helt...'"
        :subtitle="popupSubtitle"
        :tip-text="!isCorrect ? currentExplanation : ''"
        :primary-button-text="popupPrimaryText"
        :secondary-button-text="isCorrect && isLastEmail && !isLastLevel ? 'Tilbake til kartet' : undefined"
        @primary="handlePrimaryAction"
        @secondary="handleSecondaryAction"
      />
    </div>

    <div v-else-if="levelStore.isLoading" class="loading-container">
      <div class="spinner"></div>
      <p>Henter posten...</p>
    </div>
  </section>
</template>

<style scoped>
.post-office-view {
  max-width: 100vw;
  margin: 0 auto;
  padding: 4px 0 calc(100px + env(safe-area-inset-bottom));
  display: grid;
  gap: 12px;
  box-sizing: border-box;
  font-family: var(--font-family);
}

.profile-page.postoffice-view {
  min-height: 100vh;
  background: var(--color-page-bg);
}

/* Email pager */
.email-pager {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 2px 0;
}

.pager-label {
  font-size: 0.88rem;
  font-weight: 600;
  color: var(--color-text);
  opacity: 0.8;
}

.pager-dots {
  display: flex;
  gap: 8px;
}

.pager-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: var(--color-panel-border, #ccc);
  transition: background 0.2s;
}

.pager-dot--active {
  background: #ffb74d;
  transform: scale(1.2);
}

.pager-dot--done {
  background: #66bb6a;
}

/* Layout */
.content-grid {
  display: grid;
  grid-template-columns: 1.2fr 1fr;
  gap: 2rem;
  max-width: 1100px;
  margin: 0 auto;
  align-items: center;
  justify-items: center;
}

.phone-wrapper {
  display: flex;
  justify-content: center;
}

.phone-frame {
  position: relative;
  width: 100%;
  max-width: 750px;
  background: linear-gradient(
    180deg,
    var(--color-phone-body-start) 0%,
    var(--color-phone-body-end) 100%
  );
  box-shadow: var(--shadow-phone);
  border-radius: 48px;
  padding: clamp(18px, 2.2vh, 24px) 46px;
}

.phone-speaker {
  position: absolute;
  top: 50%;
  width: 10px;
  height: clamp(90px, 10vh, 120px);
  transform: translateY(-50%);
  background: var(--color-phone-detail);
  border-radius: var(--radius-pill);
  box-shadow: inset 0 0 0 3px var(--color-phone-detail-dark);
}

.phone-speaker.left {
  left: 20px;
}
.phone-speaker.right {
  right: 20px;
}

.phone-camera {
  position: absolute;
  right: 20px;
  bottom: clamp(78px, 9vh, 104px);
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: var(--color-phone-camera);
  box-shadow: inset 0 0 0 2px var(--color-phone-detail-dark);
}

.phone-screen {
  background: var(--color-background-page);
  border-radius: 24px;
  overflow: hidden;
  min-height: clamp(300px, 36vh, 420px);
}

.email-card {
  background: var(--color-background-surface);
  min-height: 100%;
}

/* Clickable field base styles */
.email-meta {
  background: var(--color-background-surface-muted);
  border-bottom: var(--border-width-thin) solid var(--color-panel-border);
}

.email-body {
  padding: 8px 0 8px;
  display: flex;
  flex-direction: column;
}

.clickable-field {
  padding: 8px 18px;
  cursor: pointer;
  border-left: 3px solid transparent;
  transition:
    background 0.15s,
    border-color 0.15s;
  position: relative;
}

.clickable-field:not(.clickable-field--submitted):hover {
  background: rgba(255, 183, 77, 0.1);
  border-left-color: rgba(255, 183, 77, 0.6);
}

.clickable-field--suspicious {
  background: rgba(239, 83, 80, 0.07) !important;
  border-left-color: #ef5350 !important;
}

.clickable-field--ok {
  background: rgba(102, 187, 106, 0.07) !important;
  border-left-color: #66bb6a !important;
}

.clickable-field--submitted {
  cursor: default;
}

.clickable-field p {
  margin: 2px 0;
  font-size: 0.9rem;
  color: var(--color-text);
  word-break: break-word;
}

.clickable-field span {
  font-weight: 700;
}

/* Feedback chips */
.field-chip {
  margin-top: 4px;
}

.chip {
  display: inline-block;
  font-size: 0.76rem;
  padding: 2px 9px;
  border-radius: 12px;
  font-weight: 600;
  line-height: 1.4;
}

.chip--suspicious {
  background: #ffebee;
  color: #c62828;
}

.chip--ok {
  background: #e8f5e9;
  color: #2e7d32;
}

.link-line {
  color: var(--color-link);
  text-decoration: underline;
}

/* Question section */
.question-section {
  width: min(100%, 520px);
  background: var(--color-background-panel);
  border: var(--border-width-normal) solid var(--color-panel-border);
  border-radius: var(--radius-lg);
  padding: 16px 16px 18px;
  box-sizing: border-box;
}

.question-section h2 {
  margin: 0 0 6px;
  font-size: 1.2rem;
  color: var(--color-text-muted);
}

.click-hint {
  font-size: 0.82rem;
  color: var(--color-text);
  opacity: 0.65;
  margin: 0 0 14px;
}

.options {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.option-button {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 16px;
  background: var(--color-background-option);
  border: var(--border-width-normal) solid var(--color-option-border);
  color: var(--color-text-muted);
  transition: var(--transition-fast);
  border-radius: var(--radius-md);
  text-align: left;
  font-size: 0.95rem;
  cursor: pointer;
}

.option-button:hover:not(:disabled) {
  background: var(--color-background-option-hover);
  border-color: var(--color-option-border-hover);
}

.option-button.selected {
  border-color: var(--color-option-border-selected);
  background: var(--color-background-option-selected);
}

.submit-button {
  width: 100%;
  margin-top: 14px;
  padding: 11px 20px;
  border: none;
  font-size: 0.95rem;
  font-weight: 700;
  cursor: pointer;
  background: var(--color-submit);
  color: var(--color-white);
  border-radius: var(--radius-pill);
  transition: var(--transition-fast);
}

.submit-button:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

@media (max-width: 1100px) and (min-width: 821px) {
  .content-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  .phone-frame {
    width: min(620px, 95%);
    aspect-ratio: 16 / 9;
    padding: 20px 40px;
    justify-content: center;
  }
  .phone-screen {
    height: 100%;
    min-height: 0;
  }
  .question-section {
    max-width: 700px;
    margin: 0 auto;
  }
}

@media (max-width: 820px) {
  .content-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  .phone-frame {
    width: min(340px, 100%);
    aspect-ratio: 9 / 18.5;
    padding: 16px 12px 18px;
    display: flex;
    flex-direction: column;
    justify-content: center;
  }
  .phone-screen {
    width: 100%;
    height: 100%;
    min-height: 0;
    border-radius: 30px;
  }
  .phone-speaker,
  .phone-camera {
    display: none;
  }
  .phone-notch {
    display: block;
    position: absolute;
    top: 8px;
    left: 50%;
    transform: translateX(-50%);
    width: 110px;
    height: 18px;
    background: #333;
    border-bottom-left-radius: 14px;
    border-bottom-right-radius: 14px;
  }
  .phone-home-indicator {
    display: block;
    position: absolute;
    bottom: 8px;
    left: 50%;
    transform: translateX(-50%);
    width: 110px;
    height: 5px;
    background: #ccc;
    border-radius: 10px;
  }
  .question-section {
    max-width: 520px;
    margin: 0 auto;
  }
}
</style>
