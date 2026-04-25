<script setup lang="ts">
import { ref, computed, onMounted } from "vue";
import { useRouter } from "vue-router";
import MainLayout from "@/view/layouts/MainLayout.vue";
import GameHeader from "@/components/game/GameHeader.vue";
import TaskResultPopup from "@/components/game/TaskResultPopup.vue";
import { usePhotographerStore } from '@/stores/photographerStore'

const router = useRouter();
const photographerStore = usePhotographerStore();

const showPopup = ref(false);
const showIntroPopup = ref(true);
const isCorrect = ref(false);
const selectedAnswers = ref<Record<string, string>>({});

const currentLevel = ref(1);
const totalLevels = 3;

const currentTask = computed(() => photographerStore.currentTask);

const allAnswersSelected = computed(() => {
  if (!currentTask.value) return false;

  return currentTask.value.cards.every(
    (card) => !!selectedAnswers.value[card.id]
  );
});

onMounted(async () => {
    await photographerStore.fetchIntroNote();
    await photographerStore.fetchTask(currentLevel.value);
    showIntroPopup.value = true;
});

const closeIntroPopup = () => {
  showIntroPopup.value = false;
};

const handleSelectOption = (cardId: string, option: string) => {
  selectedAnswers.value[cardId] = option;
};

const isSelected = (cardId: string, option: string) => {
  return selectedAnswers.value[cardId] === option;
};

const handleCheckAnswer = () => {
  if (!currentTask.value || !allAnswersSelected.value) return;

  const allCorrect = currentTask.value.cards.every(
    (card) => selectedAnswers.value[card.id] === card.correctOption
  );

  isCorrect.value = allCorrect;
  showPopup.value = true;
};

const handlePrimaryAction = async () => {
  if (isCorrect.value) {
    if (currentLevel.value < totalLevels) {
      currentLevel.value++;
      showPopup.value = false;
      selectedAnswers.value = {};
      await photographerStore.fetchTask(currentLevel.value);
    } else {
      router.push('/pupilGameMap');
    }
  } else {
    showPopup.value = false;
  }
};

const goToMap = () => {
  router.push('/pupilGameMap');
};
</script>

<template>
  <MainLayout>
    <div class="game-page">
      <div class="content-wrapper">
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
            <button class="check-button" 
            :disabled="!allAnswersSelected"
            @click="handleCheckAnswer"
            >
              Sjekk svar
            </button>
          </div>
        </template>

        <div v-else class="loading">
          Laster oppgave...
        </div>
      </div>

      <div v-if="showIntroPopup && photographerStore.introNote" class="intro-popup-overlay">
         <div class="intro-popup-card">
           <h2 class="intro-popup-title">{{ photographerStore.introNote.title }}</h2>
           <p class="intro-popup-text">{{ photographerStore.introNote.text }}</p>
           
           <button class="intro-popup-button" @click="closeIntroPopup">
             Start oppdrag
           </button>
         </div>
      </div>

      <TaskResultPopup
        :visible="showPopup"
        :is-correct="isCorrect"
        :title="isCorrect ? currentTask?.successTitle ?? '' : currentTask?.errorTitle ?? ''"
        :subtitle="isCorrect ? currentTask?.successSubtitle ?? '' : currentTask?.errorSubtitle ?? ''"
        :main-text="isCorrect ? currentTask?.successMainText ?? '' : ''"
        :tip-text="!isCorrect ? currentTask?.errorTipText ?? '' : ''"
        :note-text="currentTask?.noteText ?? ''"
        :primary-button-text="isCorrect ? (currentLevel < totalLevels ? 'Neste nivå' : 'Til kartet') : 'Prøv på nytt'"
        :secondary-button-text="isCorrect && currentLevel === totalLevels ? undefined : 'Tilbake til kartet'"
        @primary="handlePrimaryAction"
        @secondary="goToMap"
      />
    </div>
  </MainLayout>
</template>

<style scoped>
.game-page {
  min-height: 100vh;
  padding: 8px 16px 150px;
  box-sizing: border-box;
  position: relative;
}

.content-wrapper {
  max-width: 1050px;
  margin: 0 auto;
}

.cards-grid {
  display: grid;
  justify-content: center;
  gap: 28px;
  padding: 0px 12px 12px;
  align-items: start;
}

.cards-grid.two-cards {
  grid-template-columns: repeat(2, 260px);
}

.cards-grid.three-cards {
  grid-template-columns: repeat(3, 220px);
}

.photo-card {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.photo-image {
  width: 100%;
  max-width: 210px;
  aspect-ratio: 1 / 1;
  object-fit: cover;
  border: 3px solid var(--color-card-border-blue);
  border-radius: 16px;
  background: var(--color-card-background);
  display: block;
}

.options-list {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-top: 12px;
}

.option-button {
  border: none;
  background: var(--color-surface-light);
  border-radius: 999px;
  padding: 10px 14px;
  text-align: center;
  font-size: 15px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.option-button:hover {
  background: var(--color-surface-light);
}

.option-button.selected {
  background: var(--color-option-selected);
  color: white;
  font-weight: 600;
  transform: scale(1.02);
}

.button-box {
  display: flex;
  justify-content: center;
  margin-top: 14px;
}

.check-button {
  background-color: var(--color-primary-blue);
  border: 2px solid var(--color-primary-blue-dark);
  color: white;
  border-radius: 14px;
  padding: 10px 28px;
  font-weight: 600;
  font-size: 15px;
  cursor: pointer;
  transition: 0.2s;
}

.check-button:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

.check-button:hover {
  background-color: var(--color-primary-blue-hover);
}

.loading {
  text-align: center;
  margin-top: 40px;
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
  border: 4px solid var(--color-primary-blue);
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
  background: var(--color-primary-blue);
  border: 2px solid var(--color-primary-blue-dark);
  color: white;
  border-radius: 14px;
  padding: 12px 24px;
  font-weight: 700;
  cursor: pointer;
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
