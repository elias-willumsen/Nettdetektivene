<script setup lang="ts">
import { ref, onMounted, computed } from "vue";
import { useRouter } from "vue-router";
import { useLevelStore } from "@/stores/levelStore.ts";
import GameHeader from "@/components/game/GameHeader.vue";
import TaskResultPopup from "@/components/game/TaskResultPopup.vue";

const levelStore = useLevelStore();
const router = useRouter();

const showPopup = ref(false);
const isCorrect = ref(false);
const selectedArticleIndex = ref<number | null>(null);

const currentLevelNumber = ref(1);
const totalLevels = 3;
const locationId = 0;

onMounted(async () => {
  await levelStore.fetchLevel(locationId, currentLevelNumber.value);
});

const handleCheckAnswer = () => {
  if (selectedArticleIndex.value === null || !levelStore.currentLevel) return;

  const articles = levelStore.currentLevel.content as any[];
  const chosen = articles[selectedArticleIndex.value];

  if (chosen) {
    isCorrect.value = chosen.isCorrect;
    showPopup.value = true;
  }
};

const handlePrimaryAction = async () => {
  if (isCorrect.value) {
    if (currentLevelNumber.value < totalLevels) {
      currentLevelNumber.value++;
      showPopup.value = false;
      selectedArticleIndex.value = null;

      await levelStore.fetchLevel(locationId, currentLevelNumber.value);
    } else {
      router.push('/pupil/temp-game-map');
    }
  } else {
    showPopup.value = false;
  }
};

const goToMap = () => {
  router.push('/pupil/temp-game-map');
};

const chosenArticle = computed(() => {
  if (selectedArticleIndex.value !== null && levelStore.currentLevel) {
    const articles = levelStore.currentLevel.content as any[];
    return articles[selectedArticleIndex.value];
  }
  return null;
});
</script>

<template>
  <section class="profile-page">
    <template v-if="levelStore.currentLevel && levelStore.currentLevel.taskType === 'ARTICLE_CHOICE'">
      <GameHeader
          title="Nyhetskvartalet"
          :level="currentLevelNumber"
          :totalLevels="totalLevels"
          color="#8BEB75"
          :desc="levelStore.currentLevel.description||'Analyser artiklene'"
      />

      <div class="articles-grid">
        <div
            v-for="(article, i) in (levelStore.currentLevel.content as any[])"
            :key="i"
            class="article-card"
            :class="{ selected: selectedArticleIndex === i }"
            @click="selectedArticleIndex = i"
        >
          <div class="window-controls">
            <span class="dot"></span><span class="dot"></span><span class="dot"></span>
          </div>

          <div class="article-content">
            <h3 class = "article-title">{{ article.title }}</h3>
            <p>{{ article.text }}</p>
            <p class="source" v-if="article.source">- {{ article.source }}</p>
          </div>
        </div>
      </div>

      <div class="button-box">
        <button
            class="check-button"
            :disabled="selectedArticleIndex === null"
            @click="handleCheckAnswer"
        >
          Sjekk svar
        </button>
      </div>
    </template>

    <div v-else-if="levelStore.isLoading" class="loading">
      Laster oppgave...
    </div>

    <TaskResultPopup
        :visible="showPopup"
        :is-correct="isCorrect"
        :title="isCorrect ? 'Helt rett!' : 'Ikke helt...'"
        :subtitle="isCorrect ? 'Du avslørte den ekte nyheten!' : 'Denne nyheten var nok falsk.'"
        :main-text="isCorrect ? 'Godt jobbet, detektiv!' : ''"
        :tip-text="!isCorrect ? levelStore.currentLevel?.explanation : ''"
        note-text="Ny kunnskap er lagt til i notatblokken!"
        :primary-button-text="isCorrect ? (currentLevelNumber < totalLevels ? 'Neste nivå' : 'Til kartet') : 'Prøv på nytt'"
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
.article-title{
  font-size: 1.3rem;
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
  cursor: pointer;
}
.check-button:disabled {
  background-color: #ccc;
  cursor: not-allowed;
}
.button-box {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
.loading {
  text-align: center;
  margin-top: 50px;
  font-size: 1.5rem;
}
</style>