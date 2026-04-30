<script setup lang="ts">
defineProps<{
  visible: boolean
  title: string
  text: string
  buttonColor?: string
  img?: string
  backgroundColor?: string
  textColor?: string
}>()

const emit = defineEmits(['start'])

const getImageUrl = (name: string) => {
  return new URL(`../../assets/images/${name}`, import.meta.url).href;
};
</script>

<template>
  <div v-if="visible" class="intro-popup-overlay">
    <div class="intro-popup-card" :style="{ borderColor: buttonColor || '#8BEB75', backgroundColor: backgroundColor || '#fff'}">
      <h2 class="intro-popup-title" :style="{color: textColor ||'#444' }">{{ title }}</h2>
      <p class="intro-popup-text" :style="{color: textColor ||'#444' }">{{ text }}</p>
      <img v-if="img" :src="getImageUrl(img)" alt="datatyven">

      <button
        class="intro-popup-button"
        :style="{ backgroundColor: buttonColor || '#8BEB75' }"
        @click="emit('start')"
      >
        Start oppdrag
      </button>
    </div>
  </div>
</template>

<style scoped>
.intro-popup-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  padding: 20px;
}

.intro-popup-card {
  background: white;
  border: 4px solid;
  border-radius: 24px;
  padding: 30px;
  max-width: 550px;
  width: 100%;
  text-align: center;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
}

.intro-popup-title {
  font-family: 'Georgia', serif;
  font-size: 2rem;
  margin-bottom: 15px;
}

.intro-popup-text {
  font-size: 1.1rem;
  line-height: 1.6;
  margin-bottom: 25px;
}

.intro-popup-button {
  color: white;
  border: none;
  border-radius: 50px;
  padding: 12px 40px;
  font-size: 1.1rem;
  font-weight: bold;
  cursor: pointer;
  transition: transform 0.2s;
}

.intro-popup-button:hover {
  transform: scale(1.05);
}
img {
  height: 15vh;
  width: auto;

}
</style>
