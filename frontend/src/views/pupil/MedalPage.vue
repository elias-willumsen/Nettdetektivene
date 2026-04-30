<script setup lang="ts">
import { onMounted } from 'vue'
import { useHelpStore } from '@/stores/helpStore'

const helpStore = useHelpStore()

onMounted(() => {
  helpStore.setHelpContent({
    title: 'Medaljer',
    text: 'Her vil du kunne se medaljer og merker du har samlet. Medaljene kan brukes til å vise hva du har fullført og mestret i spillet.',
    buttonColor: '#f4a62a',
    backgroundColor: '#fff8cf',
  })
})
</script>

<template></template>

<style scoped></style>