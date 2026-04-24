<template>
  <div class="page-container">
    <header class="header" :class="props.variant">
      <button @click="$router.back()" class="btn-return" :class="props.variant">
        Tilbake
      </button>
    </header>

    <main class="content">
      <slot></slot>
    </main>

    <footer class="bottom-bar">
      <div class="left-controls">
        <button class="icon-btn">
          <router-link to="/pupilProfile">
            <img src="../../assets/images/avatar_icon.png" alt="User Avatar" class="avatar-img" />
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
        <router-link to="/pupilHelp" class="icon-btn">
          <img src="@/assets/images/question_icon.png" alt="Help" class="help-img" />
        </router-link>
        <router-link to="/pupilNote" class="icon-btn notebook-btn">
          <img src="@/assets/images/notebook_icon.png" alt="Notebook" class="notebook-img" />
        </router-link>
      </div>
    </footer>
  </div>
</template>
<script setup lang="ts">
  import {computed} from 'vue';

  const props = defineProps<{
    bgImage?: string
    variant?: 'default' | 'post-office' | 'photographer' | 'news-quarter'
  }>()

  const layoutStyle = computed(() => {
  if (!props.bgImage) return {};

  return {
  '--page-bg': `url(${props.bgImage})`
};
});
</script>

<style scoped>
.btn-return {
  padding: 10px 18px;
  border: none;
  border-radius: 14px;
  background: rgba(220, 220, 220, 0.95);
  color: var(--color-submit-text);
  font-size: 0.95rem;
  font-weight: 700;
  cursor: pointer;
}

.header {
  position: absolute;
  left: 12px;
  z-index: 20;
}

.page-container {
  position: relative;
  height: 100vh;
  overflow: hidden;
}

.content {
  position: relative;
  height: 100%;
  overflow-y: auto;
  min-height: 0;
  padding: 12px 20px 130px;
  box-sizing: border-box;
}

.bottom-bar {
  position: absolute;
  left: 0;
  right: 0;
  bottom: -1px;
  background-color: rgba(101, 101, 101, 0.4);
  width: 100%;
  height: 130px;
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  padding-bottom: 10px;
  padding-left: 20px;
  padding-right: 20px;
  box-sizing: border-box;
  z-index: 10;

  -webkit-mask-image: radial-gradient(60% 60px at 50% 0%, transparent 95%, black 100%);
  mask-image: radial-gradient(60% 50px at 50% 0%, transparent 95%, black 100%);
}
.left-controls, .right-controls {
  display: flex;
  align-items: flex-end;
  gap: 25px;
  padding-right: 40px;
}
.icon-btn {
  width: auto;
  background: none;
  border: none;
  cursor: pointer;
  outline: none;
  display: flex;
  align-items: flex-end;
  justify-content: center;
  padding: 0;
}
.help-img{
  height: 30px;
}
.speaker-icon{
  height: 50px;
  padding-bottom:5px;
}
.music-icon{
  height: 30px;
  padding-bottom:10px;
}
.avatar-img {
  width: 80px;
  border-radius: 50%;
}
.notebook-img {
  width: 60px;
}
.help-img{
  width: 30px;
}

.btn-return.post-office {
  background: var(--color-text-heading);
  color: var(--color-page-bg);
  border-radius: 16px;
  margin-top: 15px;
  padding: 12px 22px;
  font-size: 1.5rem;
  font-weight: 700;
}

.btn-return.post-office:hover {
  background: var(--color-text-muted);
}

.header.post-office {
  left: 20px;
}

.btn-return.photographer {
  background-color: var(--color-primary-blue);
  border: 2px solid var(--color-primary-blue-dark);
  color: #D8F3FA;
  border-radius: 16px;
  margin-top: 15px;
  padding: 12px 22px;
  font-size: 1.5rem;
  font-weight: 700;
}

.btn-return.photographer:hover {
  background: var(--color-primary-blue-dark);
}

.btn-return.news-quarter {
  background:var(--color-news-quarter);
  border: 2px solid var(--color-news-hover);
  color: var(--color-bg-news);
  border-radius: 16px;
  margin-top: 15px;
  padding: 12px 22px;
  font-size: 1.5rem;
  font-weight: 700;
}

.btn-return.news-quarter:hover {
  background: var(--color-news-hover);
}

@media (max-width: 880px) {

  .header {
    position: absolute;
    top: 0;
    left: 0;
    z-index: 20;
    padding: 8px 0 6px;
    background: transparent;
  }

  .btn-return {
    padding: 8px 14px;
    font-size: 0.85rem;
    border-radius: 12px;
    margin-left: 10px;
  }

  .content {
    padding-top: 52px;
  }

  .bottom-bar {
    height: 120px;
    padding: 0 14px 16px;
  }

  .left-controls,
  .right-controls {
    gap: 16px;
    padding-right: 0;
  }

  .avatar-img {
    width: 64px;
  }

  .speaker-icon {
    height: 38px;
  }

  .music-icon {
    height: 24px;
  }

  .help-img {
    width: 24px;
    height: 24px;
  }

  .notebook-img {
    width: 44px;
  }

  .content {
    padding-bottom: 120px;
  }
}

@media (max-width: 600px) {
  .bottom-bar {
    height: 120px;
    padding: 0 10px 12px;
  }

  .left-controls,
  .right-controls {
    gap: 12px;
  }

  .avatar-img {
    width: 65px;
  }

  .speaker-icon {
    height: 45px;
  }

  .music-icon {
    height: 25px;
  }

  .help-img {
    width: 30px;
    height: 30px;
  }

  .notebook-img {
    width: 38px;
  }

  .content {
    padding-bottom: 110px;
  }
}
</style>
