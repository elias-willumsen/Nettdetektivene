<script setup lang="ts">
defineProps<{
  title: string;
  level: number;
  totalLevels: number;
  desc: string;
  color: string;
  variant?: 'default' | 'post-office';
}>();
</script>

<template>
  <header class="game-header" :class="variant">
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
    <div class="mission-alert" :class="variant">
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
  width: 100%;
}
.title-section {
  text-align: center;
  width: 100%;
}
.progress-container {
  width: 60%;
  margin: 0 auto;
}
.progress-bar {
  background: var(--color-progress-inactive);
  height: 12px;
  border-radius: 10px;
  border: 1px solid var(--color-progress-inactive);
}
.progress-fill {
  background: var(--color-progress-green);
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

.game-header.post-office h1 {
  color: var(--color-text-heading);
  font-size: 3rem;
}

.game-header.post-office .step-text {
  color: var(--color-text-heading);
  font-weight: 700;
}

.game-header.post-office .progress-bar {
  border: none;
  margin-bottom: 10px;
}

.mission-alert.post-office {
  background: var(--color-option-hover);
  border: 2px solid var(--color-text-heading);
}

.mission-alert.post-office p {
  color: var(--color-text-heading);
}
</style>