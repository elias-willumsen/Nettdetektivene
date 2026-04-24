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
  <section class="profile-page">
    <template v-if="levelStore.currentTask">
      <GameHeader
          title="Nyhetskvartalet"
          :level="currentLevel"
          :totalLevels="totalLevels"
          color="#8BEB75"
          :desc="levelStore.currentTask.description"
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
.button-box {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>