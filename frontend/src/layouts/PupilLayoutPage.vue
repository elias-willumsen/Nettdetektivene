<template>
  <div class="page-container" :class="layoutVariant">
    <header class="header" :class="layoutVariant">
      <button
        @click="$router.back()"
        class="btn-return"
        :class="layoutVariant"
      >
        Tilbake
      </button>
    </header>

    <main class="content" :class="layoutVariant">
      <router-view />
    </main>

    <footer class="bottom-bar">
      <div class="left-controls">
        <button class="icon-btn">
          <router-link to="/pupil/profile">
            <img src="@/assets/images/avatar_icon.png" alt="User Avatar" class="avatar-img" />
          </router-link>
        </button>
        <button class="icon-btn">
          <img src="@/assets/images/speaker_icon.png" alt="Volume" class="speaker-icon" />
        </button>
        <button class="icon-btn">
          <img src="@/assets/images/music_icon.png" alt="Music" class="music-icon" />
        </button>
      </div>

      <div class="right-controls">
        <router-link to="/pupil/help" class="icon-btn">
          <img src="@/assets/images/question_icon.png" alt="Help" class="help-img" />
        </router-link>
        <router-link to="/pupil/note" class="icon-btn notebook-btn">
          <img src="@/assets/images/notebook_icon.png" alt="Notebook" class="notebook-img" />
        </router-link>
      </div>
    </footer>
  </div>
</template>
<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()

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

const props = defineProps<{
  bgImage?: string
}>()

const layoutStyle = computed(() => {
  if (!props.bgImage) return {}

  return {
    '--page-bg': `url(${props.bgImage})`,
  }
})
</script>

<style scoped>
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
  padding: 0;
  border-bottom-left-radius: 0;
  border-bottom-right-radius: 0;
}

.btn-return {
  pointer-events: auto;
}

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
  padding-bottom: 30px;
  padding-left: 20px;
  padding-right: 20px;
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
.help-img {
  height: 30px;
}
.speaker-icon {
  height: 50px;
}
.music-icon {
  height: 30px;
}
.avatar-img {
  width: 90px;
  border-radius: 50%;
}
.notebook-img {
  width: 60px;
}
.help-img {
  width: 30px;
}

@media (max-width: 700px) {
  .header {
    padding: 0.75rem 0 0 0.75rem;
  }

  .bottom-bar {
    height: 108px;
    padding-bottom: 20px;
    padding-left: 14px;
    padding-right: 14px;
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
}
</style>
