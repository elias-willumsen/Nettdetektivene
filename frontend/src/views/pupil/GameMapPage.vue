<script setup lang="ts">
import { ref } from 'vue'

console.debug('Yo. This is Feinberg.')

const items = ref<
  {
    image: string
    title: string
    lock: boolean
  }[]
>([])

function addItem() {
  items.value.push({ image: '@/assets/images/datacenter.png', title: 'avatar', lock: true })
}

async function loadItems() {}
</script>
<template>
  <button @click="addItem">Click me!</button>
  <div v-for="(item, index) in items" :key="index">
    <img :src="item.image" :alt="item.title" />
    <h2>{{ item.title }}</h2>
    <img v-if="item.lock" src="@/assets/images/lock.svg" />
  </div>
</template>
<style scoped></style>
