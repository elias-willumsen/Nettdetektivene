<script setup lang="ts">
import { onMounted } from 'vue'
import { useHelpStore } from '@/stores/helpStore'

const helpStore = useHelpStore()

onMounted(() => {
  helpStore.setHelpContent({
    title: 'Mine notater',
    text: 'Her vil du kunne se nyttige tips og kunnskap du har samlet mens du spiller. Notatblokken er ment å hjelpe deg å huske det du lærer om falske nyheter, phishing, KI-bilder og trygg nettbruk.',
    buttonColor: '#8f6b3d',
    backgroundColor: '#fff8cf',
  })
})
</script>

<template></template>

<style scoped></style>