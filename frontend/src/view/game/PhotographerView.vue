<script setup lang="ts">
import { ref, computed, onMounted } from "vue";
import { useRouter } from "vue-router";
import { useLevelStore } from "@/stores/levelStore";
import GameHeader from "@/components/game/GameHeader.vue";
import TaskResultPopup from "@/components/game/TaskResultPopup.vue";

const router = useRouter()
const levelStore = useLevelStore()

const showPopup = ref(false)
const isCorrect = ref(false)
const selectedAnswers = ref<Record<number, string>>({})

const currentLevelNumber = ref(1)
const totalLevels = 3
const LOCATION_ID = 2;

const images = import.meta.glob<string>('@/assets/images/photographer/*.{png,jpg,jpeg,svg}', {
  eager: true,
  import: 'default'
});

const photoContent = computed(() => {
  if (levelStore.currentLevel?.taskType === 'IMAGE_AUTH') {
    return levelStore.currentLevel.content as any[];
  }
  return [];
})

onMounted(async () => {
  await loadLevel();
});

async function loadLevel() {
  await levelStore.fetchLevel(LOCATION_ID, currentLevelNumber.value);
}

const getImgUrl = (imagePath: string | undefined): string => {
  if (!imagePath) return '';

  const fileName = imagePath.split('/').pop();

  const key = Object.keys(images).find(k => k.includes(fileName || ''));

  if (key && images[key]) {
    return images[key];
  }

  console.warn("Bilde ikke funnet i assets:", fileName);
  return '';
};

const handleSelectOption = (cardIndex: number, optionText: string) => {
  if (showPopup.value) return;
  selectedAnswers.value[cardIndex] = optionText;
};

const isSelected = (cardIndex: number, optionText: string) => {
  return selectedAnswers.value[cardIndex] === optionText;
};

const handleCheckAnswer = () => {
  if (!photoContent.value.length) return;

  const allAnswered = photoContent.value.every((_, index) => selectedAnswers.value[index]);
  if (!allAnswered) return;

  const allCorrect = photoContent.value.every((card, index) => {
    const selectedText = selectedAnswers.value[index];
    const option = card.options.find((o: any) => o.text === selectedText);
    return option?.isCorrect === true;
  });

  isCorrect.value = allCorrect;
  showPopup.value = true;
};

const handlePrimaryAction = async () => {
  if (isCorrect.value) {
    if (currentLevelNumber.value < totalLevels) {
      currentLevelNumber.value++
      showPopup.value = false
      selectedAnswers.value = {}
      await loadLevel();
    } else {
      router.push('/pupil/temp-game-map');
    }
  } else {
    showPopup.value = false
  }
}

const goToMap = () => {
  router.push('/pupil/temp-game-map');
}
</script>

<template>
  <section class="profile-page">
    <div class="game-page">
      <div class="content-wrapper">
        <template v-if="levelStore.currentLevel && levelStore.currentLevel.taskType === 'IMAGE_AUTH'">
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
              'three-cards': photoContent.length === 3
            }"
          >
            <div
                v-for="(item, cardIndex) in photoContent"
                :key="cardIndex"
                class="photo-card"
            >
              <div class="image-wrapper">
                <img
                    :src="getImgUrl(item.img)"
                    :alt="'Bilde ' + cardIndex"
                    class="photo-image"
                />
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
                :disabled="levelStore.isLoading || Object.keys(selectedAnswers).length < photoContent.length"
            >
              {{ levelStore.isLoading ? 'Henter...' : 'Sjekk svar' }}
            </button>
          </div>
        </template>

        <div v-else-if="levelStore.isLoading" class="loading">
          Laster oppgaver...
        </div>
      </div>

      <TaskResultPopup
          :visible="showPopup"
          :is-correct="isCorrect"
          :title="isCorrect ? 'Helt rett!' : 'Ikke helt...'"
          :subtitle="isCorrect ? 'Du ser forskjellen på ekte og falskt!' : 'Noe stemmer ikke. Se etter merkelige detaljer!'"
          :tip-text="!isCorrect ? levelStore.currentLevel?.explanation : ''"
          :primary-button-text="isCorrect ? (currentLevelNumber < totalLevels ? 'Neste nivå' : 'Til kartet') : 'Prøv på nytt'"
          secondary-button-text="Tilbake til kartet"
          @primary="handlePrimaryAction"
          @secondary="goToMap"
      />
    </div>
  </section>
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
  grid-template-columns: repeat(2, minmax(200px, 300px));
}

.cards-grid.three-cards {
  grid-template-columns: repeat(3, minmax(180px, 280px));
}

.photo-card {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.image-wrapper {
  width: 100%;
  background-color: #f0f0f0; /* Fallback farge hvis bilde mangler */
  border-radius: 16px;
  overflow: hidden;
}

.photo-image {
  width: 100%;
  aspect-ratio: 1 / 1;
  object-fit: cover;
  border: 3px solid var(--color-card-border-blue, #3498db);
  border-radius: 16px;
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
  border: 2px solid #e0e0e0;
  background: white;
  border-radius: 12px;
  padding: 10px 14px;
  text-align: left;
  font-size: 14px;
  line-height: 1.4;
  cursor: pointer;
  transition: all 0.2s ease;
}

.option-button:hover {
  background: #f8f9fa;
}

.option-button.selected {
  background: var(--color-option-selected, #3498db);
  border-color: var(--color-option-selected, #3498db);
  color: white;
  font-weight: 600;
}

.button-box {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

.check-button {
  background-color: var(--color-primary-blue, #3498db);
  border: none;
  color: white;
  border-radius: 14px;
  padding: 12px 40px;
  font-weight: 600;
  font-size: 16px;
  cursor: pointer;
  transition: opacity 0.2s;
}

.check-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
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