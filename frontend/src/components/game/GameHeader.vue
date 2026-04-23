<script setup lang="ts">
defineProps<{
  title: string;
  level: number;
  totalLevels: number;
  desc: string;
  color: string;
}>();
</script>

<template>
  <header class="game-header">
    <div class="title-section">
      <h1>Oppdrag: {{ title }}</h1>
      <div class="progress-container">
        <span class="step-text">Steg {{ level }} av {{ totalLevels }}</span>
        <div class="progress-bar">
          <div
              class="progress-fill"
              :style="{ width: (level / totalLevels) * 100 + '%', background: color }"
          ></div>
        </div>
      </div>
    </div>
  </header>
    <div class="mission-alert">
      <div class="alert-icon">🚨</div>
      <p>
        <strong>Ditt oppdrag:</strong> {{desc}}
      </p>
    </div>

</template>

<style scoped>
.game-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 15px;
}
.title-section {
  text-align: center;
  flex-grow: 1;
}
.progress-container {
  width: 60%;
  margin: 0 auto;
}
.progress-bar {
  background: #c5d9b5;
  height: 12px;
  border-radius: 10px;
  border: 1px solid #999;
}
.progress-fill {
  background: #64dd17;
  height: 100%;
  border-radius: 10px;
}
.mission-alert {
  background-color: v-bind(color);
  border: 1px solid black;
  border-radius: var(--btn-radius);
  display: flex;
  align-items: center;
  padding: 10px 10px;
  margin: 0 auto 30px;
  max-width: 800px;
}
.alert-icon {
  font-size: 2.2rem;
  margin-right: 20px;
}
</style>