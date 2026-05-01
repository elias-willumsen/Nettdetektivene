<script setup lang="ts">
import { onMounted } from 'vue'
import { useNotebookStore } from '@/stores/notebookStore'
import { useHelpStore } from '@/stores/helpStore'

const notebookStore = useNotebookStore()
const helpStore = useHelpStore()

onMounted(() => {
  helpStore.setHelpContent({
    title: 'Mine notater',
    text: 'Her finner du tipsene du har låst opp ved å fullføre oppgaver i spillet. Tipsene vises under riktig stoppested, og nye tips dukker opp automatisk når du fullfører flere oppgaver.',
    buttonColor: '#8166E0',
    backgroundColor: '#f4efff',
  })

  notebookStore.loadNotebook()
})
</script>
<template>
  <section v-for="section in notebookStore.sections" :key="section.stopPointIndex">
    <h2>{{ section.name }}</h2>

    <p v-if="section.tips.length === 0">Ingen tips låst opp enda.</p>

    <article v-for="tip in section.tips" :key="tip.taskNumber">
      <h3>Oppgave {{ tip.taskNumber }}: {{ tip.title }}</h3>
      <p>{{ tip.tip }}</p>
    </article>
  </section>
</template>
<style></style>
