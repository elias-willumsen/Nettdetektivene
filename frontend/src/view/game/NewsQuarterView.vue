<script setup lang="ts">
import { ref, onMounted, computed } from "vue";
import { useRouter } from "vue-router";
import MainLayout from '@/layouts/PupilLayoutPage.vue'
import { useLevelStore } from "@/stores/levelStore.ts";
import GameHeader from "@/components/game/GameHeader.vue";
import TaskResultPopup from "@/components/game/TaskResultPopup.vue";

const levelStore = useLevelStore();
const router = useRouter();

const showPopup = ref(false);
const isCorrect = ref(false);
const selectedArticle = ref<number | null>(null);

const currentLevel = ref(1);
const totalLevels = 3;

onMounted(async () => {
  await levelStore.fetchTask(currentLevel.value);
});

const handleCheckAnswer = () => {
  if (selectedArticle.value === null) return;

  const chosen = levelStore.currentTask?.newsCollection[selectedArticle.value];

  if (chosen) {
    isCorrect.value = chosen.real;
    showPopup.value = true;
  }
};

const handlePrimaryAction = async () => {
  if (isCorrect.value) {
    if (currentLevel.value < totalLevels) {
      currentLevel.value++;
      showPopup.value = false;
      selectedArticle.value = null;

      await levelStore.fetchTask(currentLevel.value);
    } else {
      router.push('/pupil/temp-game-map');
    }
  } else {
    showPopup.value = false;
    selectedArticle.value = null;
  }
};

const goToMap = () => {
  router.push('/pupil/temp-game-map');
};

const chosenArticle = computed(() =>
    selectedArticle.value !== null ? levelStore.currentTask?.newsCollection[selectedArticle.value] : null
);
</script>

<template>
  <section class="profile-page newsquarter-view">
    <template v-if="levelStore.currentTask">
      <GameHeader
        title="Nyhetskvartalet"
        :level="currentLevel"
        :totalLevels="totalLevels"
        color="#8BEB75"
        :desc="levelStore.currentTask.description"
        stepColor="#3C8F38"
      />

      <div class="articles-grid">
        <div
            v-for="(article, i) in levelStore.currentTask.newsCollection"
            :key="i"
            class="article-card"
            :class="{ selected: selectedArticle === i }"
            @click="selectedArticle = i"
        >
          <div class="window-controls">
            <span class="dot"></span><span class="dot"></span><span class="dot"></span>
          </div>

          <div class="article-content">
            <h3>{{ article.title }}</h3>
            <p>{{ article.text }}</p>
            <p class="source">- {{ article.source }}</p>
          </div>
        </div>
      </div>

      <div class="button-box">
        <button
            class="check-button"
            :disabled="selectedArticle === null"
            @click="handleCheckAnswer"
        >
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
        :title="isCorrect ? 'Helt rett!' : 'Ikke helt...'"
        :subtitle="isCorrect ? 'Du avslørte den ekte nyheten!' : 'Denne nyheten var nok falsk.'"
        :main-text="isCorrect ? 'Godt jobbet, detektiv!' : ''"
        :tip-text="!isCorrect ? chosenArticle?.explaination : ''"
        note-text="Ny kunnskap er lagt til i notatblokken!"
        :primary-button-text="isCorrect ? (currentLevel < totalLevels ? 'Neste nivå' : 'Til kartet') : 'Prøv på nytt'"
        secondary-button-text="Tilbake til kartet"
        @primary="handlePrimaryAction"
        @secondary="goToMap"
    />
  </section>
</template>

<style scoped>
.profile-page.newsquarter-view {
  min-height: 100%;
  background: var(--color-bg-news);
}

.articles-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(280px, 350px));
  justify-content: center;
  gap: 24px;
  padding: 20px 16px;
}
.article-card {
  background: var(--color-white);
  width: 100%;
  min-height: 35vh;
  border: 4px solid var(--color-card-border-blue, #99abc0);
  border-radius: var(--radius-md, 8px);
  cursor: pointer;
  transition: var(--transition-fast, 0.2s ease);
  position: relative;
  box-sizing: border-box;
}
.article-card.selected {
  border-color: var(--color-success, #64dd17);
  transform: scale(1.02);
  box-shadow: 0 0 15px rgba(100, 221, 23, 0.4);
}
.window-controls {
  background: var(--color-card-border-blue, #99abc0);
  padding: 6px 8px;
  display: flex;
  gap: 5px;
  border-top-left-radius: calc(var(--radius-md, 8px) - 2px);
  border-top-right-radius: calc(var(--radius-md, 8px) - 2px);
}
.dot {
  width: 8px;
  height: 8px;
  background: var(--color-white);
  border-radius: 50%;
}
.article-content {
  padding: 20px;
  display: flex;
  flex-direction: column;
  height: 100%;
  box-sizing: border-box;
}
.article-content h3 {
  margin: 0 0 12px;
  font-size: 1.2rem;
}
.article-content p {
  margin: 0 0 12px;
  line-height: 1.45;
}
.source {
  margin-top: auto;
  font-weight: 600;
}
.check-button {
  background-color: var(--color-news-quarter);
  border: 2px solid var(--color-news-hover);
  color: var(--color-bg-news);
  border-radius: var(--radius-md, 14px);
  padding: 10px 40px;
  font-weight: 600;
  cursor: pointer;
  transition: var(--transition-fast, 0.2s ease);
}
.button-box {
  display: flex;
  justify-content: center;
  margin-top: 20px;
  padding-bottom: 8px;
}
.check-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
.loading {
  text-align: center;
  margin-top: 40px;
  font-size: 1rem;
}
.game-page {
  min-height: 100vh;
  padding: 8px 16px 150px;
  box-sizing: border-box;
}
.content-wrapper {
  max-width: 1100px;
  margin: 0 auto;
}
@media (max-width: 900px) {
  .articles-grid {
    grid-template-columns: minmax(280px, 520px);
    gap: 20px;
  }

  .article-card {
    min-height: auto;
  }
}
@media (max-width: 600px) {
  .articles-grid {
    padding: 16px 8px;
    grid-template-columns: 1fr;
  }

  .article-content {
    padding: 16px;
  }

  .article-content h3 {
    font-size: 1.05rem;
  }

  .article-content p {
    font-size: 0.95rem;
  }

  .check-button {
    width: 100%;
    max-width: 260px;
  }
}
</style>