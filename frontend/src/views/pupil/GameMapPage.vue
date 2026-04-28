<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { stopApi } from '@/api/stopService'
import type { GetStopsItem } from '@/api/stopService'

const assetImages = import.meta.glob('@/assets/images/*', {
  eager: true,
  import: 'default',
}) as Record<string, string>

const defaultStopImage = '/images/default.png'
const items = ref<GetStopsItem[]>([])

function addItem() {
  items.value.push({
    image: resolveStopImage('/images/stops/datacenter.png'),
    title: 'avatar',
    locked: true,
  })
}

function resolveStopImage(assetUrl: string) {
  if (!assetUrl) {
    return defaultStopImage
  }

  if (/^(https?:|data:|blob:)/.test(assetUrl)) {
    return assetUrl
  }

  if (assetUrl.startsWith('/')) {
    return assetUrl
  }

  if (assetUrl.startsWith('images/')) {
    return `/${assetUrl}`
  }

  const legacyPrefixes = ['@/assets/images/', 'src/assets/images/', 'assets/images/']
  const legacyPrefix = legacyPrefixes.find((prefix) => assetUrl.startsWith(prefix))

  if (legacyPrefix) {
    const fileName = assetUrl.slice(legacyPrefix.length)
    const resolvedAsset = assetImages[`/src/assets/images/${fileName}`]
    return resolvedAsset || `/images/stops/${fileName}`
  }

  return defaultStopImage
}

async function loadItems() {
  const username = localStorage.getItem('username')

  if (!username) {
    console.warn('No username found in localStorage')
    return
  }

  const response = await stopApi.getAvailableStops({
    username,
  })

  items.value = response.data.map((stop) => ({
    image: resolveStopImage(stop.assetUrl),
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
