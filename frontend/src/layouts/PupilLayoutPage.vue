<template>
  <div class="page-container" :class="layoutVariant">
    <header class="header" :class="layoutVariant">
      <button
        class="btn-return"
        :class="layoutVariant"
        @click="$router.back()"
        @mouseenter="audio.speak('Gå tilbake')"
        @mouseleave="audio.cancelSpeak()"
      >
        Tilbake
      </button>
    </header>

    <main class="content" :class="layoutVariant">
      <router-view />
    </main>

    <PupilNavbar />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useAudioStore } from '@/stores/audioStore'
import backgroundMusic from '@/assets/audio/Gruppe9.wav'
import PupilNavbar from '@/components/pupil/PupilNavbar.vue'

const route = useRoute()
const audio = useAudioStore()

const layoutVariant = computed(() => {
  switch (route.name) {
    case 'gamePhotographer':
      return 'photographer'
    case 'gamePostOffice':
      return 'post-office'
    case 'newsQuarter':
      return 'news-quarter'
    default:
      return 'default'
  }
})

const props = defineProps<{ bgImage?: string }>()
const layoutStyle = computed(() => (props.bgImage ? { '--page-bg': `url(${props.bgImage})` } : {}))

onMounted(() => {
  audio.init(backgroundMusic)

  // Browsers block autoplay until the user interacts, start on first click/keypress
  const start = () => {
    audio.play()
  }
  window.addEventListener('click', start, { once: true })
  window.addEventListener('keydown', start, { once: true })
})
</script>

<style scoped>
/* Layout shell */
.page-container {
  position: relative;
  height: 100vh;
  height: 100dvh;
  overflow: hidden;
}

.header {
  position: absolute;
  top: 0;
  left: 0;
  z-index: 20;
  padding: 1rem 0 0 1rem;
  pointer-events: none;
}

.content {
  height: 100%;
  min-height: 0;
  overflow-x: hidden;
  overflow-y: auto;
  padding-bottom: 1130px;
  -webkit-overflow-scrolling: touch;
}

/* Back button */
.btn-return {
  pointer-events: auto;
  padding: 10px 18px;
  border: none;
  border-radius: 14px;
  background: rgba(220, 220, 220, 0.95);
  color: var(--color-submit-text);
  font-size: 0.95rem;
  font-weight: 700;
  cursor: pointer;
}
.btn-return.photographer {
  background: var(--color-primary-blue);
  border: 2px solid var(--color-primary-blue-dark);
  color: #d8f3fa;
  font-size: 1.5rem;
}
.btn-return.post-office {
  background: var(--color-text-heading);
  color: var(--color-page-bg);
  font-size: 1.5rem;
}
.btn-return.news-quarter {
  background: var(--color-news-quarter);
  border: 2px solid var(--color-news-hover);
  color: var(--color-bg-news);
  font-size: 1.5rem;
}

/* Responsive */
@media (max-width: 700px) {
  .header {
    padding: 0.75rem 0 0 0.75rem;
  }
}
</style>
