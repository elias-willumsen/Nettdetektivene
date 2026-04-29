<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import GameHeader from '@/components/game/GameHeader.vue'
import TaskResultPopup from '@/components/game/TaskResultPopup.vue'
import {
  useLevelStore,
  type FinalBossContent,
  type FinalBossMultiContent,
  type AnswerOption,
} from '@/stores/levelStore.ts'
import { useGameStore } from '@/stores/gameStore'

const router = useRouter()
const levelStore = useLevelStore()
const gameStore = useGameStore()

const LOCATION_ID = 3
const STOP_POINT_INDEX = 3
const TOTAL_LEVELS = 5

const dataCenterImages = import.meta.glob<string>(
  '/src/assets/images/datacenter/*.{png,jpg,jpeg,svg}',
  {
    eager: true,
    import: 'default',
  },
)

function getDataCenterImageUrl(imagePath: string | undefined): string {
  if (!imagePath) return ''

  const fileName = imagePath.split('/').pop() || ''
  const key = Object.keys(dataCenterImages).find((path) => path.includes(fileName))

  return key ? (dataCenterImages[key] ?? '') : ''
}

const showPopup = ref(false)
const showIntroPopup = ref(false)
const isCorrect = ref<boolean | null>(null)
const selectedOptionIndex = ref<number | null>(null)
const currentLevelNumber = ref(1)
const isSubmitting = ref(false)
const isReplayMode = ref(false)

const selectedMiniOptionIndex = ref<number | null>(null)
const selectedFinalOptionIndex = ref<number | null>(null)
const showMiniPopup = ref(false)
const miniStepCorrect = ref<boolean | null>(null)
const miniStepExplanation = ref('')
const showFinalQuestion = ref(false)

const activeMiniIndex = ref<number | null>(null)
const solvedMiniChallenges = ref<boolean[]>([])
const showMiniQuestionModal = ref(false)

const isMultiFinalBoss = computed(() => {
  return levelStore.currentLevel?.taskType === 'FINAL_BOSS_MULTI'
})

const multiBossContent = computed(() => {
  if (isMultiFinalBoss.value) {
    return levelStore.currentLevel?.content as FinalBossMultiContent
  }
  return null
})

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

const finalQuestionOptions = computed(() => {
  return multiBossContent.value?.finalQuestion.options ?? []
})

const activeMiniChallenge = computed(() => {
  if (!multiBossContent.value || activeMiniIndex.value === null) return null
  return multiBossContent.value.miniChallenges[activeMiniIndex.value] ?? null
})

const activeMiniContent = computed(() => {
  return (activeMiniChallenge.value?.content ?? {}) as Record<string, string>
})

const allMiniChallengesSolved = computed(() => {
  if (!multiBossContent.value) return false

  return multiBossContent.value.miniChallenges.every((_, index) => {
    return solvedMiniChallenges.value[index] === true
  })
})

const activeBossProgressText = computed(() => {
  if (isMultiFinalBoss.value && multiBossContent.value) {
    return multiBossContent.value.bossProgressText
  }

  return bossContent.value?.bossProgressText ?? ''
})

const activeScenarioTitle = computed(() => {
  if (isMultiFinalBoss.value && multiBossContent.value) {
    return multiBossContent.value.scenarioTitle
  }

  return bossContent.value?.scenarioTitle ?? ''
})

const activeScenarioText = computed(() => {
  if (isMultiFinalBoss.value && multiBossContent.value) {
    return multiBossContent.value.scenarioText
  }

  return bossContent.value?.scenarioText ?? ''
})

const emailMiniChallenge = computed(() => {
  return (
    multiBossContent.value?.miniChallenges.find((challenge) => challenge.type === 'email') ?? null
  )
})

const linkMiniChallenge = computed(() => {
  return (
    multiBossContent.value?.miniChallenges.find((challenge) => challenge.type === 'link') ?? null
  )
})

const imageMiniChallenge = computed(() => {
  return (
    multiBossContent.value?.miniChallenges.find((challenge) => challenge.type === 'image') ?? null
  )
})

const emailContent = computed(() => {
  return (emailMiniChallenge.value?.content ?? {}) as Record<string, string>
})

const linkContent = computed(() => {
  return (linkMiniChallenge.value?.content ?? {}) as Record<string, string>
})

const imageContent = computed(() => {
  return (imageMiniChallenge.value?.content ?? {}) as Record<string, string>
})

onMounted(async () => {
  await gameStore.loadProgress()

  isReplayMode.value = gameStore.isStopPointCompleted(STOP_POINT_INDEX)
  currentLevelNumber.value = isReplayMode.value
    ? 1
    : gameStore.getCurrentTaskNumber(STOP_POINT_INDEX, 1)

  await levelStore.fetchIntroNote(LOCATION_ID)

  if (levelStore.introNote) {
    showIntroPopup.value = true
  }

  await loadCurrentLevel()
})

async function loadCurrentLevel() {
  await levelStore.fetchLevel(LOCATION_ID, currentLevelNumber.value)

  if (isMultiFinalBoss.value && multiBossContent.value) {
    solvedMiniChallenges.value = multiBossContent.value.miniChallenges.map(() => false)
    activeMiniIndex.value = null
    selectedMiniOptionIndex.value = null
    selectedFinalOptionIndex.value = null
    showMiniQuestionModal.value = false
    showMiniPopup.value = false
    showFinalQuestion.value = false
  }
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
  selectedFinalOptionIndex.value = null
  selectedMiniOptionIndex.value = null
  showPopup.value = false
  showMiniPopup.value = false
  showMiniQuestionModal.value = false
  activeMiniIndex.value = null
  showFinalQuestion.value = false
  isCorrect.value = null
  miniStepCorrect.value = null
  miniStepExplanation.value = ''
}

function openMiniChallenge(index: number) {
  if (solvedMiniChallenges.value[index]) return

  activeMiniIndex.value = index
  selectedMiniOptionIndex.value = null
  miniStepCorrect.value = null
  miniStepExplanation.value = ''
  showMiniQuestionModal.value = true
}

function closeMiniQuestionModal() {
  if (showMiniPopup.value) return

  showMiniQuestionModal.value = false
  activeMiniIndex.value = null
  selectedMiniOptionIndex.value = null
}

function selectMiniOption(index: number) {
  if (showMiniPopup.value) return
  selectedMiniOptionIndex.value = index
}

function submitActiveMiniAnswer() {
  if (
    selectedMiniOptionIndex.value === null ||
    !activeMiniChallenge.value ||
    activeMiniIndex.value === null
  ) {
    return
  }

  const selected = activeMiniChallenge.value.options[selectedMiniOptionIndex.value]
  if (!selected) return

  miniStepCorrect.value = selected.isCorrect
  miniStepExplanation.value = activeMiniChallenge.value.explanation

  if (selected.isCorrect) {
    solvedMiniChallenges.value[activeMiniIndex.value] = true
  }

  showMiniPopup.value = true
}

function handleMiniPopupPrimary() {
  showMiniPopup.value = false

  if (miniStepCorrect.value) {
    showMiniQuestionModal.value = false
    activeMiniIndex.value = null
    selectedMiniOptionIndex.value = null
    miniStepCorrect.value = null
    miniStepExplanation.value = ''
  } else {
    selectedMiniOptionIndex.value = null
    miniStepCorrect.value = null
  }
}

function openFinalQuestion() {
  if (!allMiniChallengesSolved.value) return

  selectedFinalOptionIndex.value = null
  showFinalQuestion.value = true
}

function closeFinalQuestion() {
  if (showPopup.value) return

  selectedFinalOptionIndex.value = null
  showFinalQuestion.value = false
}

function selectFinalOption(index: number) {
  if (showPopup.value) return
  selectedFinalOptionIndex.value = index
}

function submitFinalMultiAnswer() {
  if (selectedFinalOptionIndex.value === null || !multiBossContent.value) return

  const selected = multiBossContent.value.finalQuestion.options[selectedFinalOptionIndex.value]
  if (!selected) return

  isCorrect.value = selected.isCorrect
  showPopup.value = true
}

async function goToNextLevelOrMap() {
  if (currentLevelNumber.value < TOTAL_LEVELS) {
    currentLevelNumber.value++
    resetPopupState()
    await loadCurrentLevel()
    return
  }

  router.push('/pupil/temp-game-map')
}

async function handlePrimaryAction() {
  if (!isCorrect.value) {
    if (isMultiFinalBoss.value) {
      showPopup.value = false
      isCorrect.value = null
      selectedFinalOptionIndex.value = null
    } else {
      resetPopupState()
    }
    return
  }

  if (isSubmitting.value) return
  isSubmitting.value = true

  try {
    if (isReplayMode.value) {
      await goToNextLevelOrMap()
      return
    }

    const taskNumberToSubmit = gameStore.getCurrentTaskNumber(
      STOP_POINT_INDEX,
      currentLevelNumber.value,
    )

    await gameStore.submitTask(STOP_POINT_INDEX, taskNumberToSubmit, true)

    if (currentLevelNumber.value < TOTAL_LEVELS) {
      currentLevelNumber.value = gameStore.getCurrentTaskNumber(
        STOP_POINT_INDEX,
        currentLevelNumber.value + 1,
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
  if (isMultiFinalBoss.value && multiBossContent.value) {
    return isCorrect.value ? multiBossContent.value.successTitle : multiBossContent.value.errorTitle
  }

  if (isCorrect.value) {
    return currentLevelNumber.value === TOTAL_LEVELS ? 'Du beseiret Datatyven!' : 'Bra jobbet!'
  }
  return 'Ikke helt...'
})

const popupSubtitle = computed(() => {
  if (isMultiFinalBoss.value && multiBossContent.value) {
    return isCorrect.value
      ? multiBossContent.value.successSubtitle
      : multiBossContent.value.errorSubtitle
  }

  if (isCorrect.value) {
    return currentLevelNumber.value === TOTAL_LEVELS
      ? 'Du klarte final boss og stoppet Datatyven.'
      : `Du fullførte oppgave ${currentLevelNumber.value} av ${TOTAL_LEVELS}.`
  }
  return 'Final boss krever at du bruker alt du har lært.'
})

const popupMainText = computed(() => {
  if (isMultiFinalBoss.value && multiBossContent.value) {
    return isCorrect.value ? multiBossContent.value.successMainText : ''
  }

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
    <div
      class="data-center-page"
      v-if="levelStore.currentLevel && (bossContent || multiBossContent)"
    >
      <GameHeader
        title="Datasentret"
        :level="currentLevelNumber"
        :totalLevels="TOTAL_LEVELS"
        color="#7A1FA2"
        :desc="
          levelStore.currentLevel.description || 'Bruk alt du har lært for å stoppe Datatyven.'
        "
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
          {{ activeBossProgressText }}
        </p>

        <div class="boss-bar">
          <div class="boss-bar-fill" :style="{ width: bossProgressPercent + '%' }"></div>
        </div>
      </section>

      <section class="scenario-card">
        <div class="scenario-badge">⚠️ Final boss</div>
        <h2>{{ activeScenarioTitle }}</h2>
        <p>{{ activeScenarioText }}</p>
      </section>

      <section v-if="isMultiFinalBoss && multiBossContent" class="multi-boss-wrapper">
        <section class="final-email-layout">
          <article class="final-email-card">
            <div class="email-top-bar">
              <span class="email-label">Ny e-post</span>
              <span class="email-time">I dag, 08:15</span>
            </div>

            <div class="email-header-row">
              <p>
                <strong>Fra:</strong>
                {{ emailContent.sender }}
              </p>

              <p>
                <strong>Emne:</strong>
                {{ emailContent.subject }}
              </p>
            </div>

            <p class="email-body">
              {{ emailContent.body }}
            </p>

            <img
              v-if="imageContent.imageUrl"
              :src="getDataCenterImageUrl(imageContent.imageUrl)"
              alt="Bilde brukt i e-posten"
              class="final-email-image"
            />

            <a class="fake-email-link" href="#" @click.prevent>
              {{ linkContent.linkText }}
            </a>
          </article>

          <aside class="challenge-panel">
            <h3>Analyser bevisene</h3>
            <p class="challenge-panel-text">
              Løs alle tre småsporene før du kan ta den endelige avgjørelsen.
            </p>

            <button
              v-for="(challenge, index) in multiBossContent.miniChallenges"
              :key="challenge.title"
              class="mini-unlock-button"
              :class="{ solved: solvedMiniChallenges[index] }"
              @click="openMiniChallenge(index)"
            >
              <span>
                {{ solvedMiniChallenges[index] ? '✅' : '🔍' }}
              </span>
              {{ challenge.title }}
            </button>

            <button
              class="gold-cup-button"
              :class="{ unlocked: allMiniChallengesSolved }"
              :disabled="!allMiniChallengesSolved"
              @click="openFinalQuestion"
            >
              🏆 Endelig spørsmål
            </button>
          </aside>
        </section>

        <div v-if="showMiniQuestionModal && activeMiniChallenge" class="mini-question-overlay">
          <section class="mini-question-modal">
            <button class="modal-close-button" @click="closeMiniQuestionModal">×</button>

            <div class="mini-step-header">
              <span class="mini-step-badge">
                Spor {{ (activeMiniIndex ?? 0) + 1 }} av
                {{ multiBossContent.miniChallenges.length }}
              </span>

              <h3>{{ activeMiniChallenge.title }}</h3>
            </div>

            <div class="mini-content-box" v-if="activeMiniChallenge.type === 'email'">
              <p><strong>Fra:</strong> {{ activeMiniContent.sender }}</p>
              <p><strong>Emne:</strong> {{ activeMiniContent.subject }}</p>
              <p class="mini-body-text">{{ activeMiniContent.body }}</p>
            </div>

            <div class="mini-content-box" v-else-if="activeMiniChallenge.type === 'link'">
              <p><strong>Lenke:</strong></p>
              <p class="suspicious-link">{{ activeMiniContent.linkText }}</p>
            </div>

            <div class="mini-content-box" v-else-if="activeMiniChallenge.type === 'image'">
              <img
                :src="getDataCenterImageUrl(activeMiniContent.imageUrl)"
                alt="Bevisbilde"
                class="mini-evidence-image"
              />
              <p class="mini-caption">{{ activeMiniContent.caption }}</p>
            </div>

            <h4 class="mini-question">{{ activeMiniChallenge.question }}</h4>

            <div class="options-list">
              <button
                v-for="(option, index) in activeMiniChallenge.options"
                :key="index"
                class="option-button"
                :class="{ selected: selectedMiniOptionIndex === index }"
                :disabled="showMiniPopup"
                @click="selectMiniOption(index)"
              >
                {{ option.text }}
              </button>
            </div>

            <button
              class="submit-button"
              :disabled="selectedMiniOptionIndex === null"
              @click="submitActiveMiniAnswer"
            >
              Sjekk svar
            </button>
          </section>
        </div>

        <div v-if="showFinalQuestion" class="mini-question-overlay">
          <section class="mini-question-modal final-modal">
            <button class="modal-close-button" @click="closeFinalQuestion">×</button>

            <div class="mini-step-header">
              <span class="mini-step-badge final">🏆 Endelig vurdering</span>
              <h3>{{ multiBossContent.finalQuestion.question }}</h3>
            </div>

            <p class="final-warning-text">
              Nå må du bruke alt du har oppdaget om e-posten, lenken og bildet.
            </p>

            <div class="options-list">
              <button
                v-for="(option, index) in finalQuestionOptions"
                :key="index"
                class="option-button"
                :class="{ selected: selectedFinalOptionIndex === index }"
                :disabled="showPopup"
                @click="selectFinalOption(index)"
              >
                {{ option.text }}
              </button>
            </div>

            <button
              class="submit-button gold-submit-button"
              :disabled="selectedFinalOptionIndex === null"
              @click="submitFinalMultiAnswer"
            >
              Svar og stopp Datatyven
            </button>
          </section>
        </div>
      </section>

      <section v-else class="options-card">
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

          <button class="intro-popup-button" @click="closeIntroPopup">Start final boss</button>
        </div>
      </div>

      <TaskResultPopup
        :visible="showMiniPopup"
        :is-correct="miniStepCorrect ?? false"
        :title="miniStepCorrect ? 'Bra observert!' : 'Ikke helt...'"
        :subtitle="
          miniStepCorrect ? 'Du fant riktig faresignal.' : 'Se nøye på dette sporet en gang til.'
        "
        :main-text="miniStepCorrect ? 'Du er ett steg nærmere å avsløre Datatyven.' : ''"
        :tip-text="!miniStepCorrect ? miniStepExplanation : ''"
        :note-text="miniStepCorrect ? 'Spor analysert.' : ''"
        :primary-button-text="miniStepCorrect ? 'Lukk spor' : 'Prøv på nytt'"
        @primary="handleMiniPopupPrimary"
      />

      <TaskResultPopup
        :visible="showPopup"
        :is-correct="isCorrect ?? false"
        :title="popupTitle"
        :subtitle="popupSubtitle"
        :main-text="popupMainText"
        :tip-text="!isCorrect ? levelStore.currentLevel?.explanation : ''"
        :note-text="
          isCorrect && currentLevelNumber === TOTAL_LEVELS
            ? 'Du har fullført final boss og fått en spesiell belønning!'
            : 'Ny kunnskap er lagt til i notatblokken!'
        "
        :primary-button-text="popupPrimaryButtonText"
        :secondary-button-text="
          isCorrect && currentLevelNumber === TOTAL_LEVELS ? undefined : 'Tilbake til kartet'
        "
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
