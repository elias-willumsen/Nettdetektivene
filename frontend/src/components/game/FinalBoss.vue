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

const router = useRouter()
const levelStore = useLevelStore()

const props = defineProps<{
  levelData: any;
  currentLevelNumber: number;
}>();

const emit = defineEmits(['completed']);

const TOTAL_LEVELS = 4

const dataCenterImages = import.meta.glob<string>(
    '/src/assets/images/datacenter/*.{png,jpg,jpeg,svg}',
    { eager: true, import: 'default' }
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
  return props.levelData?.taskType === 'FINAL_BOSS_MULTI'
})

const multiBossContent = computed(() => {
  if (isMultiFinalBoss.value) {
    return props.levelData?.content as FinalBossMultiContent
  }
  return null
})

const bossContent = computed(() => {
  if (props.levelData?.taskType === 'FINAL_BOSS') {
    return props.levelData.content as FinalBossContent
  }
  return null
})

const levelOptions = computed(() => {
  return (props.levelData?.options as AnswerOption[]) || []
})

const bossProgressPercent = computed(() => {
  return ((props.currentLevelNumber - 1) / TOTAL_LEVELS) * 100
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
  return multiBossContent.value?.miniChallenges.find(c => c.type === 'email') ?? null
})

const linkMiniChallenge = computed(() => {
  return multiBossContent.value?.miniChallenges.find(c => c.type === 'link') ?? null
})

const imageMiniChallenge = computed(() => {
  return multiBossContent.value?.miniChallenges.find(c => c.type === 'image') ?? null
})

const emailContent = computed(() => (emailMiniChallenge.value?.content ?? {}) as Record<string, string>)
const linkContent = computed(() => (linkMiniChallenge.value?.content ?? {}) as Record<string, string>)
const imageContent = computed(() => (imageMiniChallenge.value?.content ?? {}) as Record<string, string>)

onMounted(() => {
  if (levelStore.introNote) {
    showIntroPopup.value = true
  }

  if (isMultiFinalBoss.value && multiBossContent.value) {
    solvedMiniChallenges.value = multiBossContent.value.miniChallenges.map(() => false)
  }
})

function selectOption(index: number) { if (!showPopup.value) selectedOptionIndex.value = index }

function submitAnswer() {
  if (selectedOptionIndex.value === null || !levelOptions.value.length) return
  const selected = levelOptions.value[selectedOptionIndex.value]
  if (selected) {
    isCorrect.value = selected.isCorrect
    showPopup.value = true
  }
}

function resetPopupState() {
  selectedOptionIndex.value = null; selectedFinalOptionIndex.value = null; selectedMiniOptionIndex.value = null
  showPopup.value = false; showMiniPopup.value = false; showMiniQuestionModal.value = false
  activeMiniIndex.value = null; showFinalQuestion.value = false; isCorrect.value = null
  miniStepCorrect.value = null; miniStepExplanation.value = ''
}

function openMiniChallenge(index: number) {
  if (solvedMiniChallenges.value[index]) return
  activeMiniIndex.value = index
  selectedMiniOptionIndex.value = null
  showMiniQuestionModal.value = true
}

function closeMiniQuestionModal() {
    showMiniQuestionModal.value = false
    activeMiniIndex.value = null
}

function selectMiniOption(index: number) { if (!showMiniPopup.value) selectedMiniOptionIndex.value = index }

function submitActiveMiniAnswer() {
  if (selectedMiniOptionIndex.value === null || !activeMiniChallenge.value || activeMiniIndex.value === null) return
  const selected = activeMiniChallenge.value.options[selectedMiniOptionIndex.value]
  if (selected) {
    miniStepCorrect.value = selected.isCorrect
    miniStepExplanation.value = activeMiniChallenge.value.explanation
    if (selected.isCorrect) solvedMiniChallenges.value[activeMiniIndex.value] = true
    showMiniPopup.value = true
  }
}

function openFinalQuestion() { if (allMiniChallengesSolved.value) showFinalQuestion.value = true }
function closeFinalQuestion() { if (!showPopup.value) showFinalQuestion.value = false }
function selectFinalOption(index: number) { selectedFinalOptionIndex.value = index }

function submitFinalMultiAnswer() {
  if (selectedFinalOptionIndex.value === null || !multiBossContent.value) return
  const selected = multiBossContent.value.finalQuestion.options[selectedFinalOptionIndex.value]
  if (selected) {
    isCorrect.value = selected.isCorrect
    showPopup.value = true
  }
}

async function handlePrimaryAction() {
  if (isCorrect.value) {
    emit('completed')
    resetPopupState()
  } else {
    if (isMultiFinalBoss.value) {
      showPopup.value = false
      isCorrect.value = null
    } else {
      resetPopupState()
    }
  }
}

function goToMap() { router.push('/pupil/temp-game-map') }

const popupTitle = computed(() => {
  if (isMultiFinalBoss.value && multiBossContent.value) return isCorrect.value ? multiBossContent.value.successTitle : multiBossContent.value.errorTitle
  if (isCorrect.value) return props.currentLevelNumber === TOTAL_LEVELS ? 'Du beseiret Datatyven!' : 'Bra jobbet!'
  return 'Ikke helt...'
})

const popupSubtitle = computed(() => {
  if (isMultiFinalBoss.value && multiBossContent.value) return isCorrect.value ? multiBossContent.value.successSubtitle : multiBossContent.value.errorSubtitle
  if (isCorrect.value) return props.currentLevelNumber === TOTAL_LEVELS ? 'Oppdrag fullført!' : `Oppgave ${props.currentLevelNumber} av ${TOTAL_LEVELS}`
  return 'Prøv en gang til!'
})

const popupPrimaryButtonText = computed(() => {
  if (isCorrect.value) return props.currentLevelNumber < TOTAL_LEVELS ? 'Neste oppgave' : 'Til kartet'
  return 'Prøv på nytt'
})
</script>

<template>
  <section class="profile-page data-center-view">
    <div class="data-center-page" v-if="props.levelData && (bossContent || multiBossContent)">
      <GameHeader
          title="Datasentret"
          :level="props.currentLevelNumber"
          :totalLevels="TOTAL_LEVELS"
          color="#7A1FA2"
          :desc="props.levelData.description || 'Stopp Datatyven!'"
          :textColor="'white'"
      />

      <section class="boss-status-card">
        <div class="boss-status-header">
          <h2>Final boss: Datatyven</h2>
          <span>Oppgave {{ props.currentLevelNumber }} av {{ TOTAL_LEVELS }}</span>
        </div>
        <div class="boss-health-row">
          <span>Styrke</span>
          <span>{{ TOTAL_LEVELS - props.currentLevelNumber + 1 }} / {{ TOTAL_LEVELS }}</span>
        </div>
        <p class="boss-status-text">{{ activeBossProgressText }}</p>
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
              <span class="email-time">I dag</span>
            </div>
            <div class="email-header-row">
              <p><strong>Fra:</strong> {{ emailContent.sender }}</p>
              <p><strong>Emne:</strong> {{ emailContent.subject }}</p>
            </div>
            <p class="email-body">{{ emailContent.body }}</p>
            <img v-if="imageContent.imageUrl" :src="getDataCenterImageUrl(imageContent.imageUrl)" class="final-email-image" />
            <a class="fake-email-link" href="#" @click.prevent>{{ linkContent.linkText }}</a>
          </article>

          <aside class="challenge-panel">
            <h3>Analyser bevisene</h3>
            <button v-for="(challenge, index) in multiBossContent.miniChallenges" :key="challenge.title"
                    class="mini-unlock-button" :class="{ solved: solvedMiniChallenges[index] }" @click="openMiniChallenge(index)">
              <span>{{ solvedMiniChallenges[index] ? '✅' : '🔍' }}</span> {{ challenge.title }}
            </button>
            <button class="gold-cup-button" :class="{ unlocked: allMiniChallengesSolved }" :disabled="!allMiniChallengesSolved" @click="openFinalQuestion">
              🏆 Endelig spørsmål
            </button>
          </aside>
        </section>

        <div v-if="showMiniQuestionModal && activeMiniChallenge" class="mini-question-overlay">
          <section class="mini-question-modal">
            <button class="modal-close-button" @click="closeMiniQuestionModal">×</button>
            <h3>{{ activeMiniChallenge.title }}</h3>
            <div class="mini-content-box">
              <p v-if="activeMiniChallenge.type === 'email'">{{ activeMiniContent.body }}</p>
              <p v-else-if="activeMiniChallenge.type === 'link'" class="suspicious-link">{{ activeMiniContent.linkText }}</p>
              <img v-else-if="activeMiniChallenge.type === 'image'" :src="getDataCenterImageUrl(activeMiniContent.imageUrl)" class="mini-evidence-image" />
            </div>
            <h4 class="mini-question">{{ activeMiniChallenge.question }}</h4>
            <div class="options-list">
              <button v-for="(option, index) in activeMiniChallenge.options" :key="index" class="option-button"
                      :class="{ selected: selectedMiniOptionIndex === index }" @click="selectMiniOption(index)">
                {{ option.text }}
              </button>
            </div>
            <button class="submit-button" :disabled="selectedMiniOptionIndex === null" @click="submitActiveMiniAnswer">Sjekk svar</button>
          </section>
        </div>

        <div v-if="showFinalQuestion" class="mini-question-overlay">
          <section class="mini-question-modal final-modal">
            <button class="modal-close-button" @click="closeFinalQuestion">×</button>
            <h3>{{ multiBossContent.finalQuestion.question }}</h3>
            <div class="options-list">
              <button v-for="(option, index) in finalQuestionOptions" :key="index" class="option-button"
                      :class="{ selected: selectedFinalOptionIndex === index }" @click="selectFinalOption(index)">
                {{ option.text }}
              </button>
            </div>
            <button class="submit-button gold-submit-button" :disabled="selectedFinalOptionIndex === null" @click="submitFinalMultiAnswer">Stopp Datatyven</button>
          </section>
        </div>
      </section>

      <section v-else class="options-card">
        <h3>Hva gjør du?</h3>
        <div class="options-list">
          <button v-for="(option, index) in levelOptions" :key="index" class="option-button"
                  :class="{ selected: selectedOptionIndex === index }" @click="selectOption(index)">
            {{ option.text }}
          </button>
        </div>
        <button class="submit-button" :disabled="selectedOptionIndex === null" @click="submitAnswer">Sjekk svar</button>
      </section>

      <TaskResultPopup
          :visible="showPopup"
          :is-correct="isCorrect ?? false"
          :title="popupTitle"
          :subtitle="popupSubtitle"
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
  </section>
</template>

<style scoped>
.profile-page.data-center-view {
  min-height: 100vh;
  background: linear-gradient(180deg, #f7f1fc 0%, #eadcf5 100%);
}
.data-center-page {
  max-width: 1100px;
  margin: 0 auto;
  padding: 20px;
  display: grid;
  gap: 20px;
}
.boss-status-card {
  background: #4a166d;
  color: white;
  border-radius: 20px;
  padding: 20px;
}
.boss-bar { width: 100%;
  height: 12px;
  background: rgba(255,255,255,0.2);
  border-radius: 10px;
  overflow: hidden;
  margin-top: 10px;
}
.boss-bar-fill {
  height: 100%;
  background: #ffd166;
  transition: width 0.3s;
}
.scenario-card {
  background: white;
  padding: 20px;
  border-radius: 20px;
  border: 3px solid #d4b1ea;
}
.final-email-layout {
  display: grid;
  grid-template-columns: 1.5fr 1fr;
  gap: 20px;
}
.final-email-card {
  background: white;
  padding: 20px;
  border-radius: 20px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.1);
}
.final-email-image {
  width: 100%;
  border-radius: 10px;
  margin: 10px 0;
}
.mini-unlock-button {
  width: 100%;
  padding: 15px;
  margin-bottom: 10px;
  border-radius: 12px;
  border: 2px solid #ddd;
  background: white;
  cursor: pointer;
  text-align: left;
  font-weight: bold;
}
.mini-unlock-button.solved {
  background: #e6fffa;
  border-color: #38b2ac;
}
.gold-cup-button {
  width: 100%;
  padding: 20px;
  border-radius: 15px;
  background: #eee;
  border: none;
  font-weight: bold;
}
.gold-cup-button.unlocked {
  background: #ffd166;
  cursor: pointer;
}
.mini-question-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}
.mini-question-modal {
  background: white;
  padding: 30px;
  border-radius: 25px;
  width: 90%;
  max-width: 600px;
}
.option-button {
  width: 100%;
  padding: 15px;
  margin-bottom: 10px;
  border-radius: 12px;
  border: 2px solid #eee;
  text-align: left;
  cursor: pointer;
}
.option-button.selected {
  background: #7a1fa2;
  color: white;
  border-color: #7a1fa2;
}
.submit-button {
  width: 100%;
  padding: 15px;
  background: #7a1fa2;
  color: white;
  border: none;
  border-radius: 12px;
  font-weight: bold;
  cursor: pointer;
}
.modal-close-button{
  z-index: 1001;
}
@media (max-width: 800px) {
  .final-email-layout {
    grid-template-columns: 1fr;
  } }
</style>