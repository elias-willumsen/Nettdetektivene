<script setup lang="ts">
import { onMounted } from 'vue'
import { useNotebookStore } from '@/stores/notebookStore'

const notebookStore = useNotebookStore()

onMounted(() => {
  notebookStore.loadNotebook()
})
</script>
<template>
    <section v-for="section in notebookStore.sections" :key="section.stopPointIndex">
      <h2>{{ section.name }}</h2>
    
      <p v-if="section.tips.length === 0">
        Ingen tips låst opp enda.
      </p>
  
      <article v-for="tip in section.tips" :key="tip.taskNumber">
        <h3>Oppgave {{ tip.taskNumber }}: {{ tip.title }}</h3>
        <p>{{ tip.tip }}</p>
      </article>
    </section>
</template>
<style></style>
