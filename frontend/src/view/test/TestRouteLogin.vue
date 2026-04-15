<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

function rout() {
    router.push('/test')
}
</script>

<template>
    <h1>Ello</h1>
    <button @click="rout">Login</button>
</template>

<style scoped>
</style>
