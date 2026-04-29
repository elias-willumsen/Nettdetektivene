<script setup lang="ts">
import { onMounted, ref } from 'vue'
import DashboardCard from '@/components/teacher/DashboardCard.vue'
import CreateClassroomModal from '@/components/teacher/CreateClassroomModal.vue'
import { classroomApi, type Classroom } from '@/api/classroomService'
import { useNotificationStore } from '@/stores/notification'

const classrooms = ref<Classroom[]>([])
const isLoading = ref(false)
const notification = useNotificationStore()

async function fetchClassrooms() {
  isLoading.value = true

  try {
    const response = await classroomApi.list()
    classrooms.value = response.data
  } catch (err) {
    notification.showNotification('Kunne ikke laste klasserom', 5000)
    console.error('Feil ved henting av klasserom:', err)
  } finally {
    isLoading.value = false
  }
}

onMounted(() => {
  fetchClassrooms()
  window.addEventListener('classroomCreated', () => {
    fetchClassrooms()
  })
})
</script>

<template>
  <div class="dashboard-page">
    <CreateClassroomModal />

    <header class="page-header">
      <h1 class="page-title">Mine klasserom</h1>
    </header>

    <div v-if="isLoading" class="loading">Laster klasserom...</div>

    <div v-else class="classroom-grid">
      <DashboardCard
        v-for="classroom in classrooms"
        :key="classroom.id"
        :id="classroom.id"
        :title="classroom.title"
        :description="classroom.description"
      />
      <DashboardCard title="Opprett klasserom" description="+" card-action="createClassroom" />
    </div>
  </div>
</template>

<style scoped>
.dashboard-page {
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 1rem;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  margin: 0;
  color: var(--teacher-text-primary);
}

.classroom-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 20px;
}

.loading {
  text-align: center;
  padding: 2rem;
  color: var(--teacher-text-secondary);
  font-size: 1.1rem;
}
</style>
