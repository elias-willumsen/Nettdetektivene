<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useLevelStore } from '@/stores/levelStore.ts'
import StandardTasks from '@/components/game/StandardTasks.vue'
import FinalBoss from '@/components/game/FinalBoss.vue'
import router from "@/router";
import IntroPopup from "@/components/game/IntroNotePopup.vue";

const levelStore = useLevelStore()
const currentLevelNumber = ref(1)
const LOCATION_ID = 3
const showIntroPopup = ref(false);

onMounted(async () => {
  try {
    await levelStore.fetchIntroNote(LOCATION_ID);
    if(levelStore.introNote){
      showIntroPopup.value = true
    }
    await levelStore.fetchLevel(LOCATION_ID, currentLevelNumber.value);

  } catch (error) {
    console.error("Klarte ikke laste nivå:", error);
  }
});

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
    <FinalBoss
        v-if="currentLevelNumber === 4"
        :levelData="levelStore.currentLevel"
        :currentLevelNumber="currentLevelNumber"
        @completed="handleComplete"
    />

    <StandardTasks
        v-else
        :levelData="levelStore.currentLevel"
        :currentLevelNumber="currentLevelNumber"
        @completed="handleComplete"
    />

    <IntroPopup
        :visible="showIntroPopup"
        title="Bruk alt du har lært for å beseire datatyven"
        text="Identifiser clickbait artikler, phishing forsøk og AI kjennetegn for å slå datatyven"
        buttonColor="#8166E0"
        backgroundColor="c0b0fa"
        @start="showIntroPopup = false"
    />
  </div>
</template>