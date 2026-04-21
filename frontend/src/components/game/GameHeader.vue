<script setup lang="ts">
defineProps<{
  title: string;
  level: number;
  totalLevels: number;
  desc: string;
  color: string;
  variant?: 'default' | 'post-office';
  textColor?: string;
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
              :style="{ width: (level / totalLevels) * 100 + '%',
               background: color }"
          ></div>
        </div>
      </div>
    </div>
  </header>
    <div class="mission-alert" :class="variant">
      <div class="alert-icon">🚨</div>
      <p :style="{ color: $props.textColor ?? '#1f1f1f' }">
        <strong :style="{ color: $props.textColor ?? '#1f1f1f' }">Ditt oppdrag:</strong>
        {{ desc }}
      </p>
    </div>

</template>

<style scoped>
.game-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
<<<<<<< HEAD
  margin-bottom: 15px;
  width: 100%;
=======
  margin-bottom: 8px;
>>>>>>> ac647860f48b138b2ebeb34632c42eb9ba28d64f
}
.title-section {
  text-align: center;
  width: 100%;
}
.progress-container {
  width: 58%;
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
  padding: 10px 14px;
  margin: 0 auto 18px;
  max-width: 720px;
  color: white;
  box-shadow: 0 8px 18px rgba(0, 0, 0, 0.12);
}
.mission-alert p {
  color: white;
  margin: 0;
  line-height: 1.5;
}
.mission-alert strong {
  color: white;
}
.alert-icon {
  font-size: 2rem;
  margin-right: 16px;
  flex-shrink: 0;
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