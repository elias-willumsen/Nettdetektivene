<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useLevelStore } from '@/stores/levelStore.ts'
import StandardTasks from '@/components/game/StandardTasks.vue'
import FinalBoss from '@/components/game/FinalBoss.vue'
import router from "@/router";

const levelStore = useLevelStore()
const currentLevelNumber = ref(1)
const LOCATION_ID = 3

onMounted(async () => {
  try {
    await levelStore.fetchIntroNote(LOCATION_ID);
    await levelStore.fetchLevel(LOCATION_ID, currentLevelNumber.value);
  } catch (error) {
    console.error("Klarte ikke laste nivå:", error);
  }
});

const isFinalBoss = computed(() => {
  return levelStore.currentLevel?.taskType === 'FINAL_BOSS_MULTI'
})

async function handleComplete() {
if (currentLevelNumber.value < 4) {

    currentLevelNumber.value++;
  } else {

    router.push("/pupil/temp-game-map");
    return;
  }

  await loadLevel();
}

async function loadLevel() {
  await levelStore.fetchLevel(LOCATION_ID, currentLevelNumber.value);
}
</script>

<template>
  <div v-if="levelStore.isLoading && !levelStore.currentLevel" class="loading-container">
    <p>Laster...</p>
  </div>

  <div v-else-if="levelStore.currentLevel">
    <StandardTasks
        v-if="!isFinalBoss"
        :levelData="levelStore.currentLevel"
        :currentLevelNumber="currentLevelNumber"
        @completed="handleComplete"
    />

    <FinalBoss
        v-else
        :levelData="levelStore.currentLevel"
        :currentLevelNumber="currentLevelNumber"
        @completed="handleComplete"
    />
  </div>
</template>