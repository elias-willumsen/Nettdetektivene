<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  visible: boolean
  isCorrect: boolean
  title: string
  subtitle?: string
  mainText?: string
  tipText?: string
  noteText?: string
  primaryButtonText: string
  secondaryButtonText?: string
}

const props = defineProps<Props>()

const emit = defineEmits<{
  (e: 'primary'): void
  (e: 'secondary'): void
}>()

const confettiPieces = computed(() =>
  Array.from({ length: 28 }, (_, i) => ({
    id: i,
    left: `${(i * 3.5) % 100}%`,
    delay: `${(i % 7) * 0.12}s`,
    duration: `${2.2 + (i % 5) * 0.25}s`,
    rotate: `${(i % 2 === 0 ? 1 : -1) * (20 + i * 7)}deg`
  }))
)
</script>

<template>
  <div v-if="visible" class="popup-overlay">
    <div v-if="isCorrect" class="confetti-layer" aria-hidden="true">
      <span
        v-for="piece in confettiPieces"
        :key="piece.id"
        class="confetti-piece"
        :style="{
          left: piece.left,
          animationDelay: piece.delay,
          animationDuration: piece.duration,
          transform: `rotate(${piece.rotate})`
        }"
      />
    </div>

    <div
      class="popup-card"
      :class="isCorrect ? 'popup-correct' : 'popup-wrong'"
    >
      <h2 class="popup-title">{{ title }}</h2>

      <p v-if="subtitle" class="popup-subtitle">
        {{ subtitle }}
      </p>

      <div v-if="isCorrect" class="popup-icon medal">🏅</div>

      <div v-if="!isCorrect && tipText" class="popup-tip-box">
        <div class="tip-title">💡 Tips til neste forsøk</div>
        <p>{{ tipText }}</p>
      </div>

      <p v-if="isCorrect && mainText" class="popup-main-text">
        {{ mainText }}
      </p>

      <p v-if="noteText" class="popup-note">
        {{ noteText }}
      </p>

      <button
        class="popup-primary-button"
        :class="isCorrect ? 'popup-correct-button' : 'popup-wrong-button'"
        @click="emit('primary')"
      >
        {{ primaryButtonText }}
      </button>

      <button
        v-if="secondaryButtonText"
        class="popup-secondary-button"
        @click="emit('secondary')"
      >
        {{ secondaryButtonText }}
      </button>
    </div>
  </div>
</template>

<style scoped>
.popup-overlay {
  position: fixed;
  inset: 0;
  background: rgba(236, 233, 246, 0.82);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  padding: 20px;
  box-sizing: border-box;
}

.popup-card {
  position: relative;
  z-index: 2;
  width: min(760px, 100%);
  border-radius: 32px;
  padding: 32px 28px;
  text-align: center;
  border: 5px solid;
  box-sizing: border-box;
}

.popup-correct {
  background: #d9d3ff;
  border-color: #9a7fe7;
  color: #2c1170;
}

.popup-wrong {
  background: #ffd9c4;
  border-color: #d88c3f;
  color: #3e1212;
}

.popup-title {
  margin: 0;
  font-size: 3.2rem;
  line-height: 1;
}

.popup-subtitle {
  margin: 10px 0 22px;
  font-size: 1.2rem;
  font-weight: 600;
}

.popup-icon.medal {
  font-size: 5rem;
  margin-bottom: 14px;
}

.popup-main-text {
  margin: 0 0 18px;
  font-size: 1.25rem;
  font-weight: 700;
}

.popup-note {
  margin: 0 0 22px;
  font-size: 1rem;
}

.popup-tip-box {
  background: rgba(255, 255, 255, 0.65);
  border: 3px solid #d88c3f;
  border-radius: 24px;
  padding: 22px 20px;
  margin: 0 auto 20px;
  max-width: 560px;
}

.popup-tip-box p {
  margin: 10px 0 0;
  font-size: 1.15rem;
  line-height: 1.45;
}

.tip-title {
  font-size: 1.2rem;
  font-weight: 700;
}

.popup-primary-button,
.popup-secondary-button {
  width: min(580px, 100%);
  display: block;
  margin: 0 auto;
  border-radius: 18px;
  font-weight: 700;
  cursor: pointer;
  padding: 16px 20px;
  font-size: 1.05rem;
}

.popup-primary-button {
  border: none;
  color: white;
  margin-bottom: 14px;
}

.popup-correct-button {
  background: #8f84f4;
}

.popup-wrong-button {
  background: #f79354;
}

.popup-secondary-button {
  background: transparent;
  border: 2px solid currentColor;
}

.confetti-layer {
  position: fixed;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
  z-index: 1;
}

.confetti-piece {
  position: absolute;
  top: -40px;
  width: 14px;
  height: 22px;
  border-radius: 2px;
  animation-name: confetti-fall;
  animation-timing-function: linear;
  animation-iteration-count: 1;
}

.confetti-piece:nth-child(4n + 1) {
  background: #10b3c7;
}
.confetti-piece:nth-child(4n + 2) {
  background: #f97316;
}
.confetti-piece:nth-child(4n + 3) {
  background: #e5e11b;
}
.confetti-piece:nth-child(4n + 4) {
  background: #8b5cf6;
}

@keyframes confetti-fall {
  0% {
    transform: translateY(0) rotate(0deg);
    opacity: 1;
  }
  100% {
    transform: translateY(110vh) rotate(360deg);
    opacity: 0.95;
  }
}

@media (max-width: 900px) {
  .popup-title {
    font-size: 2.4rem;
  }

  .popup-card {
    padding: 24px 18px;
    border-radius: 24px;
  }
}
</style>