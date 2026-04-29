<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import GameHeader from '@/components/game/GameHeader.vue'
import TaskResultPopup from '@/components/game/TaskResultPopup.vue'
import {
  useLevelStore,
  type FinalBossContent,
  type AnswerOption,
} from '@/stores/levelStore.ts'
import { useGameStore } from '@/stores/gameStore'

const router = useRouter()
const levelStore = useLevelStore()
const gameStore = useGameStore()

const LOCATION_ID = 3
const STOP_POINT_INDEX = 3
const TOTAL_LEVELS = 5

const showPopup = ref(false)
const showIntroPopup = ref(false)
const isCorrect = ref<boolean | null>(null)
const selectedOptionIndex = ref<number | null>(null)
const currentLevelNumber = ref(1)
const isSubmitting = ref(false)

const bossContent = computed(() => {
  if (levelStore.currentLevel?.taskType === 'FINAL_BOSS') {
    return levelStore.currentLevel.content as FinalBossContent
  }
  return null
})

const levelOptions = computed(() => {
  return (levelStore.currentLevel?.options as AnswerOption[]) || []
})

const bossProgressPercent = computed(() => {
  return ((currentLevelNumber.value - 1) / TOTAL_LEVELS) * 100
})

onMounted(async () => {
  await gameStore.loadProgress()
  currentLevelNumber.value = gameStore.getCurrentTaskNumber(STOP_POINT_INDEX, 1)

  await levelStore.fetchIntroNote(LOCATION_ID)

  if (levelStore.introNote) {
    showIntroPopup.value = true
  }

  await loadCurrentLevel()
})

async function loadCurrentLevel() {
  await levelStore.fetchLevel(LOCATION_ID, currentLevelNumber.value)
}

function closeIntroPopup() {
  showIntroPopup.value = false
}

function selectOption(index: number) {
  if (showPopup.value || levelStore.isLoading) return
  selectedOptionIndex.value = index
}

function submitAnswer() {
  if (selectedOptionIndex.value === null || !levelOptions.value.length) return

  const selected = levelOptions.value[selectedOptionIndex.value]
  if (!selected) return

  isCorrect.value = selected.isCorrect
  showPopup.value = true
}

function resetPopupState() {
  selectedOptionIndex.value = null
  showPopup.value = false
  isCorrect.value = null
}

async function handlePrimaryAction() {
  if (!isCorrect.value) {
    resetPopupState()
    return
  }

  if (isSubmitting.value) return
  isSubmitting.value = true

  try {
    const taskNumberToSubmit = gameStore.getCurrentTaskNumber(
      STOP_POINT_INDEX,
      currentLevelNumber.value,
    )

    await gameStore.submitTask(STOP_POINT_INDEX, taskNumberToSubmit, true)

    if (currentLevelNumber.value < TOTAL_LEVELS) {
      currentLevelNumber.value = gameStore.getCurrentTaskNumber(
        STOP_POINT_INDEX,
        currentLevelNumber.value,
      )

      resetPopupState()
      await loadCurrentLevel()
    } else {
      router.push('/pupil/temp-game-map')
    }
  } finally {
    isSubmitting.value = false
  }
}

function goToMap() {
  router.push('/pupil/temp-game-map')
}

const popupTitle = computed(() => {
  if (isCorrect.value) {
    return currentLevelNumber.value === TOTAL_LEVELS
      ? 'Du beseiret Datatyven!'
      : 'Bra jobbet!'
  }
  return 'Ikke helt...'
})

const popupSubtitle = computed(() => {
  if (isCorrect.value) {
    return currentLevelNumber.value === TOTAL_LEVELS
      ? 'Du klarte final boss og stoppet Datatyven.'
      : `Du fullførte oppgave ${currentLevelNumber.value} av ${TOTAL_LEVELS}.`
  }
  return 'Final boss krever at du bruker alt du har lært.'
})

const popupMainText = computed(() => {
  if (!isCorrect.value) return ''
  return currentLevelNumber.value === TOTAL_LEVELS
    ? 'Du brukte kunnskap fra tidligere stoppesteder og vant den avgjørende kampen.'
    : 'Du er ett steg nærmere seier.'
})

const popupPrimaryButtonText = computed(() => {
  if (isCorrect.value) {
    return currentLevelNumber.value < TOTAL_LEVELS ? 'Neste oppgave' : 'Til kartet'
  }
  return 'Prøv på nytt'
})
</script>

<template>
  <section class="profile-page data-center-view">
    <div class="data-center-page" v-if="levelStore.currentLevel && bossContent">
      <GameHeader
        title="Datasentret"
        :level="currentLevelNumber"
        :totalLevels="TOTAL_LEVELS"
        color="#7A1FA2"
        :desc="levelStore.currentLevel.description || 'Bruk alt du har lært for å stoppe Datatyven.'"
        :textColor="'white'"
      />

      <p v-if="levelStore.error" class="error-text">
        {{ levelStore.error }}
      </p>

      <section class="boss-status-card">
        <div class="boss-status-header">
          <h2>Final boss: Datatyven</h2>
          <span>Oppgave {{ currentLevelNumber }} av {{ TOTAL_LEVELS }}</span>
        </div>

        <div class="boss-health-row">
            <span>Datatyvens styrke</span>
            <span>{{ TOTAL_LEVELS - currentLevelNumber + 1 }} / {{ TOTAL_LEVELS }}</span>
        </div>

        <p class="boss-status-text">
          {{ bossContent.bossProgressText }}
        </p>

        <div class="boss-bar">
          <div
            class="boss-bar-fill"
            :style="{ width: bossProgressPercent + '%' }"
          ></div>
        </div>
      </section>

      <section class="scenario-card">
        <div class="scenario-badge">⚠️ Final boss</div>
        <h2>{{ bossContent.scenarioTitle }}</h2>
        <p>{{ bossContent.scenarioText }}</p>
      </section>

      <section class="options-card">
        <h3>Hva gjør du?</h3>

        <div class="options-list">
          <button
            v-for="(option, index) in levelOptions"
            :key="index"
            class="option-button"
            :class="{ selected: selectedOptionIndex === index }"
            :disabled="showPopup || levelStore.isLoading"
            @click="selectOption(index)"
          >
            {{ option.text }}
          </button>
        </div>

        <button
          class="submit-button"
          :disabled="selectedOptionIndex === null || showPopup || levelStore.isLoading || isSubmitting"
          @click="submitAnswer"
        >
          {{ levelStore.isLoading ? 'Laster...' : 'Sjekk svar' }}
        </button>
      </section>

      <div v-if="showIntroPopup && levelStore.introNote" class="intro-popup-overlay">
        <div class="intro-popup-card">
          <h2 class="intro-popup-title">{{ levelStore.introNote.title }}</h2>
          <p class="intro-popup-text">
            {{ levelStore.introNote.text }}
          </p>

          <button class="intro-popup-button" @click="closeIntroPopup">
            Start final boss
          </button>
        </div>
      </div>

      <TaskResultPopup
        :visible="showPopup"
        :is-correct="isCorrect ?? false"
        :title="popupTitle"
        :subtitle="popupSubtitle"
        :main-text="popupMainText"
        :tip-text="!isCorrect ? levelStore.currentLevel?.explanation : ''"
        :note-text="isCorrect && currentLevelNumber === TOTAL_LEVELS
          ? 'Du har fullført final boss og fått en spesiell belønning!'
          : 'Ny kunnskap er lagt til i notatblokken!'"
        :primary-button-text="popupPrimaryButtonText"
        :secondary-button-text="isCorrect && currentLevelNumber === TOTAL_LEVELS ? undefined : 'Tilbake til kartet'"
        @primary="handlePrimaryAction"
        @secondary="goToMap"
      />
    </div>

    <div v-else-if="levelStore.isLoading" class="loading-container">
      <div class="spinner"></div>
      <p>Laster final boss...</p>
    </div>
  </section>
</template>

<style scoped>
.profile-page.data-center-view {
  min-height: 100vh;
  background:
    radial-gradient(circle at top center, rgba(137, 55, 180, 0.18), transparent 28%),
    radial-gradient(circle at bottom left, rgba(255, 209, 102, 0.12), transparent 20%),
    linear-gradient(180deg, #f7f1fc 0%, #efe5f8 55%, #eadcf5 100%);
}

:deep(.mission-alert) {
  display: none;
}
:deep(.progress-container) {
  display: none;
}
:deep(.game-header) {
  margin-bottom: 0;
}

.data-center-page {
  max-width: 1100px;
  margin: 0 auto;
  padding: 10px 16px 150px;
  display: grid;
  gap: 18px;
  box-sizing: border-box;
}

.boss-status-card {
  background: linear-gradient(135deg, #2d0b45, #4a166d);
  color: white;
  border-radius: 22px;
  padding: 20px;
  box-shadow: 0 10px 24px rgba(0, 0, 0, 0.18);
}

.boss-status-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-bottom: 10px;
}

.boss-status-header h2 {
  margin: 0;
  font-size: 1.5rem;
}

.boss-health-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  font-size: 0.95rem;
  font-weight: 700;
  opacity: 0.95;
}

.boss-status-text {
  margin: 0 0 14px;
  line-height: 1.5;
}

.boss-bar {
  width: 100%;
  height: 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.18);
  overflow: hidden;
}

.boss-bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #ff6b6b, #ffd166);
  border-radius: 999px;
  transition: width 0.25s ease;
}

.scenario-card {
  position: relative;
  background: white;
  border: 3px solid #d4b1ea;
  border-radius: 22px;
  padding: 24px;
  box-shadow: 0 10px 24px rgba(74, 22, 109, 0.10);
  overflow: hidden;
}

.scenario-card::before {
  content: '';
  position: absolute;
  inset: 0 0 auto 0;
  height: 8px;
  background: linear-gradient(90deg, #7a1fa2, #c95fff);
}

.scenario-card h2 {
  margin: 6px 0 12px;
  font-size: 2rem;
  color: #321042;
}

.scenario-card p {
  margin: 0;
  line-height: 1.75;
  font-size: 1.08rem;
  color: #43334d;
}

.scenario-badge {
  display: inline-block;
  background: #f3e2ff;
  color: #6b1f91;
  font-weight: 700;
  border-radius: 999px;
  padding: 8px 14px;
  margin-bottom: 14px;
}

.scenario-card h2 {
  margin: 0 0 12px;
  font-size: 1.6rem;
}

.scenario-card p {
  margin: 0;
  line-height: 1.6;
}

.options-card {
  background: white;
  border: 2px solid #ead7f6;
  border-radius: 22px;
  padding: 22px;
  box-shadow: 0 8px 18px rgba(0, 0, 0, 0.06);
}

.options-card h3 {
  margin: 0 0 16px;
  font-size: 1.2rem;
}

.options-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.option-button {
  width: 100%;
  padding: 16px 18px;
  border: 2px solid #d9c0ea;
  background: #faf5ff;
  border-radius: 18px;
  text-align: left;
  font-size: 1rem;
  line-height: 1.5;
  cursor: pointer;
  transition: all 0.22s ease;
  box-shadow: 0 4px 10px rgba(122, 31, 162, 0.04);
}

.option-button:hover:not(:disabled) {
  background: #f4e9ff;
  border-color: #c397e1;
  transform: translateY(-2px);
  box-shadow: 0 10px 18px rgba(122, 31, 162, 0.10);
}

.option-button.selected {
  background: linear-gradient(135deg, #7a1fa2, #9c27b0);
  color: white;
  border-color: #7a1fa2;
  font-weight: 700;
  box-shadow: 0 12px 22px rgba(122, 31, 162, 0.20);
}

.submit-button {
  margin-top: 18px;
  padding: 13px 24px;
  border: none;
  border-radius: 16px;
  background: #7a1fa2;
  color: white;
  font-weight: 700;
  cursor: pointer;
  font-size: 1rem;
}

.submit-button:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

.error-text {
  margin: 0;
  padding: 12px 14px;
  border-radius: 14px;
  background: #ffd8c2;
  color: #8b2e00;
  font-weight: 600;
}

.loading-container {
  min-height: 60vh;
  display: grid;
  place-items: center;
  gap: 12px;
}

.spinner {
  width: 44px;
  height: 44px;
  border: 5px solid #e6d7f4;
  border-top-color: #7a1fa2;
  border-radius: 50%;
  animation: spin 0.9s linear infinite;
}

.intro-popup-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9998;
  padding: 20px;
  box-sizing: border-box;
}

.intro-popup-card {
  background: white;
  border: 4px solid #7a1fa2;
  border-radius: 26px;
  padding: 30px 24px;
  width: min(760px, 100%);
  text-align: center;
  box-shadow: 0 14px 35px rgba(0, 0, 0, 0.2);
}

.intro-popup-title {
  margin: 0 0 16px;
  font-size: 2rem;
}

.intro-popup-text {
  margin: 0 0 24px;
  line-height: 1.7;
  font-size: 1.05rem;
  white-space: per-line;
}

.intro-popup-button {
  background: #7a1fa2;
  color: white;
  border: none;
  border-radius: 16px;
  padding: 13px 24px;
  font-weight: 700;
  cursor: pointer;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

@media (max-width: 750px) {
  .boss-status-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .data-center-page {
    padding: 10px 12px 130px;
  }
}
</style>