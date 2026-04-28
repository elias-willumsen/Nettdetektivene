<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { classroomApi, type Classroom } from '@/api/classroomService'

const route = useRoute()
const classroomId = route.params.classroomId as string

const classroom = ref<Classroom | null>(null)
const isLoading = ref(false)
const isSubmitting = ref(false)
const error = ref<string | null>(null)
const submitError = ref<string | null>(null)
const submitSuccess = ref<string | null>(null)
const username = ref('')

const pupils = computed(() => {
  if (!classroom.value?.pupilUsernames) {
    return []
  }

  return [...classroom.value.pupilUsernames].sort((a, b) => a.localeCompare(b))
})

async function fetchClassroom() {
  isLoading.value = true
  error.value = null

  try {
    const response = await classroomApi.getById(classroomId)
    classroom.value = response.data
  } catch (err) {
    error.value = 'Failed to load classroom details'
    console.error('Error loading classroom:', err)
  } finally {
    isLoading.value = false
  }
}

async function handleAddPupil() {
  const trimmedUsername = username.value.trim()
  submitError.value = null
  submitSuccess.value = null

  if (!trimmedUsername) {
    submitError.value = 'Username is required'
    return
  }

  isSubmitting.value = true

  try {
    const response = await classroomApi.addPupil(classroomId, { username: trimmedUsername })
    classroom.value = response.data as Classroom
    username.value = ''
    submitSuccess.value = `${trimmedUsername} added to classroom`
  } catch (err) {
    submitError.value = 'Failed to add pupil. Make sure the username exists.'
    console.error('Error adding pupil:', err)
  } finally {
    isSubmitting.value = false
  }
}

onMounted(() => {
  fetchClassroom()
})
</script>

<template>
  <div class="manage-classroom-page">
    <h1>Manage Classroom</h1>

    <p v-if="classroom">Classroom: {{ classroom.title }}</p>
    <p class="classroom-id">Classroom ID: {{ classroomId }}</p>

    <div v-if="error" class="error-message">{{ error }}</div>

    <div v-if="isLoading" class="loading">Loading classroom...</div>

    <section v-else class="pupil-section">
      <h2>Pupils</h2>

      <p v-if="pupils.length === 0" class="empty-state">
        No pupils have been added to this classroom yet.
      </p>

      <ul v-else class="pupil-list">
        <li v-for="pupil in pupils" :key="pupil" class="pupil-item">
          {{ pupil }}
        </li>
      </ul>
    </section>

    <section class="add-pupil-section">
      <h2>Add Pupil</h2>

      <form class="add-pupil-form" @submit.prevent="handleAddPupil">
        <label for="username">Username</label>
        <input
          id="username"
          v-model="username"
          type="text"
          placeholder="Enter pupil username"
          :disabled="isSubmitting"
        />

        <div v-if="submitError" class="error-message">{{ submitError }}</div>
        <div v-if="submitSuccess" class="success-message">{{ submitSuccess }}</div>

        <button type="submit" :disabled="isSubmitting">
          {{ isSubmitting ? 'Adding...' : 'Add Pupil' }}
        </button>
      </form>
    </section>
  </div>
</template>

<style scoped>
.manage-classroom-page {
  padding: 24px;
  max-width: 900px;
  margin: 0 auto;
}

h1 {
  margin-top: 0;
}

h2 {
  margin: 0 0 12px 0;
}

.classroom-id {
  margin-top: 0;
}

.pupil-section,
.add-pupil-section {
  margin-top: 24px;
}

.loading,
.empty-state {
  padding: 12px 0;
}

.pupil-list {
  margin: 0;
  padding-left: 20px;
}

.pupil-item {
  margin-bottom: 8px;
}

.add-pupil-form {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-width: 360px;
}

.add-pupil-form input {
  padding: 8px;
}

.add-pupil-form button {
  padding: 10px 16px;
  width: fit-content;
}

.error-message {
  padding: 10px 12px;
}

.success-message {
  padding: 10px 12px;
}
</style>
