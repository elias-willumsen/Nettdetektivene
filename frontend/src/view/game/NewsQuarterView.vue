<script setup lang="ts">
import { ref, onMounted, computed } from "vue";
import { useRouter } from "vue-router";
import MainLayout from "@/view/layouts/MainLayout.vue";
import { useNewsQuarterStore } from "@/stores/NewsQuarterStore";
import GameHeader from "@/components/game/GameHeader.vue";
import TaskResultPopup from "@/components/game/TaskResultPopup.vue";

const newsQuarterStore = useNewsQuarterStore();
const router = useRouter();

const showPopup = ref(false);
const showIntroPopup = ref(false);
const isCorrect = ref(false);
const selectedArticle = ref<number | null>(null);

const currentLevel = ref(1);
const totalLevels = 3;

onMounted(async () => {
  await newsQuarterStore.fetchIntroNote();
  await newsQuarterStore.fetchTask(currentLevel.value);
  showIntroPopup.value = true;
});

const closeIntroPopup = () => {
  showIntroPopup.value = false;
};

const handleCheckAnswer = () => {
  if (selectedArticle.value === null) return;

  const chosen = newsQuarterStore.currentTask?.newsCollection[selectedArticle.value];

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
      await newsQuarterStore.fetchTask(currentLevel.value);
    } else {
      router.push('/pupilGameMap');
    }
  } else {
    showPopup.value = false;
    selectedArticle.value = null;
  }
};

const goToMap = () => {
  router.push('/pupilGameMap');
};

const chosenArticle = computed(() =>
    selectedArticle.value !== null 
    ? newsQuarterStore.currentTask?.newsCollection[selectedArticle.value] 
    : null
);
</script>

<template>
  <MainLayout>
    <template v-if="newsQuarterStore.currentTask">
      <GameHeader
          title="Nyhetskvartalet"
          :level="currentLevel"
          :totalLevels="totalLevels"
          :color="newsQuarterStore.currentTask.color"
          :desc="newsQuarterStore.currentTask.description"
      />

      <p v-if="newsQuarterStore.error" class="error-text">
        {{ newsQuarterStore.error }}
      </p>

      <div class="articles-grid">
        <div
            v-for="(article, i) in newsQuarterStore.currentTask.newsCollection"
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

    <div v-if="showIntroPopup && newsQuarterStore.introNote" class="intro-popup-overlay">
      <div class="intro-popup-card">
        <h2 class="intro-popup-title">{{ newsQuarterStore.introNote.title }}</h2>
        <p class="intro-popup-text">
          {{ newsQuarterStore.introNote.text }}
        </p>
      
        <button class="intro-popup-button" @click="closeIntroPopup">
          Start oppdrag
        </button>
      </div>
    </div>

    <TaskResultPopup
        :visible="showPopup"
        :is-correct="isCorrect"
        :title="isCorrect 
        ? newsQuarterStore.currentTask?.successTitle ?? '' 
        : newsQuarterStore.currentTask?.errorTitle ?? ''"
        :subtitle="isCorrect 
        ? newsQuarterStore.currentTask?.successSubtitle ?? '' 
        : newsQuarterStore.currentTask?.errorSubtitle ?? ''"
        :main-text="isCorrect 
        ? newsQuarterStore.currentTask?.successMainText ?? '' 
        : ''"
        :tip-text="!isCorrect ? newsQuarterStore.currentTask?.errorTipText ?? chosenArticle?.explanation ?? '' : ''"
        :note-text="newsQuarterStore.currentTask?.noteText ?? ''"
        :primary-button-text="isCorrect 
        ? (currentLevel < totalLevels ? 'Neste nivå' : 'Til kartet') : 'Prøv på nytt'"
        :secondary-button-text="isCorrect && currentLevel === totalLevels ? undefined : 'Tilbake til kartet'"
        @primary="handlePrimaryAction"
        @secondary="goToMap"
    />
  </MainLayout>
</template>

<style scoped>
.articles-grid {
  display: flex;
  justify-content: center;
  gap: 40px;
  padding: 20px;
}
.article-card {
  background: white;
  width: 350px;
  min-height: 35vh;
  border: 4px solid #99abc0;
  border-radius: 8px;
  cursor: pointer;
  transition: transform 0.2s;
  position: relative;
}
.article-card.selected {
  border-color: #64dd17;
  transform: scale(1.02);
  box-shadow: 0 0 15px rgba(100, 221, 23, 0.4);
}
.window-controls {
  background: #99abc0;
  padding: 5px;
  display: flex;
  gap: 5px;
}
.dot {
  width: 8px;
  height: 8px;
  background: white;
  border-radius: 50%;
}
.article-content {
  padding: 20px;
  display: flex;
  flex-direction: column;
  height: 100%;
}
.check-button {
  background-color: #8BEB75;
  border: 2px solid #5b8e4b;
  padding: 10px 40px;
}
.check-button:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}
.button-box {
  display: flex;
  justify-content: center;
  margin-top: 20px;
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
  border: 4px solid #8BEB75;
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
  background: #8BEB75;
  border: 2px solid #5b8e4b;
  border-radius: 14px;
  padding: 12px 24px;
  font-weight: 700;
  cursor: pointer;
}
</style>