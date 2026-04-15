<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

function rout() {
    router.push('/nothing')
}
</script>

<template>
  <h1>Ello</h1>
  <button @click="rout">Back To start</button>

</template>

<style scoped>
</style>
