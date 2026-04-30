<script setup lang="ts">
import type { GetStopsItem } from '@/api/stopService'

defineProps<{
  items: GetStopsItem[]
}>()
</script>

<template>
  <div>
    <div v-for="(item, index) in items" :key="index" class="item">
      <div class="image-container">
        <img :src="item.image" :alt="item.title" class="stop-img" />
        <img v-if="item.locked" src="@/assets/images/lock.svg" alt="Locked" class="lock-img" />
      </div>

      <h2>{{ item.title }}</h2>
    </div>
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
