<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useLevelStore } from '@/stores/levelStore.ts'
import { useGameStore } from '@/stores/gameStore'
import GameHeader from '@/components/game/GameHeader.vue'
import TaskResultPopup from '@/components/game/TaskResultPopup.vue'
import IntroPopup from '@/components/game/IntroNotePopup.vue'
import { useHelpStore } from '@/stores/helpStore'

const levelStore = useLevelStore()
const gameStore = useGameStore()
const helpStore = useHelpStore()
const router = useRouter()

const showPopup = ref(false)
const showIntroPopup = ref(false)
const isCorrect = ref(false)
const selectedArticleIndex = ref<number | null>(null)

const currentLevelNumber = ref(1)
const totalLevels = 3

const locationId = 0
const STOP_POINT_INDEX = 0
const isSubmitting = ref(false)
const isReplayMode = ref(false)

onMounted(async () => {
  await gameStore.loadProgress()

  isReplayMode.value = gameStore.isStopPointCompleted(STOP_POINT_INDEX)
  currentLevelNumber.value = isReplayMode.value
    ? 1
    : gameStore.getCurrentTaskNumber(STOP_POINT_INDEX, 1)

  await levelStore.fetchIntroNote(locationId)
  
  if (levelStore.introNote) {
    showIntroPopup.value = true
  
    helpStore.setHelpContent({
      title: levelStore.introNote.title,
      text: levelStore.introNote.text,
      img: levelStore.introNote.img,
      buttonColor: '#8BEB75',
    })
  }
  await levelStore.fetchLevel(locationId, currentLevelNumber.value)
})

const getCategory = (index: number) => {
  return index === 0 ? 'AKTUELT' : 'NYHETER'
}

const handleCheckAnswer = () => {
  if (selectedArticleIndex.value === null || !levelStore.currentLevel) return
  const articles = levelStore.currentLevel.content as any[]
  const chosen = articles[selectedArticleIndex.value]

  if (chosen) {
    isCorrect.value = chosen.isCorrect
    showPopup.value = true
  }
}

const goToNextLevelOrMap = async () => {
  if (currentLevelNumber.value < totalLevels) {
    currentLevelNumber.value++
    showPopup.value = false
    selectedArticleIndex.value = null
    await levelStore.fetchLevel(locationId, currentLevelNumber.value)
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
      selectedArticleIndex.value = null
      await levelStore.fetchLevel(locationId, currentLevelNumber.value)
    } else {
      router.replace('/pupil/game-map')
    }
  } finally {
    isSubmitting.value = false
  }
}

const handleSecondaryAction = async () => {
  if (isSubmitting.value) return
  isSubmitting.value = true

  try {
    if (!isReplayMode.value) {
      const taskNumberToSubmit = gameStore.getCurrentTaskNumber(
        STOP_POINT_INDEX,
        currentLevelNumber.value,
      )
      await gameStore.submitTask(STOP_POINT_INDEX, taskNumberToSubmit, true)
    }
  } finally {
    isSubmitting.value = false
  }

  router.replace('/pupil/game-map')
}
</script>

<template>
  <section class="news-page">
    <template
      v-if="levelStore.currentLevel && levelStore.currentLevel.taskType === 'ARTICLE_CHOICE'"
    >
      <GameHeader
        title="Nyhetskvartalet"
        :level="currentLevelNumber"
        :totalLevels="totalLevels"
        color="#8BEB75"
        :desc="levelStore.currentLevel.description || 'Hvilken av disse sakene er en ekte nyhet?'"
      />

      <div class="articles-grid">
        <article
          v-for="(article, i) in levelStore.currentLevel.content as any[]"
          :key="i"
          class="newspaper-card"
          :class="{ selected: selectedArticleIndex === i }"
          @click="selectedArticleIndex = i"
        >
          <div class="article-meta">
            <span class="category-tag">{{ getCategory(i) }}</span>
            <span class="timestamp">I dag, 09:12</span>
          </div>

          <div class="article-body">
            <h3 class="article-title">{{ article.title }}</h3>
            <div class="divider"></div>
            <p class="article-text">{{ article.text }}</p>

            <div class="article-footer" v-if="article.source">
              <span class="author">Av: Redaksjonen</span>
              <span class="source-link">Kilde: {{ article.source }}</span>
            </div>
          </div>

          <div class="selection-indicator">
            {{ selectedArticleIndex === i ? 'Valgt' : 'Velg denne' }}
          </div>
        </article>
      </div>

      <div class="button-box">
        <button
            class="check-button"
            :disabled="selectedArticleIndex === null || showPopup || levelStore.isLoading || isSubmitting"
            @click="handleCheckAnswer"
        >
          Sjekk svar
        </button>
      </div>
    </template>

    <div v-else-if="levelStore.isLoading" class="loading">
      <div class="spinner"></div>
      <p>Henter dagens nyheter...</p>
    </div>

    <IntroPopup
      :visible="showIntroPopup"
      :title="levelStore.introNote?.title || ''"
      :text="levelStore.introNote?.text || ''"
      :img="levelStore.introNote?.img || ''"
      button-color="#8BEB75"
      @start="showIntroPopup = false"
    />

    <TaskResultPopup
      :visible="showPopup"
      :is-correct="isCorrect"
      :title="isCorrect ? 'Helt rett!' : 'Ikke helt...'"
      :subtitle="isCorrect ? 'Du avslørte den ekte nyheten!' : 'Denne nyheten var nok falsk.'"
      :tip-text="!isCorrect ? levelStore.currentLevel?.explanation : ''"
      :primary-button-text="
        isCorrect
          ? currentLevelNumber < totalLevels
            ? 'Neste nivå'
            : 'Til kartet'
          : 'Prøv på nytt'
      "
      :secondary-button-text="isCorrect && currentLevelNumber < totalLevels ? 'Tilbake til kartet' : undefined"
      @primary="handlePrimaryAction"
      @secondary="handleSecondaryAction"
    />
  </section>
</template>

<style scoped>
.news-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #e7ffdf;
  overflow: hidden;
  padding-bottom: 130px;
}

.articles-grid {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 30px;
  padding: 40px 20px;
}

.newspaper-card {
  background: #fff;
  width: 380px;
  min-height: 450px;
  display: flex;
  flex-direction: column;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.05);
  border: 1px solid #ddd;
  transition: all 0.3s ease;
  cursor: pointer;
  overflow: hidden;
}

.newspaper-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
}

.newspaper-card.selected {
  border: 3px solid #64dd17;
  transform: scale(1.02);
}

.article-meta {
  padding: 12px 20px;
  background: #fcfcfc;
  border-bottom: 1px solid #eee;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.category-tag {
  color: #d32f2f;
  font-weight: 800;
  font-size: 0.75rem;
  letter-spacing: 1px;
}

.timestamp {
  font-size: 0.7rem;
  color: #888;
}

.article-body {
  padding: 25px;
  flex-grow: 1;
}

.article-title {
  font-family: 'Georgia', serif;
  font-size: 1.2rem;
  line-height: 1.2;
  color: #1a1a1a;
  margin-bottom: 15px;
}

.divider {
  width: 50px;
  height: 3px;
  background: #1a1a1a;
  margin-bottom: 15px;
}

.article-text {
  font-family: 'Helvetica Neue', Arial, sans-serif;
  font-size: 1rem;
  line-height: 1.6;
  color: #444;
  margin-bottom: 20px;
}

.article-footer {
  margin-top: auto;
  padding-top: 15px;
  border-top: 1px dashed #ccc;
  display: flex;
  flex-direction: column;
  font-size: 0.8rem;
  color: #666;
}

.selection-indicator {
  background: #f8f9fa;
  text-align: center;
  padding: 10px;
  font-size: 0.8rem;
  font-weight: bold;
  text-transform: uppercase;
  color: #999;
}

.selected .selection-indicator {
  background: #8beb75;
  color: white;
}

.button-box {
  display: flex;
  justify-content: center;
  margin-bottom: 50px;
}

.check-button {
  background-color: #8beb75;
  color: white;
  border: none;
  border-radius: 50px;
  position: sticky;
  bottom: 20px;
  padding: 15px 60px;
  font-size: 1.1rem;
  font-weight: bold;
  box-shadow: 0 4px 15px rgba(100, 221, 23, 0.3);
  cursor: pointer;
  transition: all 0.2s;
}

.check-button:hover:not(:disabled) {
  background-color: #8beb75;
  transform: translateY(-2px);
}

.check-button:disabled {
  background-color: #e0e0e0;
  color: #9e9e9e;
  box-shadow: none;
  cursor: not-allowed;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #8beb75;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 10px;
}

@keyframes spin {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}
</style>
