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
    <GlobalHelpPopup />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useAudioStore } from '@/stores/audioStore'
import backgroundMusic from '@/assets/audio/Gruppe9.wav'
import PupilNavbar from '@/components/pupil/PupilNavbar.vue'
import GlobalHelpPopup from '@/components/game/GlobalHelpPopup.vue'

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
    case 'gameDataCenter':
      return 'datacenter'
    case 'avatar':
      return 'avatar-page'
    case 'gameMap':
      return 'game-map'
    case 'leaderboard':
      return 'leader-board'
    case 'mystery':
      return 'weeks-mystery'
    case 'note':
      return 'note-book'
    case 'medal':
      return 'medal-page'
    case 'profile':
      return 'profile-page'
    case 'menu':
      return 'menu-page'
    default:
      return 'default'
  }
})

const props = defineProps<{ bgImage?: string }>()
const layoutStyle = computed(() => (props.bgImage ? { '--page-bg': `url(${props.bgImage})` } : {}))

onMounted(() => {
  audio.init(backgroundMusic)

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
  -webkit-overflow-scrolling: touch;
}

/* Back button */
.btn-return {
  pointer-events: auto;
  padding: 10px 18px;
  border: none;
  border-radius: 14px;
  cursor: pointer;

  background: #ff6afd;
  border: 2px solid #ff96fd;
  color: #d8f3fa;
  font-size: 1.5rem;
  font-weight: 700;
}

.btn-return.news-quarter {
  background: var(--color-news-quarter);
  border: 2px solid var(--color-news-hover);
  color: var(--color-bg-news);
  font-size: 1.5rem;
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
.btn-return.datacenter {
  background: #A34FEC;
  border: 2px #7E3EB6;
  color: var(--color-white);
  font-size: 1.5rem;
}

.btn-return.avatar-page {
  background: #4473FF;
  border: 2px solid #3356BE;
  color: var(--color-white);
  font-size: 1.5rem;
}

.btn-return.game-map{
  background: #9E85ED;
  border: 2px solid #3356BE;
  color: var(--color-white);
  font-size: 1.5rem;
}

.btn-return.leader-board{
  background: #578FF8;
  border: 2px solid #3356BE;
  color: var(--color-white);
  font-size: 1.5rem;
}

.btn-return.weeks-mystery{
  background: #e8ee3d;
  border: 2px solid #beb233;
  color: black;
  font-size: 1.5rem;
}

.btn-return.note-book{
  background: #FFE66B;
  border: 2px solid #f4e759;
  color: #72BAE9;
  font-size: 1.5rem;
}

.btn-return.medal-page{
  background: #72E558;
  border: 2px solid #57b343;
  color: white;
  font-size: 1.5rem;
}

.btn-return.profile-page{
  background: #3356BE;
  border: 2px solid #192c64;
  color: white;
  font-size: 1.5rem;
}

.btn-return.menu-page{
  background: #7CA0AE;
  border: 2px solid #ADD49B;
  color: white;
  font-size: 1.5rem;
}

/* Responsive */
@media (max-width: 700px) {
  .header {
    padding: 0.75rem 0 0 0.75rem;
  }
}
</style>
