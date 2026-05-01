<script setup lang="ts">
type StopItem = {
  title: string
  image: string
  locked: boolean
}

defineProps<{
  items: StopItem[]
}>()
</script>

<template>
  <div v-for="(item, index) in items" :key="index" class="item">
    <div class="image-container">
      <img :src="item.image" :alt="item.title" class="stop-img" />
      <img v-if="item.locked" src="@/assets/images/lock.svg" alt="Locked" class="lock-img" />
    </div>

    <h2>{{ item.title }}</h2>
  </div>
</template>

<style>
.stop-img {
  width: 10vw;
  height: auto;
}
.lock-img {
  width: 10vw;
  height: auto;
}
.image-container {
  position: absolute;
}
</style>
