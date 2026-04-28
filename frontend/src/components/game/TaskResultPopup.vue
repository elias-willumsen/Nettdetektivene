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

defineProps<Props>()

const emit = defineEmits<{
  (e: 'primary'): void
  (e: 'secondary'): void
}>()

const rainPieces = computed(() =>
  Array.from({ length: 140 }, (_, i) => ({
    id: i,
    left: `${Math.random() * 100}%`,
    top: `${-10 - Math.random() * 25}%`,
    driftX: `${-220 + Math.random() * 320}px`,
    delay: `${0 + Math.random() * 0.65}s`,
    duration: `${2.6 + Math.random() * 1.8}s`,
    rotateStart: `${Math.random() * 360}deg`,
    rotateEnd: `${540 + Math.random() * 720}deg`,
    width: `${6 + Math.random() * 10}px`,
    height: `${10 + Math.random() * 18}px`,
    radius: Math.random() > 0.7 ? '50%' : '2px'
  }))
)

const burstPieces = computed(() =>
  Array.from({ length: 300 }, (_, i) => ({
    id: i,
    originX: `${20 + (i % 5) * 15}%`,
    originY: `${18 + (i % 3) * 8}%`,
    driftX: `${-650 + Math.random() * 1300}px`,
    driftY: `${-500 + Math.random() * 700}px`,
    fallY: `${380 + Math.random() * 500}px`,
    delay: `${Math.random() * 0.18}s`,
    duration: `${1.8 + Math.random() * 1.4}s`,
    rotateStart: `${Math.random() * 360}deg`,
    rotateEnd: `${720 + Math.random() * 1080}deg`,
    width: `${8 + Math.random() * 12}px`,
    height: `${10 + Math.random() * 18}px`,
    radius: Math.random() > 0.72 ? '50%' : '2px',
    shape: i % 9 === 0 ? 'star' : 'rect'
  }))
) 
</script>

<template>
  <div v-if="visible" class="popup-overlay">
    <template v-if="isCorrect">
            <div class="confetti-layer" aria-hidden="true">
        <span
          v-for="piece in rainPieces"
          :key="`rain-${piece.id}`"
          class="confetti-piece"
          :style="{
            left: piece.left,
            top: piece.top,
            width: piece.width,
            height: piece.height,
            borderRadius: piece.radius,
            animationDelay: piece.delay,
            animationDuration: piece.duration,
            '--drift-x': piece.driftX,
            '--rotate-start': piece.rotateStart,
            '--rotate-end': piece.rotateEnd
          }"
        />
      </div>
      <div class="burst-layer" aria-hidden="true">
        <span
          v-for="piece in burstPieces"
          :key="`burst-${piece.id}`"
          class="burst-piece"
          :class="piece.shape"
          :style="{
            left: piece.originX,
            top: piece.originY,
            width: piece.width,
            height: piece.height,
            borderRadius: piece.radius,
            animationDelay: piece.delay,
            animationDuration: piece.duration,
            '--drift-x': piece.driftX,
            '--drift-y': piece.driftY,
            '--fall-y': piece.fallY,
            '--rotate-start': piece.rotateStart,
            '--rotate-end': piece.rotateEnd
          }"
        />
      </div>
      <div class="flash-ring" aria-hidden="true"></div>
    </template>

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
  overflow: hidden;
}

.popup-card {
  position: relative;
  z-index: 3;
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

/* BIG EXPLOSION LAYER */
.burst-layer {
  position: fixed;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
  z-index: 1;
}

.burst-piece {
  position: absolute;
  opacity: 0;
  animation-name: confetti-explode;
  animation-timing-function: cubic-bezier(0.12, 0.82, 0.24, 1);
  animation-iteration-count: 1;
  animation-fill-mode: forwards;
  will-change: transform, opacity;
}

.burst-piece:nth-child(5n + 1) {
  background: #10b3c7;
}
.burst-piece:nth-child(5n + 2) {
  background: #f97316;
}
.burst-piece:nth-child(5n + 3) {
  background: #e5e11b;
}
.burst-piece:nth-child(5n + 4) {
  background: #8b5cf6;
}
.burst-piece:nth-child(5n + 5) {
  background: #ff4fa3;
}

.burst-piece.star {
  clip-path: polygon(
    50% 0%,
    61% 35%,
    98% 35%,
    68% 57%,
    79% 91%,
    50% 70%,
    21% 91%,
    32% 57%,
    2% 35%,
    39% 35%
  );
  border-radius: 0 !important;
}

@keyframes confetti-explode {
  0% {
    transform: translate3d(0, 0, 0) scale(0.25) rotate(var(--rotate-start));
    opacity: 0;
  }
  6% {
    opacity: 1;
  }
  22% {
    transform:
      translate3d(calc(var(--drift-x) * 0.55), calc(var(--drift-y) * 0.55), 0)
      scale(1.15)
      rotate(calc(var(--rotate-end) * 0.45));
    opacity: 1;
  }
  100% {
    transform:
      translate3d(var(--drift-x), var(--fall-y), 0)
      scale(0.95)
      rotate(var(--rotate-end));
    opacity: 0;
  }
}

/* CONTINUED CONFETTI RAIN */
.confetti-layer {
  position: fixed;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
  z-index: 2;
}

.confetti-piece {
  position: absolute;
  opacity: 0;
  animation-name: confetti-rain;
  animation-timing-function: linear;
  animation-iteration-count: 1;
  animation-fill-mode: forwards;
  will-change: transform, opacity;
}

.confetti-piece:nth-child(5n + 1) {
  background: #10b3c7;
}
.confetti-piece:nth-child(5n + 2) {
  background: #f97316;
}
.confetti-piece:nth-child(5n + 3) {
  background: #e5e11b;
}
.confetti-piece:nth-child(5n + 4) {
  background: #8b5cf6;
}
.confetti-piece:nth-child(5n + 5) {
  background: #ff4fa3;
}

@keyframes confetti-rain {
  0% {
    transform: translate3d(0, 0, 0) rotate(var(--rotate-start));
    opacity: 0;
  }
  8% {
    opacity: 1;
  }
  100% {
    transform: translate3d(var(--drift-x), 120vh, 0) rotate(var(--rotate-end));
    opacity: 0;
  }
}

.flash-ring {
  position: fixed;
  left: 50%;
  top: 32%;
  width: 120px;
  height: 120px;
  border: 10px solid rgba(255, 255, 255, 0.8);
  border-radius: 50%;
  transform: translate(-50%, -50%);
  animation: flash-burst 0.8s ease-out forwards;
  pointer-events: none;
  z-index: 1;
}

@keyframes flash-burst {
  0% {
    transform: translate(-50%, -50%) scale(0.3);
    opacity: 0.95;
  }
  100% {
    transform: translate(-50%, -50%) scale(4.2);
    opacity: 0;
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

  .flash-ring {
    top: 28%;
  }
}
</style>