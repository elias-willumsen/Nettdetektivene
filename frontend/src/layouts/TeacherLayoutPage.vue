<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import NotificationContainer from '@/components/NotificationContainer.vue'
import { useAuthStore } from '@/stores/auth'
import { schoolApi } from '@/api/schoolService'
import type { SchoolResponse } from '@/api/schoolService'

const router = useRouter()
const authStore = useAuthStore()
const school = ref<SchoolResponse | null>(null)

onMounted(async () => {
  try {
    const response = await schoolApi.getMe()
    school.value = response.data
  } catch (error) {
    console.error('Failed to load school:', error)
  }
})

async function handleLogout() {
  await authStore.logout()
  router.push('/login')
}
</script>

<template>
  <div class="teacher-layout">
    <NotificationContainer />
    <nav class="teacher-navbar">
      <div class="navbar-left">
        <div class="teacher-info">
          <div class="teacher-name">{{ authStore.username }}</div>
          <div class="school-name">{{ school?.schoolName || 'Loading...' }}</div>
        </div>
      </div>
      <button class="logout-button" @click="handleLogout">Log Out</button>
    </nav>
    <main class="teacher-content">
      <router-view />
    </main>
  </div>
</template>

<style scoped>
.teacher-layout {
  display: flex;
  flex-direction: column;
  width: 100vw;
  height: 100vh;
  padding: 0;
  background-color: var(--teacher-bg-layout);
}

.teacher-navbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 2rem;
  height: var(--teacher-navbar-height);
  background-color: var(--teacher-bg-navbar);
  border-bottom: 1px solid var(--teacher-border-navbar);
  box-shadow: var(--teacher-navbar-shadow);
}

.navbar-left {
  display: flex;
  align-items: center;
}

.teacher-info {
  display: flex;
  flex-direction: column;
}

.teacher-name {
  font-weight: 600;
  font-size: 1rem;
  color: var(--teacher-text-primary);
}

.school-name {
  font-size: 0.875rem;
  color: var(--teacher-text-secondary);
}

.logout-button {
  padding: 0.5rem 1.5rem;
  background-color: var(--teacher-btn-primary-bg);
  color: var(--color-white);
  border: none;
  border-radius: var(--radius-md);
  font-size: 0.9rem;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.2s;
}

.logout-button:hover {
  background-color: var(--teacher-btn-primary-hover);
}

.teacher-content {
  flex: 1;
  overflow-y: auto;
  padding: var(--teacher-content-padding);
}
</style>
