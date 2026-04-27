<script setup lang="ts">
import { onMounted, ref } from 'vue'
import api from '@/api/index'
// import StopService from '@/api/stopService'

console.debug('Yo. This is Feinberg.')

const items = ref<
  {
    title: string
    image: string
    locked: boolean
  }[]
>([])

function addItem() {
  items.value.push({ image: '@/assets/images/datacenter.png', title: 'avatar', locked: true })
}

async function loadItems() {
  const username = localStorage.getItem('username')
  const response = await api.post('stop/available', {
    username,
  })

  items.value = response.data.map((stop: { assetUrl: string; title: string; locked: boolean }) => ({
    image: stop.assetUrl,
    title: stop.title,
    locked: stop.locked,
  }))

  console.debug(response.data)
}

onMounted(() => {
  loadItems()
})
</script>
<template>
  <button @click="addItem">Click me!</button>
  <div v-for="(item, index) in items" :key="index">
    <img :src="item.image" :alt="item.title" />
    <h2>{{ item.title }}</h2>
    <img v-if="item.locked" src="@/assets/images/lock.svg" />
  </div>
</template>
<style scoped></style>
