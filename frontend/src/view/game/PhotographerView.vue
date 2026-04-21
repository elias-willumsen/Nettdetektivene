<script setup lang="ts">
import { ref, computed } from "vue";
import { useRouter } from "vue-router";
import MainLayout from "@/view/layouts/MainLayout.vue";
import GameHeader from "@/components/game/GameHeader.vue";
import TaskResultPopup from "@/components/game/TaskResultPopup.vue";
import { photographerTasks} from '@/stores/photographerTasks.ts'

const router = useRouter()

const showPopup = ref(false)
const isCorrect = ref(false)
const selectedAnswers = ref<Record<string, string>>({})

const currentLevel = ref(1)
const totalLevels = 3

const currentTask = computed(() =>
  photographerTasks.find((task) => task.level === currentLevel.value)
)

const handleSelectOption = (cardId: string, option: string) => {
  selectedAnswers.value[cardId] = option
}

const isSelected = (cardId: string, option: string) => {
  return selectedAnswers.value[cardId] === option
}

const handleCheckAnswer = () => {
  if (!currentTask.value) return

  const allAnswered = currentTask.value.cards.every(
    (card) => selectedAnswers.value[card.id]
  )

  if (!allAnswered) {
    isCorrect.value = false
    showPopup.value = true
    return
  }

  const allCorrect = currentTask.value.cards.every(
    (card) => selectedAnswers.value[card.id] === card.correctOption
  )

  isCorrect.value = allCorrect
  showPopup.value = true
}

const handlePrimaryAction = () => {
  if (isCorrect.value) {
    if (currentLevel.value < totalLevels) {
      currentLevel.value++
      showPopup.value = false
      selectedAnswers.value = {}
    } else {
      router.push('/pupilGameMap')
    }
  } else {
    showPopup.value = false
  }
}

const goToMap = () => {
  router.push('/pupilGameMap')
}

</script>

<template>
  <MainLayout>
    <template v-if="currentTask">
      <GameHeader
        title="Fotografen"
        :level="currentLevel"
        :totalLevels="totalLevels"
        :color="currentTask.color"
        :desc="currentTask.description"
        :textColor="'white'"
      />

      <div
        class="cards-grid"
        :class="{
          'two-cards': currentTask.cards.length === 2,
          'three-cards': currentTask.cards.length === 3
        }"
      >
        <div
          v-for="card in currentTask.cards"
          :key="card.id"
          class="photo-card"
        >
          <img
            :src="card.imageUrl"
            :alt="card.id"
            class="photo-image"
          />

          <div class="options-list">
            <button
              v-for="option in card.options"
              :key="option"
              class="option-button"
              :class="{ selected: isSelected(card.id, option) }"
              @click="handleSelectOption(card.id, option)"
            >
              {{ option }}
            </button>
          </div>
        </div>
      </div>

      <div class="button-box">
        <button class="check-button" @click="handleCheckAnswer">
          Sjekk svar
        </button>
      </div>
    </template>

    <div v-else class="loading">
      Laster oppgave...
    </div>

    <TaskResultPopup
      :visible="showPopup"
      :is-correct="isCorrect"
      :title="isCorrect ? currentTask?.successTitle ?? 'Helt rett!' : currentTask?.errorTitle ?? 'Ikke helt...'"
      :subtitle="isCorrect ? currentTask?.successSubtitle ?? '' : currentTask?.errorSubtitle ?? 'Du må velge ett alternativ under hvert bilde.'"
      :main-text="isCorrect ? currentTask?.successMainText ?? '' : ''"
      :tip-text="!isCorrect ? currentTask?.errorTipText ?? 'Prøv igjen.' : ''"
      :note-text="currentTask?.noteText ?? ''"
      :primary-button-text="isCorrect ? (currentLevel < totalLevels ? 'Neste nivå' : 'Til kartet') : 'Prøv på nytt'"
      secondary-button-text="Tilbake til kartet"
      @primary="handlePrimaryAction"
      @secondary="goToMap"
    />
  </MainLayout>
</template>

<style scoped>

.cards-grid {
  display: grid;
  justify-content: center;
  gap: 60px;
  padding: 30px;
}

.cards-grid.two-cards {
  grid-template-columns: repeat(2, minmax(280px, 360px));
}

.cards-grid.three-cards {
  grid-template-columns: repeat(3, minmax(220px, 320px));
}

.photo-card {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.photo-image {
  width: 100%;
  max-width: 280px;
  aspect-ratio: 1 / 1;
  object-fit: cover;
  border-radius: 16px;
  border: 3px solid #5c92d1;
  box-shadow: 0 8px 18px rgba(0,0,0,0.12);
  background: #f4f6fb;
}

.options-list {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-top: 18px;
}

.option-button {
  border: none;
  background: #eef1f7;
  border-radius: 999px;
  padding: 14px 18px;
  text-align: center;
  font-size: 15px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.option-button:hover {
  background: #dde6f5;
}

.option-button.selected {
  background: #5c92d1;
  color: white;
  font-weight: 600;
  transform: scale(1.03);
}

.button-box {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.check-button {
  background: #5c92d1;
  color: white;
  border: none;
  border-radius: 14px;
  padding: 14px 42px;
  font-weight: 600;
  font-size: 16px;
  cursor: pointer;
  transition: 0.2s;
}

.check-button:hover {
  background: #4a7db8;
}

.loading {
  text-align: center;
  margin-top: 40px;
}

@media (max-width: 1100px) {
  .cards-grid.two-cards,
  .cards-grid.three-cards {
    grid-template-columns: 1fr;
  }

  .photo-card {
    max-width: 360px;
    margin: 0 auto;
  }
}
</style>
