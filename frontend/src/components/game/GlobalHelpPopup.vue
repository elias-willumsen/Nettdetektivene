<script setup lang="ts">
import { useHelpStore } from '@/stores/helpStore'
import IntroPopup from '@/components/game/IntroNotePopup.vue'

const helpStore = useHelpStore()
</script>

<template>
  <IntroPopup
    v-if="helpStore.content"
    :visible="helpStore.isVisible"
    :title="helpStore.content.title"
    :text="helpStore.content.text"
    :img="helpStore.content.img || ''"
    :buttonColor="helpStore.content.buttonColor || '#8166E0'"
    :backgroundColor="helpStore.content.backgroundColor || '#ffffff'"
    :textColor="helpStore.content.textColor || '#000000'"
    @start="helpStore.closeHelp"
  />
</template>