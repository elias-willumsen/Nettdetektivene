<script setup lang="ts">
import { onMounted, ref } from 'vue'
import DashboardCard from '@/components/teacher/DashboardCard.vue'
import { classroomApi, type Classroom } from '@/api/classroomService'

const classrooms = ref<Classroom[]>([])
const isLoading = ref(false)
const error = ref<string | null>(null)

async function fetchClassrooms() {
  isLoading.value = true
  error.value = null

  try {
    const response = await classroomApi.list()
    classrooms.value = response.data
  } catch (err) {
    error.value = 'Failed to load classrooms'
    console.error('Error fetching classrooms:', err)
  } finally {
    isLoading.value = false
  }
}

onMounted(() => {
  fetchClassrooms()
})
</script>

<template>
  <div class="dashboard-page">
    <div class="header">
      <h1>My Classrooms</h1>
      <p class="subtitle">Manage your classrooms and students</p>
    </div>

    <div v-if="error" class="error-message">{{ error }}</div>

    <div v-if="isLoading" class="loading">Loading classrooms...</div>

    <div v-else class="classroom-grid">
      <DashboardCard
        v-for="classroom in classrooms"
        :key="classroom.id"
        :id="classroom.id"
        :title="classroom.title"
        :description="classroom.description"
      />
      <DashboardCard title="Create Classroom" is-create-button />
    </div>
  </div>
</template>

<style scoped>
.dashboard-page {
  padding: 32px;
  max-width: 1400px;
  margin: 0 auto;
}

.header {
  margin-bottom: 32px;
}

.header h1 {
  margin: 0 0 8px 0;
  font-size: 32px;
  font-weight: 700;
  color: #1f2937;
}

.subtitle {
  margin: 0;
  font-size: 16px;
  color: #6b7280;
}

.error-message {
  background-color: #fee;
  border: 1px solid #fcc;
  color: #c33;
  padding: 12px 16px;
  border-radius: 8px;
  margin-bottom: 16px;
}

.loading {
  text-align: center;
  padding: 48px 16px;
  color: #6b7280;
}

.classroom-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}

@media (max-width: 768px) {
  .dashboard-page {
    padding: 16px;
  }

  .classroom-grid {
    grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
    gap: 16px;
  }
}
</style>