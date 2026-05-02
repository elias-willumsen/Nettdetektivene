<template>
  <footer class="bottom-bar">
    <div class="left-controls">
      <div class="profile-control">
        <router-link
          to="/pupil/profile"
          class="profile-link"
          aria-label="Min profil"
          @mouseenter="audio.speak('Min profil')"
          @mouseleave="audio.cancelSpeak()"
        >
          <div class="avatar-footer-viewport">
            <div class="avatar-footer-figure">
              <AvatarFigure
                :gender="footerGender"
                :colors="footerColors"
                :equipped-accessory-key="footerAccessory"
              />
            </div>
          </div>
        </router-link>
        <span class="profile-display-name">{{ footerDisplayName }}</span>
      </div>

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

      <div class="music-control" @mouseenter="showVolume = true" @mouseleave="showVolume = false">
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
        type="button"
        class="icon-btn"
        @click="helpStore.openHelp()"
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
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useAudioStore } from '@/stores/audioStore'
import AvatarFigure from '@/components/avatar/AvatarFigure.vue'
import { avatarApi, type AvatarResponse } from '@/api/avatarService'
import { defaultColors } from '@/components/avatar/avatarFigureConfig'
import { useHelpStore } from '@/stores/helpStore'

const route = useRoute()
const audio = useAudioStore()
const helpStore = useHelpStore()

const showVolume = ref(false)
const footerAvatar = ref<AvatarResponse | null>(null)
const defaultDisplayName = localStorage.getItem('username') || 'Detektiv X'

const footerDisplayName = computed(() => footerAvatar.value?.displayName || defaultDisplayName)
const footerGender = computed(() => footerAvatar.value?.gender || 'Jente')
const footerAccessory = computed(() => footerAvatar.value?.equippedObjectKey || null)
const footerColors = computed(() => ({
  Hudfarge: footerAvatar.value?.skinColor || defaultColors.Hudfarge,
  Hår: footerAvatar.value?.hairColor || defaultColors.Hår,
  Øyne: footerAvatar.value?.eyeColor || defaultColors.Øyne,
  Klær: footerAvatar.value?.clothingColor || defaultColors.Klær,
}))

onMounted(() => {
  void loadFooterAvatar()
})

watch(
  () => route.fullPath,
  () => {
    void loadFooterAvatar()
  },
)

function onVolumeInput(e: Event) {
  audio.setVolume(parseFloat((e.target as HTMLInputElement).value))
}

async function loadFooterAvatar() {
  try {
    const response = await avatarApi.getMine()
    footerAvatar.value = response.data
  } catch {
    footerAvatar.value = null
  }
}
</script>

<style scoped>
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

.profile-control {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.1rem;
  transform: translateY(8px);
}

.profile-link {
  display: flex;
  align-items: flex-end;
  justify-content: center;
  text-decoration: none;
}

.avatar-footer-viewport {
  width: 72px;
  height: 76px;
  overflow: hidden;
  display: flex;
  align-items: flex-start;
  justify-content: center;
}

.avatar-footer-figure {
  width: 92px;
  flex-shrink: 0;
  transform: translateY(10px);
}

.profile-display-name {
  max-width: 92px;
  font-size: 0.8rem;
  font-weight: 700;
  line-height: 1.1;
  text-align: center;
  color: var(--color-ink-strong);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.icon-dimmed {
  opacity: 0.35;
  filter: grayscale(0.7);
}

/* Music control + inline volume tray */
.music-control {
  display: flex;
  align-items: flex-end;
  gap: 0;
}

.music-btn {
  flex-shrink: 0;
  z-index: 1;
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
  max-width: 160px;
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
  .bottom-bar {
    height: 108px;
    padding: 0 14px 20px;
  }
  .left-controls,
  .right-controls {
    gap: 12px;
    padding-right: 0;
  }

  .avatar-footer-viewport {
    width: 58px;
    height: 62px;
  }

  .avatar-footer-figure {
    width: 76px;
    transform: translateY(8px);
  }

  .profile-display-name {
    max-width: 76px;
    font-size: 0.7rem;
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
