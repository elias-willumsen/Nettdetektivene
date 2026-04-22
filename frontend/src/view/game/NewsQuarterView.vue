<script setup lang="ts">
import { ref, onMounted } from "vue";
import MainLayout from "@/view/layouts/MainLayout.vue";
import { useLevelStore } from "@/stores/levelStore.ts";
import GameHeader from "@/components/game/GameHeader.vue";

const levelStore = useLevelStore();
const selectedArticle = ref<number | null>(null);

onMounted(async () => {
  await levelStore.fetchTask();
});

const handleCheckAnswer = () => {
  if (selectedArticle.value === null) return;

  const chosen = levelStore.currentTask?.newsCollection[selectedArticle.value];
  //Should use modal here later
  if (chosen?.real) {
    alert("Riktig! " + chosen.explaination);
  } else {
    alert("Feil! " + chosen.explaination);
  }
};
</script>

<template>
  <MainLayout>
    <template v-if="levelStore.currentTask">
      <GameHeader
          title="Nyhetskvartalet"
          :level="1"
          :totalLevels="3"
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
.button-box {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>