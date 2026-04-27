<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import MainLayout from '@/layouts/PupilLayoutPage.vue'
import TaskResultPopup from '@/components/game/TaskResultPopup.vue'
import GameHeader from '@/components/game/GameHeader.vue'
import { usePostOfficeStore } from '@/stores/postOfficeStore'

const router = useRouter()
const postOfficeStore = usePostOfficeStore()
const currentLevel = ref(1)
const totalLevels = 3

const showPopup = ref(false)
const showIntroPopup = ref(false)
const isCorrect = ref(false)
const selectedOptionIndex = ref<number | null>(null)
const task = computed(() => postOfficeStore.currentTask)

const selectedOption = computed(() =>
  selectedOptionIndex.value !== null && task.value
    ? task.value.options[selectedOptionIndex.value]
    : null
)

onMounted(async () => {
  await postOfficeStore.fetchIntroNote()
  await postOfficeStore.fetchTask(currentLevel.value)
  showIntroPopup.value = true
})

function closeIntroPopup() {
  showIntroPopup.value = false
}

const fallbackFeedbackText = computed(() => {
  const currentTask = task.value
  const option = selectedOption.value
  if (!option || !currentTask) return ''

  if (selectedOption.value.correct) {
    if (task.value?.level === 2) {
      return 'Bra jobbet! Ikke alle e-poster er falske. Denne ser vanlig og trygg ut, og ber ikke om passord eller hemmelig informasjon.'
    }
    return 'Bra jobbet! Det tryggeste er å stoppe opp og sjekke med en voksen eller kontakte personen på en annen måte først.'
  }

  switch (option.feedbackKey) {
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

const popupTitle = computed(() => {
  if (!showPopup.value || !task.value) return ''
  return isCorrect.value ? task.value.successTitle : task.value.errorTitle
})

const popupSubText = computed(() => {
  if (!showPopup.value || !task.value) return ''
  return isCorrect.value
    ? task.value.successSubtitle : task.value.errorSubtitle
})

const popupMainText = computed(() => {
  if (!task.value || !isCorrect.value) return ''
  return task.value.successMainText
})

const popupPrimaryButtonText = computed(() => {
  if (!task.value) return '' 
    return isCorrect.value ? currentLevel.value < totalLevels ? 'Neste oppdrag' : 'Til kartet'
  : 'Prøv på nytt'
})

function selectOption(index: number) {
  if (showPopup.value) return
  selectedOptionIndex.value = index
}

function submitAnswer() {
  if (selectedOptionIndex.value === null || !selectedOption.value) return
  isCorrect.value = selectedOption.value.correct
  showPopup.value = true
}

function resetPopupState() {
  selectedOptionIndex.value = null
  showPopup.value = false
  isCorrect.value = false
}

async function goToNextTask() {
  if (currentLevel.value < totalLevels) {
    currentLevel.value += 1
    resetPopupState()
    await postOfficeStore.fetchTask(currentLevel.value)
  } else {
    goToMap()
  } 
}

function goToMap() {
  router.push('/pupil/temp-game-map');
}

function handlePrimaryAction() {
  if (isCorrect.value) {
    goToNextTask()
  } else {
    resetPopupState()
  } 
}
</script>

<template>
  <section class="profile-page postoffice-view">
    <div class="post-office-view" v-if="task">
      <GameHeader
          title="Postkontoret"
          :level="task.level"
          :total-levels="totalLevels"
          :desc="task.description"
          color="var(--color-background-option)"
          variant="post-office"
      />

      <p v-if="postOfficeStore.error" class="error-text">
        {{ postOfficeStore.error }}
      </p>

      <section class="content-grid">
        <section class="phone-wrapper">
          <div class="phone-frame">
            <div class="phone-speaker left"></div>
            <div class="phone-speaker right"></div>
            <div class="phone-camera"></div>
            <div class="phone-notch"></div>
            <div class="phone-home-indicator"></div>

            <div class="phone-screen">
              <div class="email-card">
                <div class="email-meta">
                  <p><span>Fra:</span> {{ task.sender }}</p>
                  <p><span>Emne:</span> {{ task.subject }}</p>
                </div>

                <div class="email-body">
                  <p
                      v-for="(line, index) in task.body"
                      :key="index"
                      :class="{ 'link-line': line.startsWith('http') || line.startsWith('www') }"
                  >
                    {{ line }}
                  </p>
                </div>
              </div>
            </div>
          </div>
        </section>

        <section class="question-section">
          <h2>{{ task.question }}</h2>

          <div class="options">
            <button
              v-for="(option, index) in task.options"
              :key="index"
              class="option-button"
              :class="{ selected: selectedOptionIndex === index }"
              :disabled="showPopup"
              @click="selectOption(index)"
            >
              <span>{{ option.text }}</span>
            </button>
          </div>

          <button
            class="submit-button"
            :disabled="selectedOptionIndex === null || showPopup"
            @click="submitAnswer"
          >
            Sjekk svar
          </button>
        </section>
      </section>

      <div v-if="showIntroPopup && postOfficeStore.introNote" class="intro-popup-overlay">
        <div class="intro-popup-card">
          <h2 class="intro-popup-title">{{ postOfficeStore.introNote.title }}</h2>
          <p class="intro-popup-text">
            {{ postOfficeStore.introNote.text }}
          </p>

          <button class="intro-popup-button" @click="closeIntroPopup">
            Start oppdrag
          </button>
        </div>
      </div>
      
      <TaskResultPopup
        :visible="showPopup"
        :is-correct="isCorrect"
        :title="popupTitle"
        :subtitle="popupSubText"
        :main-text="popupMainText"
        :tip-text="isCorrect ? '' : fallbackFeedbackText"
        :note-text="task.noteText"
        :primary-button-text="popupPrimaryButtonText"
        :secondary-button-text="isCorrect && currentLevel === totalLevels ? undefined : 'Tilbake til kartet'"
        @primary="handlePrimaryAction"
        @secondary="goToMap"
      />
    </div>
  </section>
</template>

<style scoped>
.post-office-view {
  max-width: 1120px;
  margin: 0 auto;
  padding: 4px 0 8px;
  display: grid;
  gap: 12px;
  box-sizing: border-box;
  font-family: var(--font-family);
}

.profile-page.postoffice-view {
  min-height: 100%;
  background: var(--color-page-bg);
}

.content-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.5fr) minmax(300px, 0.85fr);
  gap: var(--space-lg, 1rem);
  align-items: center;
}

.phone-wrapper {
  display: flex;
  justify-content: center;
}

.phone-frame {
  position: relative;
  width: min(680px, 100%);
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

.email-meta {
  background: var(--color-background-surface-muted);
  padding: 12px 18px;
  border-bottom: var(--border-width-thin) solid var(--color-panel-border);
}

.email-meta p {
  margin: 2px 0;
  font-size: 0.9rem;
  color: var(--color-text);
  word-break: break-word;
}

.email-meta span {
  font-weight: 700;
}

.email-body {
  padding: 16px 18px 18px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.email-body p {
  margin: 0;
  font-size: 0.94rem;
  line-height: 1.35;
  color: var(--color-text);
  word-break: break-word;
}

.link-line {
  color: var(--color-link);
  text-decoration: underline;
}

.question-section {
  width: 100%;
  background: var(--color-background-panel);
  border: var(--border-width-normal) solid var(--color-panel-border);
  border-radius: var(--radius-lg);
  padding: 16px 16px 18px;
  box-sizing: border-box;
}

.question-section h2 {
  margin: 0 0 14px;
  font-size: 1.2rem;
  color: var(--color-text-heading);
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
  color: var(--color-text-heading);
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

.phone-notch,
.phone-home-indicator {
  display: none;
}

.intro-popup-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.35);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9998;
  padding: 20px;
  box-sizing: border-box;
}

.intro-popup-card {
  background: white;
  border: 4px solid #837f04;
  border-radius: 24px;
  padding: 28px 24px;
  width: min(700px, 100%);
  text-align: center;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
}

.intro-popup-title {
  margin: 0 0 16px;
  font-size: 2rem;
}

.intro-popup-text {
  margin: 0 0 24px;
  font-size: 1.1rem;
  line-height: 1.6;
}

.intro-popup-button {
  background: #c4ae0e;
  border: 2px solid #7e7009;
  color: white;
  border-radius: 14px;
  padding: 12px 24px;
  font-weight: 600;
  cursor: pointer;
}

/* Tablet: stacked, but still landscape */
@media (max-width: 1100px) and (min-width: 881px) {
  .content-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }

  .phone-frame {
    width: min(620px, 95%);
    aspect-ratio: 16 / 9;
    padding: 20px 40px;
    border-radius: 40px;
  }

  .phone-screen {
    height: 100%;
    min-height: 0;
    font-size: clamp(1rem, 1.2vw, 1.1rem);
  }

  .question-section {
    max-width: 700px;
    margin: 0 auto;
  }
}

/* Mobile: stacked + portrait */
@media (max-width: 880px) {
  .content-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }

  .phone-wrapper {
    justify-content: center;
  }

  .phone-frame {
    width: min(340px, 100%);
    aspect-ratio: 9 / 18.5;
    padding: 16px 12px 18px;
    border-radius: 38px;
    background: linear-gradient(
      180deg,
      var(--color-phone-body-mobile-start) 0%,
      var(--color-phone-body-mobile-end) 100%
    );
    box-shadow: var(--shadow-phone-mobile);
    display: flex;
    align-items: stretch;
  }

  .phone-screen {
    width: 100%;
    height: 100%;
    min-height: 0;
    border-radius: 30px;
    overflow: hidden;
    font-size: clamp(1.05rem, 1.8vh, 1.25rem);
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
    background: var(--color-phone-notch);
    border-bottom-left-radius: 14px;
    border-bottom-right-radius: 14px;
    z-index: 2;
  }

  .phone-home-indicator {
    display: block;
    position: absolute;
    bottom: 8px;
    left: 50%;
    transform: translateX(-50%);
    width: 110px;
    height: 5px;
    border-radius: var(--radius-pill);
    background: var(--color-phone-home-indicator);
  }

  .email-meta {
    padding: 12px 16px;
  }

  .email-meta p {
    margin-top: 14px;
    font-size: 0.95em;
  }

  .email-body {
    padding: clamp(14px, 2vh, 22px);
    gap: clamp(8px, 1.2vh, 14px);
  }

  .email-body p {
    font-size: 1.05em;
    line-height: 1.5;
  }

  .question-section {
    max-width: 520px;
    margin: 0 auto;
  }
}

@media (max-width: 600px) {
  .phone-frame {
    width: min(300px, 100%);
    aspect-ratio: 9 / 18.5;
    padding: 14px 10px 16px;
    border-radius: 30px;
  }

  .phone-screen {
    height: 100%;
    min-height: 0;
    border-radius: 24px;
  }

  .question-section {
    padding: 14px;
  }

  .option-button {
    padding: 14px 14px;
    font-size: 0.95rem;
  }
}
</style>