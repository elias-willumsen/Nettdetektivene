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

      <footer class="bottom-bar">
        <div class="left-controls">
          <!-- Avatar / profil -->
          <button
            class="icon-btn"
            @mouseenter="audio.speak('Min profil')"
            @mouseleave="audio.cancelSpeak()"
          >
            <router-link to="/pupil/profile">
              <img src="@/assets/images/avatar_icon.png" alt="Min profil" class="avatar-img" />
            </router-link>
          </button>
        
          <!-- TTS toggle (speaker icon) -->
          <button
            class="icon-btn"
            :title="audio.isTtsEnabled ? 'Slå av opplesing' : 'Slå på opplesing'"
            :aria-label="audio.isTtsEnabled ? 'Slå av opplesing' : 'Slå på opplesing'"
            @click="audio.toggleTts()"
            @mouseenter="audio.speak(audio.isTtsEnabled ? 'Slå av opplesing' : 'Slå på opplesing')"
            @mouseleave="audio.cancelSpeak()"
          >
            <img
              src="@/assets/images/speaker_icon.png"
              alt="Opplesing"
              class="speaker-icon"
              :class="{ 'icon-dimmed': !audio.isTtsEnabled }"
            />
          </button>
        
          <!-- Music: icon + inline volume slider in one hover group -->
          <div class="music-control" @mouseenter="showVolume = true" @mouseleave="showVolume = false">
            <!-- Music toggle button -->
            <button
              class="icon-btn music-btn"
              :title="audio.isMuted ? 'Slå på musikk' : 'Slå av musikk'"
              :aria-label="audio.isMuted ? 'Slå på musikk' : 'Slå av musikk'"
              @click="audio.toggleMute()"
            >
              <img
                src="@/assets/images/music_icon.png"
                alt="Musikk"
                class="music-icon"
                :class="{ 'icon-dimmed': audio.isMuted }"
              />
            </button>
          
            <!--
              Volume slider, slides in HORIZONTALLY next to the button, no space upwards.
              Stays entirely inside the bottom bar; no clipping issues.
            -->
            <div class="volume-tray" :class="{ open: showVolume }" aria-label="Volum">
              <span class="vol-emoji" aria-hidden="true">🔇</span>
              <input
                type="range"
                min="0"
                max="1"
                step="0.01"
                class="volume-slider"
                :value="audio.volume"
                aria-label="Juster musikk-volum"
                @input="onVolumeInput"
              />
              <span class="vol-emoji" aria-hidden="true">🔊</span>
            </div>
          </div>
        </div>
      
        <div class="right-controls">
          <button
            class="icon-btn"
            type="button"
            @click="openHelp"
            @mouseenter="audio.speak('Hjelp')"
            @mouseleave="audio.cancelSpeak()"
          >
            <img src="@/assets/images/question_icon.png" alt="Hjelp" class="help-img" />
          </button>
        
          <router-link
            to="/pupil/note"
            class="icon-btn notebook-btn"
            @mouseenter="audio.speak('Mine notater')"
            @mouseleave="audio.cancelSpeak()"
          >
            <img src="@/assets/images/notebook_icon.png" alt="Mine notater" class="notebook-img" />
          </router-link>
        </div>
      </footer>
    <GlobalHelpPopup />
  </div>
</template>

<script setup lang="ts">
import { computed, ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useAudioStore } from '@/stores/audioStore'
import backgroundMusic from '@/assets/audio/Gruppe9.wav'
import GlobalHelpPopup from '@/components/game/GlobalHelpPopup.vue'
import { useHelpStore } from '@/stores/helpStore'

const route = useRoute()
const audio = useAudioStore()
const helpStore = useHelpStore()

const showVolume = ref(false)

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

function onVolumeInput(e: Event) {
  audio.setVolume(parseFloat((e.target as HTMLInputElement).value))
}

function openHelp() {
  helpStore.openHelp()
}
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

/* Bottom bar */
.bottom-bar {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 10;
  box-sizing: border-box;
  height: 130px;
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  padding: 0 20px 30px;
  background-color: var(--color-footer-overlay);
  -webkit-mask-image: radial-gradient(60% 60px at 50% 0%, transparent 95%, black 100%);
  mask-image: radial-gradient(60% 50px at 50% 0%, transparent 95%, black 100%);
}

.left-controls,
.right-controls {
  display: flex;
  align-items: flex-end;
  gap: 25px;
  padding-right: 40px;
}

/* Icon buttons */
.icon-btn {
  height: 30px;
  width: auto;
  background: none;
  border: none;
  cursor: pointer;
  outline: none;
  display: flex;
  align-items: center;
  justify-content: center;
}

.icon-dimmed {
  opacity: 0.35;
  filter: grayscale(0.7);
}

/* Music control + inline volume tray */
/*
  The entire hover group sits in .music-control.
  .volume-tray expands horizontally when .open, completely inside bottom-bar,
  so overflow:hidden on .page-container never clips it.
*/
.music-control {
  display: flex;
  align-items: flex-end;
  gap: 0;
}

.music-btn {
  flex-shrink: 0;
  z-index: 1; /* stay on top of tray during transition */
}

.volume-tray {
  display: flex;
  align-items: center;
  gap: 6px;

  /* Collapsed state */
  max-width: 0;
  overflow: hidden;
  opacity: 0;
  transition:
    max-width 0.22s ease,
    opacity 0.18s ease,
    padding 0.22s ease;
  padding: 0;
  white-space: nowrap;
}

.volume-tray.open {
  max-width: 160px; /* enough for 🔇 + slider + 🔊 */
  opacity: 1;
  padding: 0 6px;
}

.vol-emoji {
  font-size: 0.9rem;
  user-select: none;
  line-height: 1;
}

.volume-slider {
  -webkit-appearance: none;
  appearance: none;
  width: 90px;
  height: 6px;
  border-radius: 3px;
  background: rgba(255, 255, 255, 0.55);
  outline: none;
  cursor: pointer;
  flex-shrink: 0;
}
.volume-slider::-webkit-slider-thumb {
  -webkit-appearance: none;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: #ffb74d;
  cursor: pointer;
  box-shadow: 0 0 0 2px rgba(255, 183, 77, 0.4);
}
.volume-slider::-moz-range-thumb {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: #ffb74d;
  cursor: pointer;
  border: none;
}

/* Individual icon sizes */
.avatar-img {
  width: 90px;
  border-radius: 50%;
}
.speaker-icon {
  height: 50px;
}
.music-icon {
  height: 30px;
}
.notebook-img {
  width: 60px;
}
.help-img {
  width: 30px;
}

/* Responsive */
@media (max-width: 700px) {
  .header {
    padding: 0.75rem 0 0 0.75rem;
  }

  .bottom-bar {
    height: 108px;
    padding: 0 14px 20px;
  }
  .left-controls,
  .right-controls {
    gap: 12px;
    padding-right: 0;
  }

  .avatar-img {
    width: 68px;
  }
  .speaker-icon {
    height: 40px;
  }
  .music-icon {
    height: 26px;
  }
  .notebook-img {
    width: 42px;
  }
  .help-img {
    width: 26px;
  }

  .volume-tray.open {
    max-width: 130px;
  }
  .volume-slider {
    width: 70px;
  }
}
</style>
