<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useLevelStore } from '@/stores/levelStore.ts'
import { useGameStore } from '@/stores/gameStore'
import GameHeader from '@/components/game/GameHeader.vue'
import TaskResultPopup from '@/components/game/TaskResultPopup.vue'
import IntroPopup from '@/components/game/IntroNotePopup.vue'
import { useHelpStore } from '@/stores/helpStore'

interface PhotoOption {
  text: string
  isCorrect: boolean
}

interface ClueZone {
  id: string
  x: number
  y: number
  radius: number
  label: string
  hint: string
}

interface PhotoLabCard {
  img: string
  title?: string
  scenario?: string
  clueZones?: ClueZone[]
  typeOptions?: PhotoOption[]
  reasonOptions?: PhotoOption[]
  options?: PhotoOption[]
}

const router = useRouter()
const levelStore = useLevelStore()
const helpStore = useHelpStore()
const gameStore = useGameStore()

const showPopup = ref(false)
const showIntroPopup = ref(false)
const isCorrect = ref(false)

const currentLevelNumber = ref(1)
const totalLevels = 3
const LOCATION_ID = 2

const STOP_POINT_INDEX = 1
const isSubmitting = ref(false)
const isReplayMode = ref(false)
const activePhotoIndex = ref(0)
const imageStageRef = ref<HTMLElement | null>(null)

const selectedTypes = ref<Record<number, string>>({})
const selectedReasons = ref<Record<number, string>>({})
const foundZones = ref<Record<number, string[]>>({})

const lensVisible = ref(false)
const lensX = ref(50)
const lensY = ref(50)

const activeHint = ref<{ label: string; hint: string } | null>(null)
const feedbackMessage = ref('')
const feedbackIsPositive = ref(false)

const images = import.meta.glob<string>('@/assets/images/photographer/**/*.{png,jpg,jpeg,svg}', {
  eager: true,
  import: 'default',
})

const photoContent = computed<PhotoLabCard[]>(() => {
  if (
    levelStore.currentLevel &&
    (levelStore.currentLevel.taskType === 'IMAGE_AUTH' ||
      levelStore.currentLevel.taskType === 'PHOTO_LAB')
  ) {
    return levelStore.currentLevel.content as PhotoLabCard[]
  }

  return []
})

const activePhoto = computed(() => {
  return photoContent.value[activePhotoIndex.value] ?? null
})

const isFinalLevel = computed(() => {
  return currentLevelNumber.value === totalLevels
})

const activePhotoHasClues = computed(() => {
  return (activePhoto.value?.clueZones?.length ?? 0) > 0
})

const showFindSporBox = computed(() => {
  return !isFinalLevel.value && activePhotoHasClues.value
})

const progressText = computed(() => {
  return `${activePhotoIndex.value + 1} / ${photoContent.value.length}`
})

const currentFoundCount = computed(() => {
  return foundZones.value[activePhotoIndex.value]?.length || 0
})

const currentRequiredClueCount = computed(() => {
  if (isFinalLevel.value) return 0
  return activePhoto.value?.clueZones?.length || 0
})

const allPhotosReady = computed(() => {
  if (!photoContent.value.length) return false

  return photoContent.value.every((card, index) => {
    const hasType = !!selectedTypes.value[index]
    const hasReason = !!selectedReasons.value[index]

    if (isFinalLevel.value) {
      return hasType && hasReason
    }

    const cardHasClues = (card.clueZones?.length ?? 0) > 0
    const hasClue = (foundZones.value[index]?.length || 0) >= 1

    return hasType && hasReason && (!cardHasClues || hasClue)
  })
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
  
    helpStore.setHelpContent({
      title: levelStore.introNote.title,
      text: levelStore.introNote.text,
      img: levelStore.introNote.img,
      buttonColor: '#3498db',
      backgroundColor: '#e1f5fe',
    })
  }

  await loadLevel()
})

async function loadLevel() {
  await levelStore.fetchLevel(LOCATION_ID, currentLevelNumber.value)
  resetCurrentLevelState()
}

function resetCurrentLevelState() {
  activePhotoIndex.value = 0
  selectedTypes.value = {}
  selectedReasons.value = {}
  foundZones.value = {}
  activeHint.value = null
  feedbackMessage.value = ''
  feedbackIsPositive.value = false
  lensVisible.value = false
}

function resetActivePhotoFeedback() {
  activeHint.value = null
  feedbackMessage.value = ''
  feedbackIsPositive.value = false
  lensVisible.value = false
}

function getImgUrl(imagePath: string | undefined): string {
  if (!imagePath) return ''

  const fileName = imagePath.split('/').pop() || ''
  const key = Object.keys(images).find(path => path.includes(fileName))

  return key ? (images[key] ?? '') : ''
}

function getTypeOptions(card: PhotoLabCard | null): PhotoOption[] {
  if (!card) return []
  return card.typeOptions || card.options || []
}

function getReasonOptions(card: PhotoLabCard | null): PhotoOption[] {
  if (!card) return []
  return card.reasonOptions || []
}

function isPhotoReady(index: number): boolean {
  const card = photoContent.value[index]
  if (!card) return false

  const hasType = !!selectedTypes.value[index]
  const hasReason = !!selectedReasons.value[index]

  if (isFinalLevel.value) {
    return hasType && hasReason
  }

  const cardHasClues = (card.clueZones?.length ?? 0) > 0
  const hasClue = (foundZones.value[index]?.length || 0) >= 1

  return hasType && hasReason && (!cardHasClues || hasClue)
}

function goToPreviousPhoto() {
  if (activePhotoIndex.value > 0) {
    activePhotoIndex.value--
    resetActivePhotoFeedback()
  }
}

function goToNextPhoto() {
  if (activePhotoIndex.value < photoContent.value.length - 1) {
    activePhotoIndex.value++
    resetActivePhotoFeedback()
  }
}

function goToPhoto(index: number) {
  activePhotoIndex.value = index
  resetActivePhotoFeedback()
}

function updateLensPosition(event: MouseEvent) {
  if (!showFindSporBox.value) return

  const container = imageStageRef.value
  if (!container) return

  const rect = container.getBoundingClientRect()
  const x = ((event.clientX - rect.left) / rect.width) * 100
  const y = ((event.clientY - rect.top) / rect.height) * 100

  lensX.value = Math.max(0, Math.min(100, x))
  lensY.value = Math.max(0, Math.min(100, y))
  lensVisible.value = true
}

function handleMouseMove(event: MouseEvent) {
  updateLensPosition(event)
}

function handleMouseLeave() {
  lensVisible.value = false
}

function handleImageClick(event: MouseEvent) {
  if (!showFindSporBox.value) return

  const container = imageStageRef.value
  const currentPhoto = activePhoto.value

  if (!container || !currentPhoto?.clueZones?.length || showPopup.value) return

  const rect = container.getBoundingClientRect()
  const clickX = ((event.clientX - rect.left) / rect.width) * 100
  const clickY = ((event.clientY - rect.top) / rect.height) * 100

  const currentIndex = activePhotoIndex.value
  const alreadyFound = foundZones.value[currentIndex] || []

  const matchedZone = currentPhoto.clueZones.find(zone => {
    if (alreadyFound.includes(zone.id)) return false

    const dx = clickX - zone.x
    const dy = clickY - zone.y
    const distance = Math.sqrt(dx * dx + dy * dy)

    return distance <= zone.radius
  })

  if (matchedZone) {
    foundZones.value = {
      ...foundZones.value,
      [currentIndex]: [...alreadyFound, matchedZone.id]
    }

    activeHint.value = {
      label: matchedZone.label,
      hint: matchedZone.hint
    }

    feedbackMessage.value = 'Bra! Du fant et spor.'
    feedbackIsPositive.value = true
  } else {
    activeHint.value = null
    feedbackMessage.value = 'Ikke helt der. Se litt nøyere.'
    feedbackIsPositive.value = false
  }
}

function isZoneFound(zoneId: string) {
  return (foundZones.value[activePhotoIndex.value] || []).includes(zoneId)
}

function handleSelectType(optionText: string) {
  if (showPopup.value) return

  selectedTypes.value = {
    ...selectedTypes.value,
    [activePhotoIndex.value]: optionText
  }
}

function handleSelectReason(optionText: string) {
  if (showPopup.value) return

  selectedReasons.value = {
    ...selectedReasons.value,
    [activePhotoIndex.value]: optionText
  }
}

function isTypeSelected(optionText: string) {
  return selectedTypes.value[activePhotoIndex.value] === optionText
}

function isReasonSelected(optionText: string) {
  return selectedReasons.value[activePhotoIndex.value] === optionText
}

function handleCheckAnswer() {
  if (!photoContent.value.length || !allPhotosReady.value) return

  const allCorrect = photoContent.value.every((card, index) => {
    const selectedType = selectedTypes.value[index]
    const selectedReason = selectedReasons.value[index]

    const typeOption = getTypeOptions(card).find(option => option.text === selectedType)
    const reasonOption = getReasonOptions(card).find(option => option.text === selectedReason)

    return typeOption?.isCorrect === true && reasonOption?.isCorrect === true
  })

  isCorrect.value = allCorrect
  showPopup.value = true
}

const goToNextLevelOrMap = async () => {
  if (currentLevelNumber.value < totalLevels) {
    currentLevelNumber.value++
    showPopup.value = false
    await loadLevel()
    return
  }

  router.replace('/pupil/game-map')
}

const handlePrimaryAction = async () => {
  if (!isCorrect.value) {
    showPopup.value = false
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

    if (currentLevelNumber.value < totalLevels) {
      currentLevelNumber.value = gameStore.getCurrentTaskNumber(
        STOP_POINT_INDEX,
        currentLevelNumber.value + 1,
      )

      showPopup.value = false
      await loadLevel()
    } else {
      router.replace('/pupil/game-map')
    }
  } finally {
    isSubmitting.value = false
    resetCurrentLevelState()
  }
}

const goToMap = () => {
  router.replace('/pupil/game-map')
}

const popupSubtitle = computed(() => {
  if (isCorrect.value) {
    return currentLevelNumber.value === totalLevels
      ? 'Du har falkeblikk for detaljer!'
      : `Du fullførte nivå ${currentLevelNumber.value} av ${totalLevels}.`
  }

  if (isFinalLevel.value) {
    return 'Velg riktig type bilde og begrunn svaret ditt.'
  }

  return 'Se nøye på sporene, velg riktig type bilde og begrunn svaret ditt.'
})
</script>

<template>
  <section class="profile-page photographer-view">
    <div class="game-page">
      <div class="content-wrapper">
        <template
          v-if="
            levelStore.currentLevel &&
            (levelStore.currentLevel.taskType === 'IMAGE_AUTH' ||
              levelStore.currentLevel.taskType === 'PHOTO_LAB')
          "
        >
          <GameHeader
            title="Fotografen"
            :level="currentLevelNumber"
            :totalLevels="totalLevels"
            color="#2F80ED"
            :desc="
              levelStore.currentLevel.description ||
              'Undersøk bildene som en ekte bilde-detektiv.'
            "
            :textColor="'white'"
          />

          <section class="lab-shell" v-if="activePhoto">
            <div class="lab-top-row">
              <div>
                <p class="lab-kicker">Bilde-detektiv lab</p>
                <h2>{{ activePhoto.title || 'Undersøk bildet' }}</h2>
                <p class="lab-description">
                  {{
                    activePhoto.scenario ||
                    'Bruk bildet, velg riktig kategori og forklar hvorfor.'
                  }}
                </p>
              </div>

              <div class="lab-progress-card">
                <span>Bilde</span>
                <strong>{{ progressText }}</strong>
              </div>
            </div>

            <details class="top-guide" open>
              <summary>
                {{
                  isFinalLevel
                    ? 'Siste nivå: bruk det du har lært'
                    : 'Slik undersøker du bildet'
                }}
              </summary>

              <div class="guide-content">
                <div class="mini-guide-card">
                  <h4>👤 Ansikt og kropp</h4>
                  <ul>
                    <li>Ser ansiktet naturlig ut?</li>
                    <li>Er proporsjonene riktige?</li>
                    <li>Ser kroppen realistisk ut?</li>
                  </ul>
                </div>

                <div class="mini-guide-card">
                  <h4>✋ Hender og detaljer</h4>
                  <ul>
                    <li>Ser hendene normale ut?</li>
                    <li>Er fingrene riktige?</li>
                    <li>Ser små detaljer realistiske ut?</li>
                  </ul>
                </div>

                <div class="mini-guide-card">
                  <h4>💡 Lys og bakgrunn</h4>
                  <ul>
                    <li>Passer lys og skygger sammen?</li>
                    <li>Ser bakgrunnen naturlig ut?</li>
                    <li>Er tekst og objekter forståelige?</li>
                  </ul>
                </div>
              </div>
            </details>

            <div
              class="lab-layout"
              :class="{ 'final-layout': isFinalLevel }"
            >
              <article
                class="image-lab-card"
                :class="{ 'no-spor-mode': !showFindSporBox }"
              >
                <button
                  class="nav-arrow left"
                  :disabled="activePhotoIndex === 0"
                  @click="goToPreviousPhoto"
                  aria-label="Forrige bilde"
                >
                  ‹
                </button>            

                <div
                  ref="imageStageRef"
                  class="image-stage"
                  :class="{ 'no-lens': !showFindSporBox }"
                  @mousemove="handleMouseMove"
                  @mouseleave="handleMouseLeave"
                  @click="handleImageClick"
                >
                  <img
                    :src="getImgUrl(activePhoto.img)"
                    :alt="activePhoto.title || 'Bilde som skal analyseres'"
                    class="lab-image"
                  />            

                  <div
                    v-if="lensVisible && showFindSporBox"
                    class="magnifier-cursor"
                    :style="{ left: `${lensX}%`, top: `${lensY}%` }"
                  >
                    🔍
                  </div>            

                  <div
                    v-if="feedbackMessage && showFindSporBox"
                    class="click-feedback"
                    :class="{ positive: feedbackIsPositive }"
                  >
                    {{ feedbackMessage }}
                  </div>            

                  <div v-if="activeHint && showFindSporBox" class="hint-popup">
                    <h4>🔍 {{ activeHint.label }}</h4>
                    <p>{{ activeHint.hint }}</p>
                  </div>
                </div>            

                <button
                  class="nav-arrow right"
                  :disabled="activePhotoIndex === photoContent.length - 1"
                  @click="goToNextPhoto"
                  aria-label="Neste bilde"
                >
                  ›
                </button>
              </article>
            </div>            

            <section class="bottom-panels">
              <div
                v-if="showFindSporBox"
                class="panel-card bottom-panel"
              >
                <h3>🔍 Finn spor</h3>
                <p class="panel-text">
                  Beveg lupen over bildet og trykk der du tror noe ser rart
                  eller viktig ut.
                </p>            

                <ul class="clue-list">
                  <li
                    v-for="zone in activePhoto.clueZones || []"
                    :key="zone.id"
                    :class="{ found: isZoneFound(zone.id) }"
                  >
                    <span class="clue-status">
                      {{ isZoneFound(zone.id) ? '✅' : '⬜' }}
                    </span>
                    {{ zone.label }}
                  </li>
                </ul>            

                <p class="spot-counter">
                  Fant spor: {{ currentFoundCount }} /
                  {{ currentRequiredClueCount }}
                </p>
              </div>            

              <div
                class="panel-card bottom-panel answer-panel"
                :class="{ 'full-width': !showFindSporBox }"
              >
                <h3>🏁 Gi svar</h3>            

                <div class="answer-group">
                  <p class="answer-title">Hva tror du bildet er?</p>
                  <div class="option-list">
                    <button
                      v-for="option in getTypeOptions(activePhoto)"
                      :key="option.text"
                      class="option-button"
                      :class="{ selected: isTypeSelected(option.text) }"
                      @click="handleSelectType(option.text)"
                    >
                      {{ option.text }}
                    </button>
                  </div>
                </div>            

                <div class="answer-group">
                  <p class="answer-title">Hvorfor?</p>
                  <div class="option-list">
                    <button
                      v-for="option in getReasonOptions(activePhoto)"
                      :key="option.text"
                      class="option-button reason-button"
                      :class="{ selected: isReasonSelected(option.text) }"
                      @click="handleSelectReason(option.text)"
                    >
                      {{ option.text }}
                    </button>
                  </div>
                </div>
              </div>
            </section>

            <div class="carousel-footer">
              <div class="dots">
                <button
                  v-for="(_, index) in photoContent"
                  :key="index"
                  class="dot-button"
                  :class="{
                    active: activePhotoIndex === index,
                    answered: isPhotoReady(index)
                  }"
                  @click="goToPhoto(index)"
                >
                  {{ index + 1 }}
                </button>
              </div>

              <div class="footer-actions">
                <button
                  class="secondary-nav-button"
                  :disabled="activePhotoIndex === 0"
                  @click="goToPreviousPhoto"
                >
                  Forrige
                </button>

                <button
                  v-if="activePhotoIndex < photoContent.length - 1"
                  class="primary-nav-button"
                  @click="goToNextPhoto"
                >
                  Neste bilde
                </button>

                <button
                  v-else
                  class="check-button"
                  @click="handleCheckAnswer"
                  :disabled="levelStore.isLoading || !allPhotosReady"
                >
                  {{ levelStore.isLoading ? 'Henter...' : 'Sjekk svar' }}
                </button>
              </div>
            </div>

            <p class="answer-status" v-if="!allPhotosReady">
              <template v-if="isFinalLevel">
                Velg både type og grunn for alle bildene.
              </template>
              <template v-else>
                Du må finne minst ett spor og velge både type og grunn for alle bildene.
              </template>
            </p>
          </section>
        </template>

        <div v-else-if="levelStore.isLoading" class="loading">
          <div class="spinner"></div>
          <p>Laster oppgaver...</p>
        </div>
      </div>

      <IntroPopup
        :visible="showIntroPopup"
        :title="levelStore.introNote?.title || ''"
        :text="levelStore.introNote?.text || ''"
        :img="levelStore.introNote?.img || ''"
        button-color="#3498db"
        @start="showIntroPopup = false"
      />

      <TaskResultPopup
        :visible="showPopup"
        :is-correct="isCorrect"
        :title="isCorrect ? 'Bra observert!' : 'Noe er feil...'"
        :subtitle="popupSubtitle"
        :main-text="
          isCorrect
            ? 'Du undersøkte bildene og begrunnet svaret ditt. Det er slik en ekte bilde-detektiv jobber.'
            : ''
        "
        :tip-text="!isCorrect ? levelStore.currentLevel?.explanation : ''"
        :note-text="isCorrect ? 'Ny kunnskap er lagt til i notatblokken!' : ''"
        :primary-button-text="
          isCorrect
            ? currentLevelNumber < totalLevels
              ? 'Neste nivå'
              : 'Til kartet'
            : 'Prøv på nytt'
        "
        :secondary-button-text="'Til kartet'"
        @primary="handlePrimaryAction"
        @secondary="goToMap"
      />
    </div>
  </section>
</template>

<style scoped>
.profile-page.photographer-view {
  min-height: 100vh;
  background:
    radial-gradient(circle at top left, rgba(47, 128, 237, 0.15), transparent 28%),
    linear-gradient(180deg, #e7f5ff 0%, #dff1ff 100%);
}

.game-page {
  padding: 8px 16px 130px;
}

.content-wrapper {
  max-width: 1180px;
  margin: 0 auto;
}

.lab-shell {
  margin-top: 12px;
  background: rgba(11, 18, 32, 0.96);
  color: white;
  border-radius: 22px;
  padding: 14px;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.18);
}

.lab-top-row {
  display: flex;
  justify-content: space-between;
  gap: 14px;
  align-items: flex-start;
  margin-bottom: 12px;
}

.lab-kicker {
  margin: 0 0 4px;
  color: #93c5fd;
  font-weight: 800;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  font-size: 0.68rem;
}

.lab-top-row h2 {
  margin: 0 0 8px;
  font-size: 1.75rem;
}

.lab-description {
  margin: 0;
  max-width: 760px;
  line-height: 1.5;
  color: #dbeafe;
  font-size: 1.08rem;
}

.lab-progress-card {
  min-width: 88px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.18);
  border-radius: 14px;
  padding: 9px 12px;
  text-align: center;
}

.lab-progress-card span {
  display: block;
  color: #bfdbfe;
  font-size: 0.75rem;
}

.lab-progress-card strong {
  display: block;
  margin-top: 2px;
  font-size: 1.1rem;
}

.top-guide {
  margin-bottom: 14px;
  background: rgba(255, 255, 255, 0.075);
  border: 1px solid rgba(255, 255, 255, 0.14);
  border-radius: 16px;
  padding: 10px 12px;
}

.top-guide summary {
  cursor: pointer;
  color: #fde68a;
  font-weight: 800;
  font-size: 1.08rem;
  list-style: none;
}

.top-guide summary::-webkit-details-marker {
  display: none;
}

.top-guide summary::after {
  content: ' ▾';
  color: #93c5fd;
}

.top-guide[open] summary::after {
  content: ' ▴';
}

.guide-content {
  margin-top: 12px;
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.mini-guide-card {
  background: rgba(255, 255, 255, 0.055);
  border-radius: 14px;
  padding: 12px 14px;
}

.mini-guide-card h4 {
  margin: 0 0 8px;
  font-size: 1rem;
  color: #fde68a;
}

.mini-guide-card ul {
  margin: 0;
  padding-left: 18px;
  display: grid;
  gap: 6px;
  color: #e5efff;
}

.mini-guide-card li {
  font-size: 0.92rem;
  line-height: 1.4;
}

.lab-layout {
  display: grid;
}

.lab-layout.final-layout {
  display: block;
}

.image-lab-card {
  position: relative;
  border-radius: 18px;
  overflow: hidden;
  background: #111827;
  border: 1px solid rgba(255, 255, 255, 0.14);
  padding: 12px;
}

.image-stage {
  position: relative;
  width: 100%;
  aspect-ratio: 16 / 10;
  min-height: 460px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: none;
  background: #0f172a;
  border-radius: 16px;
  overflow: hidden;
}

.image-stage.no-lens {
  cursor: default;
}

.lab-image {
  width: 100%;
  height: 100%;
  object-fit: contain;
  display: block;
  user-select: none;
}

.nav-arrow {
  position: absolute;
  top: 50%;
  z-index: 8;
  transform: translateY(-50%);
  width: 46px;
  height: 64px;
  border: none;
  border-radius: 999px;
  background: rgba(15, 23, 42, 0.72);
  color: white;
  font-size: 2.4rem;
  line-height: 1;
  cursor: pointer;
  transition: 0.2s ease;
}

.nav-arrow:hover:not(:disabled) {
  background: rgba(47, 128, 237, 0.88);
}

.nav-arrow:disabled {
  opacity: 0.25;
  cursor: not-allowed;
}

.nav-arrow.left {
  left: 20px;
}

.nav-arrow.right {
  right: 20px;
}

.magnifier-cursor {
  position: absolute;
  transform: translate(-50%, -50%);
  width: 52px;
  height: 52px;
  border-radius: 50%;
  background: rgba(250, 204, 21, 0.94);
  border: 3px solid rgba(255, 255, 255, 0.95);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.3rem;
  pointer-events: none;
  z-index: 6;
  box-shadow: 0 8px 18px rgba(0, 0, 0, 0.25);
}

.click-feedback {
  position: absolute;
  top: 14px;
  left: 14px;
  z-index: 7;
  background: rgba(127, 29, 29, 0.9);
  color: white;
  border-radius: 11px;
  padding: 8px 12px;
  font-weight: 800;
  font-size: 0.85rem;
  border: 1px solid rgba(255, 255, 255, 0.18);
}

.click-feedback.positive {
  background: rgba(21, 128, 61, 0.92);
}

.hint-popup {
  position: absolute;
  left: 14px;
  bottom: 14px;
  max-width: 310px;
  z-index: 7;
  background: rgba(15, 23, 42, 0.94);
  border: 1px solid rgba(147, 197, 253, 0.5);
  border-radius: 14px;
  padding: 12px;
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.28);
}

.hint-popup h4 {
  margin: 0 0 6px;
  color: #fde68a;
  font-size: 0.95rem;
}

.hint-popup p {
  margin: 0;
  line-height: 1.4;
  color: #e5efff;
  font-size: 0.85rem;
}

.analysis-panel {
  display: grid;
  gap: 10px;
}

.panel-card {
  background: rgba(255, 255, 255, 0.075);
  border: 1px solid rgba(255, 255, 255, 0.14);
  border-radius: 16px;
  padding: 14px;
}

.panel-card h3 {
  margin: 0 0 10px;
  color: #fde68a;
  font-size: 1.15rem;
}

.panel-text {
  margin: 0 0 10px;
  color: #dbeafe;
  line-height: 1.45;
  font-size: 0.96rem;
}

.clue-list {
  margin: 0;
  padding: 0;
  list-style: none;
  display: grid;
  gap: 7px;
}

.clue-list li {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #f3f4f6;
  padding: 9px 10px;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.05);
  font-size: 0.95rem;
}

.clue-list li.found {
  background: rgba(34, 197, 94, 0.18);
}

.clue-status {
  width: 22px;
  text-align: center;
}

.spot-counter {
  margin: 12px 0 0;
  font-weight: 700;
  color: #93c5fd;
  font-size: 1rem;
}

.answer-group + .answer-group {
  margin-top: 14px;
}

.answer-title {
  margin: 0 0 10px;
  color: #dbeafe;
  font-weight: 700;
  font-size: 1rem;
}

.option-list {
  display: grid;
  gap: 10px;
}

.option-button {
  width: 100%;
  min-height: 48px;
  border: 2px solid rgba(147, 197, 253, 0.32);
  background: rgba(255, 255, 255, 0.08);
  color: white;
  border-radius: 12px;
  padding: 10px 13px;
  text-align: left;
  font-size: 0.96rem;
  font-weight: 700;
  line-height: 1.35;
  white-space: normal;
  overflow-wrap: break-word;
  display: flex;
  align-items: center;
  cursor: pointer;
  transition: 0.2s ease;
}

.bottom-panels {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-top: 16px;
  align-items: start;
}

.bottom-panel {
  min-height: 100%;
}

.answer-panel.full-width {
  grid-column: 1 / -1;
}

.option-button:hover {
  border-color: #93c5fd;
  background: rgba(59, 130, 246, 0.22);
}

.option-button.selected {
  background: #2f80ed;
  border-color: #93c5fd;
  box-shadow: 0 0 0 3px rgba(147, 197, 253, 0.24);
}

.reason-button {
  min-height: 50px;
  font-size: 0.92rem;
  line-height: 1.35;
  align-items: flex-start;
  padding-top: 10px;
  padding-bottom: 10px;
}

.carousel-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 14px;
  margin-top: 12px;
}

.dots {
  display: flex;
  gap: 7px;
}

.dot-button {
  width: 34px;
  height: 34px;
  border-radius: 999px;
  border: 2px solid rgba(255, 255, 255, 0.25);
  background: rgba(255, 255, 255, 0.08);
  color: white;
  font-weight: 800;
  cursor: pointer;
}

.dot-button.active {
  background: #2f80ed;
  border-color: #93c5fd;
}

.dot-button.answered:not(.active) {
  background: rgba(34, 197, 94, 0.85);
  border-color: rgba(187, 247, 208, 0.9);
}

.footer-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

.secondary-nav-button,
.primary-nav-button,
.check-button {
  border: none;
  border-radius: 999px;
  padding: 11px 20px;
  font-size: 0.92rem;
  font-weight: 800;
  cursor: pointer;
  transition: 0.2s ease;
}

.secondary-nav-button {
  background: rgba(255, 255, 255, 0.16);
  color: white;
}

.primary-nav-button,
.check-button {
  background: #2f80ed;
  color: white;
}

.secondary-nav-button:disabled,
.check-button:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.answer-status {
  margin: 10px 0 0;
  color: #bfdbfe;
  text-align: center;
  font-weight: 700;
  font-size: 0.9rem;
}

.loading {
  min-height: 55vh;
  display: grid;
  place-items: center;
  gap: 12px;
}

.spinner {
  width: 44px;
  height: 44px;
  border: 5px solid rgba(47, 128, 237, 0.2);
  border-top-color: #2f80ed;
  border-radius: 50%;
  animation: spin 0.9s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

@media (max-width: 1100px) {
  .guide-content {
    grid-template-columns: 1fr;
  }

  .bottom-panels {
    grid-template-columns: 1fr;
  }

  .answer-panel.full-width {
    grid-column: auto;
  }

  .image-stage {
    min-height: 380px;
    aspect-ratio: 4 / 3;
  }
}

@media (max-width: 700px) {
  .game-page {
    padding: 8px 12px 120px;
  }

  .lab-shell {
    padding: 12px;
    border-radius: 20px;
  }

  .lab-top-row,
  .carousel-footer {
    flex-direction: column;
    align-items: stretch;
  }

  .footer-actions {
    justify-content: center;
    flex-wrap: wrap;
  }

  .image-stage {
    min-height: 280px;
    aspect-ratio: 4 / 3;
  }

  .hint-popup {
    max-width: calc(100% - 28px);
  }

  .nav-arrow {
    width: 38px;
    height: 54px;
    font-size: 2.1rem;
  }

  .mini-guide-card li,
  .panel-text,
  .option-button,
  .reason-button {
    font-size: 0.9rem;
  }
}
</style>