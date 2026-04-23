<script setup lang="ts">
defineProps<{
  title: string;
  level: number;
  totalLevels: number;
  desc: string;
  color: string;
  textColor?: string;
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
              :style="{ width: (level / totalLevels) * 100 + '%',
               background: color }"
          ></div>
        </div>
      </div>
    </div>
  </header>
    <div class="mission-alert">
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
  margin-bottom: 8px;
}
.title-section {
  text-align: center;
  flex-grow: 1;
}
.progress-container {
  width: 58%;
  margin: 0 auto;
}
.progress-bar {
  background: #c5d9b5;
  height: 10px;
  border-radius: 10px;
  border: 1px solid #999;
}
.progress-fill {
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
</style>