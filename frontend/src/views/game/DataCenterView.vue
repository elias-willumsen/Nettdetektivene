<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useLevelStore } from '@/stores/levelStore.ts'
import { useGameStore } from '@/stores/gameStore'
import StandardTasks from '@/components/game/StandardTasks.vue'
import FinalBoss from '@/components/game/FinalBoss.vue'
import IntroPopup from '@/components/game/IntroNotePopup.vue'
import { useHelpStore } from '@/stores/helpStore'

const router = useRouter()
const levelStore = useLevelStore()
const helpStore = useHelpStore()
const gameStore = useGameStore()

const LOCATION_ID = 3
const STOP_POINT_INDEX = 3
const TOTAL_LEVELS = 4

const currentLevelNumber = ref(1)
const showIntroPopup = ref(false)
const isSubmitting = ref(false)
const isReplayMode = ref(false)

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
      buttonColor: '#8166E0',
      backgroundColor: '#c0b0fa',
    })
  }

  await loadCurrentLevel()
})

async function loadCurrentLevel() {
  console.log('[DataCenter] loadCurrentLevel', {
    LOCATION_ID,
    currentLevelNumber: currentLevelNumber.value,
    urlShouldBe: `/locations/${LOCATION_ID}/level/${currentLevelNumber.value}`,
  })

  await levelStore.fetchLevel(LOCATION_ID, currentLevelNumber.value)
}

async function handleComplete() {
  console.log('[DataCenter] handleComplete called', {
    currentLevelNumber: currentLevelNumber.value,
    TOTAL_LEVELS,
    isReplayMode: isReplayMode.value,
    isSubmitting: isSubmitting.value,
    currentTaskType: levelStore.currentLevel?.taskType,
  })

  if (isSubmitting.value) return
  isSubmitting.value = true

  try {
    if (!isReplayMode.value) {
      const taskNumberToSubmit = gameStore.getCurrentTaskNumber(
        STOP_POINT_INDEX,
        currentLevelNumber.value,
      )

      console.log('[DataCenter] submitting backend progress', {
        STOP_POINT_INDEX,
        taskNumberToSubmit,
        currentLevelNumber: currentLevelNumber.value,
      })

      await gameStore.submitTask(STOP_POINT_INDEX, taskNumberToSubmit, true)
    } else {
      console.log('[DataCenter] replay mode, skipping backend submit')
    }

    const nextLevelNumber = currentLevelNumber.value + 1

    console.log('[DataCenter] calculated next level', {
      currentLevelNumber: currentLevelNumber.value,
      nextLevelNumber,
      TOTAL_LEVELS,
      shouldLoadNextLevel: nextLevelNumber <= TOTAL_LEVELS,
    })

    if (nextLevelNumber <= TOTAL_LEVELS) {
      currentLevelNumber.value = isReplayMode.value
        ? nextLevelNumber
        : gameStore.getCurrentTaskNumber(STOP_POINT_INDEX, nextLevelNumber)

      console.log('[DataCenter] loading next level', {
        currentLevelNumber: currentLevelNumber.value,
        urlShouldBe: `/locations/${LOCATION_ID}/level/${currentLevelNumber.value}`,
      })

      await loadCurrentLevel()
      return
    }

    console.log('[DataCenter] finished stop point, going to map')
    router.push('/pupil/game-map')
  } finally {
    isSubmitting.value = false
  }
}
</script>

<template>
  <section class="profile-page data-center-view">
    <div v-if="levelStore.isLoading && !levelStore.currentLevel" class="loading-container">
      <div class="spinner"></div>
      <p>Laster final boss...</p>
    </div>

    <div v-else-if="levelStore.currentLevel" class="data-center-page">
        <FinalBoss
          v-if="levelStore.currentLevel.taskType === 'FINAL_BOSS_MULTI'"
          :key="`final-boss-${currentLevelNumber}`"
          :levelData="levelStore.currentLevel"
          :currentLevelNumber="currentLevelNumber"
          @completed="handleComplete"
        />
            
        <StandardTasks
          v-else
          :key="`standard-task-${currentLevelNumber}`"
          :levelData="levelStore.currentLevel"
          :currentLevelNumber="currentLevelNumber"
          @completed="handleComplete"
        />

      <IntroPopup
        :visible="showIntroPopup"
        :title="levelStore.introNote?.title || ''"
        :text="levelStore.introNote?.text || ''"
        :img="levelStore.introNote?.img || ''"
        buttonColor="#8166E0"
        backgroundColor="#c0b0fa"
        @start="showIntroPopup = false"
      />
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
  box-shadow: 0 10px 24px rgba(74, 22, 109, 0.1);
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
  margin: 0 0 12px;
  font-size: 1.6rem;
  color: #321042;
}

.scenario-card p {
  margin: 0;
  line-height: 1.6;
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

.multi-boss-wrapper {
  display: grid;
  gap: 18px;
}

.final-email-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.4fr) minmax(280px, 0.6fr);
  gap: 20px;
  align-items: start;
}

.final-email-card {
  background: #ffffff;
  border: 3px solid #e0bef4;
  border-radius: 24px;
  padding: 22px;
  box-shadow: 0 12px 26px rgba(74, 22, 109, 0.12);
}

.email-top-bar {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  color: #6f5a7b;
  margin-bottom: 16px;
  font-size: 0.95rem;
}

.email-label {
  background: #f3e2ff;
  color: #6b1f91;
  border-radius: 999px;
  padding: 6px 12px;
  font-weight: 700;
}

.email-header-row {
  display: grid;
  gap: 8px;
  padding-bottom: 14px;
  border-bottom: 1px solid #ead7f6;
  margin-bottom: 16px;
}

.email-header-row p {
  margin: 0;
  line-height: 1.5;
}

.email-body {
  line-height: 1.7;
  color: #3d3046;
  margin-bottom: 16px;
  white-space: pre-line;
}

.final-email-image {
  width: 100%;
  max-height: 280px;
  object-fit: cover;
  border-radius: 18px;
  border: 2px solid #d9c0ea;
  margin-bottom: 16px;
}

.fake-email-link {
  display: inline-block;
  color: #005bbb;
  font-weight: 700;
  word-break: break-word;
}

.challenge-panel {
  background: #fffdf5;
  border: 3px solid #ffd166;
  border-radius: 24px;
  padding: 18px;
  box-shadow: 0 12px 24px rgba(122, 31, 162, 0.1);
}

.challenge-panel h3 {
  margin: 0 0 8px;
  color: #3a164b;
  font-size: 1.35rem;
}

.challenge-panel-text {
  margin: 0 0 14px;
  color: #5d4b68;
  line-height: 1.5;
  font-size: 0.98rem;
}

.mini-unlock-button,
.gold-cup-button {
  width: 100%;
  border: 2px solid #d9c0ea;
  background: white;
  border-radius: 16px;
  padding: 14px 16px;
  margin-bottom: 10px;
  text-align: left;
  font-weight: 700;
  font-size: 0.95rem;
  cursor: pointer;
  transition: 0.2s ease;
  display: flex;
  align-items: center;
  gap: 8px;
}

.gold-cup-button {
  justify-content: center;
  text-align: center;
}

.mini-unlock-button:hover,
.gold-cup-button.unlocked:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 18px rgba(122, 31, 162, 0.12);
}

.mini-unlock-button.solved {
  background: #eaffea;
  border-color: #72c472;
  color: #176b17;
}

.gold-cup-button {
  text-align: center;
  background: #eee;
  color: #777;
  cursor: not-allowed;
}

.gold-cup-button.unlocked {
  background: linear-gradient(135deg, #ffd166, #f4a261);
  color: #3a2500;
  border-color: #d99000;
  cursor: pointer;
}

.mini-question-overlay {
  position: fixed;
  inset: 0;
  background: rgba(23, 8, 35, 0.58);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9997;
  padding: 18px;
  box-sizing: border-box;
}

.mini-question-modal {
  position: relative;
  width: min(760px, 100%);
  max-height: 88vh;
  overflow-y: auto;
  background: white;
  border-radius: 26px;
  border: 4px solid #7a1fa2;
  padding: 26px;
  box-shadow: 0 18px 40px rgba(0, 0, 0, 0.24);
}

.final-modal {
  border-color: #d99000;
}

.modal-close-button {
  position: absolute;
  top: 12px;
  right: 16px;
  width: 36px;
  height: 36px;
  border: none;
  border-radius: 50%;
  background: #f3e2ff;
  color: #5b1578;
  font-size: 1.6rem;
  font-weight: 700;
  cursor: pointer;
}

.mini-step-header {
  display: grid;
  gap: 8px;
  margin-bottom: 16px;
}

.mini-step-badge {
  display: inline-block;
  width: fit-content;
  background: #f3e2ff;
  color: #6b1f91;
  font-weight: 700;
  border-radius: 999px;
  padding: 7px 12px;
  font-size: 0.9rem;
}

.mini-step-badge.final {
  background: linear-gradient(90deg, #5b1578, #d99000);
  color: white;
}

.mini-step-header h3 {
  margin: 0;
  font-size: 1.35rem;
  color: #321042;
}

.mini-content-box {
  background: #faf7fd;
  border: 1px solid #ead7f6;
  border-radius: 16px;
  padding: 16px;
  margin-bottom: 18px;
}

.mini-body-text {
  margin-top: 10px;
  line-height: 1.65;
  white-space: pre-line;
}

.suspicious-link {
  font-weight: 700;
  color: #8b1e3f;
  word-break: break-word;
}

.mini-evidence-image {
  width: 100%;
  max-width: 520px;
  display: block;
  margin: 0 auto 12px;
  border-radius: 16px;
  border: 2px solid #d9c0ea;
}

.mini-caption {
  margin: 0;
  color: #5d4b68;
  line-height: 1.5;
}

.mini-question {
  margin: 0 0 14px;
  font-size: 1.1rem;
  color: #3a164b;
}

.final-warning-text {
  margin: 0 0 16px;
  color: #54425f;
  line-height: 1.65;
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
  box-shadow: 0 10px 18px rgba(122, 31, 162, 0.1);
}

.option-button.selected {
  background: linear-gradient(135deg, #7a1fa2, #9c27b0);
  color: white;
  border-color: #7a1fa2;
  font-weight: 700;
  box-shadow: 0 12px 22px rgba(122, 31, 162, 0.2);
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

.gold-submit-button {
  background: linear-gradient(135deg, #7a1fa2, #d99000);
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
  white-space: pre-line;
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

@media (max-width: 850px) {
  .final-email-layout {
    grid-template-columns: 1fr;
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
