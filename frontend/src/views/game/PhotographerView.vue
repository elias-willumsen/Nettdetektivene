<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useLevelStore } from '@/stores/levelStore.ts'
import { useGameStore } from '@/stores/gameStore'
import GameHeader from '@/components/game/GameHeader.vue'
import TaskResultPopup from '@/components/game/TaskResultPopup.vue'
import IntroPopup from '@/components/game/IntroNotePopup.vue'
import { useHelpStore } from '@/stores/helpStore'

const router = useRouter()
const levelStore = useLevelStore()
const helpStore = useHelpStore()
const gameStore = useGameStore()

const showPopup = ref(false)
const showIntroPopup = ref(false)
const isCorrect = ref(false)
const selectedAnswers = ref<Record<number, string>>({})

const currentLevelNumber = ref(1)
const totalLevels = 3

const LOCATION_ID = 2
const STOP_POINT_INDEX = 1
const isSubmitting = ref(false)
const isReplayMode = ref(false)

const images = import.meta.glob<string>('@/assets/images/photographer/*.{png,jpg,jpeg,svg}', {
  eager: true,
  import: 'default',
})

const photoContent = computed(() => {
  if (levelStore.currentLevel?.taskType === 'IMAGE_AUTH') {
    return levelStore.currentLevel.content as any[]
  }
  return []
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
}

const closeIntroPopup = () => {
  showIntroPopup.value = false
}

const getImgUrl = (imagePath: string | undefined): string => {
  if (!imagePath) return ''
  const fileName = imagePath.split('/').pop() || ''
  const key = Object.keys(images).find((k) => k.includes(fileName))
  return (key ? images[key] : '') || ''
}

const handleSelectOption = (cardIndex: number, optionText: string) => {
  if (showPopup.value) return
  selectedAnswers.value[cardIndex] = optionText
}

const isSelected = (cardIndex: number, optionText: string) => {
  return selectedAnswers.value[cardIndex] === optionText
}

const handleCheckAnswer = () => {
  if (!photoContent.value.length) return

  const allAnswered = photoContent.value.every((_, index) => selectedAnswers.value[index])
  if (!allAnswered) return

  const allCorrect = photoContent.value.every((card, index) => {
    const selectedText = selectedAnswers.value[index]
    const option = card.options.find((o: any) => o.text === selectedText)
    return option?.isCorrect === true
  })

  isCorrect.value = allCorrect
  showPopup.value = true
}

const goToNextLevelOrMap = async () => {
  if (currentLevelNumber.value < totalLevels) {
    currentLevelNumber.value++
    showPopup.value = false
    selectedAnswers.value = {}
    await loadLevel()
    return
  }

  router.push('/pupil/game-map')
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
      selectedAnswers.value = {}
      await loadLevel()
    } else {
      router.push('/pupil/game-map')
    }
  } finally {
    isSubmitting.value = false
  }
}

const goToMap = () => {
  router.push('/pupil/game-map')
}

const popupSubtitle = computed(() => {
  if (isCorrect.value) {
    return currentLevelNumber.value === totalLevels
      ? 'Du har falkeblikk for detaljer!'
      : `Du fullførte nivå ${currentLevelNumber.value} av ${totalLevels}.`
  }

  return 'Se nøye på detaljene og prøv igjen.'
})
</script>

<template>
  <section class="profile-page photographer-view">
    <div class="game-page">
      <div class="content-wrapper">
        <template
          v-if="levelStore.currentLevel && levelStore.currentLevel.taskType === 'IMAGE_AUTH'"
        >
          <GameHeader
            title="Fotografen"
            :level="currentLevelNumber"
            :totalLevels="totalLevels"
            color="#3498db"
            :desc="levelStore.currentLevel.description || 'Analyser bildene'"
            :textColor="'white'"
          />

          <div
            class="cards-grid"
            :class="{
              'two-cards': photoContent.length === 2,
              'three-cards': photoContent.length === 3,
            }"
          >
            <div v-for="(item, cardIndex) in photoContent" :key="cardIndex" class="photo-card">
              <div class="image-wrapper">
                <img :src="getImgUrl(item.img)" :alt="'Bilde ' + cardIndex" class="photo-image" />
              </div>

              <div class="options-list">
                <button
                  v-for="(option, optIndex) in item.options"
                  :key="optIndex"
                  class="option-button"
                  :class="{ selected: isSelected(cardIndex, option.text) }"
                  @click="handleSelectOption(cardIndex, option.text)"
                >
                  {{ option.text }}
                </button>
              </div>
            </div>
          </div>

          <div class="button-box">
            <button
                class="check-button"
                @click="handleCheckAnswer"
                :disabled="levelStore.isLoading || isSubmitting || Object.keys(selectedAnswers).length < photoContent.length"
            >
              {{ levelStore.isLoading ? 'Henter...' : 'Sjekk svar' }}
            </button>
          </div>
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
        :title="isCorrect ? 'Riktig!' : 'Noe er feil...'"
        :subtitle="popupSubtitle"
        :tip-text="!isCorrect ? levelStore.currentLevel?.explanation : ''"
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
  background: #e1f5fe;
}

.game-page {
  padding: 8px 16px 150px;
}

.content-wrapper {
  max-width: 1100px;
  margin: 0 auto;
}

.cards-grid {
  display: grid;
  justify-content: center;
  gap: 24px;
  padding: 20px 0;
}

.cards-grid.two-cards {
  grid-template-columns: repeat(2, minmax(280px, 350px));
}

.cards-grid.three-cards {
  grid-template-columns: repeat(3, minmax(240px, 300px));
}

.photo-card {
  display: flex;
  flex-direction: column;
  background: white;
  padding: 15px;
  border-radius: 20px;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.08);
}

.image-wrapper {
  width: 100%;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 15px;
}

.photo-image {
  width: 100%;
  aspect-ratio: 1 / 1;
  object-fit: cover;
  display: block;
}

.options-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.option-button {
  width: 100%;
  background: #f1f9ff;
  border: 2px solid #3498db;
  color: #2980b9;
  border-radius: 12px;
  padding: 12px;
  font-size: 0.95rem;
  cursor: pointer;
  transition: all 0.2s;
}

.option-button.selected {
  background: #3498db;
  color: white;
}

.button-box {
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  margin-top: 14px;
}

.check-button {
  display: block;
  margin: 0 auto;
  background: #3498db;
  color: white;
  border: none;
  border-radius: 50px;
  padding: 15px 50px;
  font-size: 1.1rem;
  font-weight: bold;
  cursor: pointer;
}

.check-button:disabled {
  background: #ccc;
  cursor: not-allowed;
}

@media (max-width: 1100px) {
  .cards-grid.three-cards {
    grid-template-columns: repeat(2, minmax(220px, 280px));
  }
}

@media (max-width: 850px) {
  .cards-grid.two-cards,
  .cards-grid.three-cards {
    grid-template-columns: 1fr;
  }

  .photo-card {
    max-width: 360px;
    margin: 0 auto;
  }
}

@media (max-width: 600px) {
  .game-page {
    padding: 8px 12px 130px;
  }

  .cards-grid {
    gap: 20px;
    padding: 0 0 12px;
  }

  .photo-card {
    max-width: 300px;
  }

  .photo-image {
    max-width: 180px;
  }

  .option-button {
    font-size: 14px;
    padding: 10px 12px;
  }

  .check-button {
    width: 100%;
    max-width: 260px;
  }
}
</style>
