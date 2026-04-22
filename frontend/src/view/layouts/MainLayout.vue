<template>
  <div class="page-container">
    <header class="header">
      <button @click="$router.back()" class="btn-return">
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

  const props = defineProps
  <
  {
  bgImage?: string
  }>();

  const layoutStyle = computed(() => {
  if (!props.bgImage) return {};

  return {
  '--page-bg': `url(${props.bgImage})`
};
});
</script>

<style scoped>
.page-container {
  display: grid;
  grid-template-rows: auto 1fr auto;
  height: 100vh;
  overflow: hidden;
}

.content {
  overflow-y: auto;
  min-height: 0;
  padding: 20px;
  border-bottom-left-radius: 0;
  border-bottom-right-radius: 0;
}

.bottom-bar {
  background-color: rgba(101, 101, 101, 0.4);
  width: 100%;
  height: 100px;
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  padding-bottom: 30px;
  padding-left: 20px;
  padding-right: 20px;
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
.help-img{
  height: 30px;
}
.speaker-icon{
  height: 50px;
}
.music-icon{
  height: 30px;
}
.avatar-img {
  width: 90px;
  border-radius: 50%;
}
.notebook-img {
  width: 60px;
}
.help-img{
  width: 30px;
}
</style>
