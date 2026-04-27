<script setup lang="ts">
import { computed, ref } from 'vue'
import { useModalStore } from '@/stores/modal'
import BlurModal from '@/components/BlurModal.vue'
import { classroomApi } from '@/api/classroomService'

const modalId = 'create-classroom-modal'
const modalStore = useModalStore()

const formData = ref({
  title: '',
  description: '',
})
const isSubmitting = ref(false)
const error = ref<string | null>(null)

const isOpen = computed(() => modalStore.isOpen(modalId))

async function handleSubmit() {
  if (!formData.value.title.trim()) {
    error.value = 'Classroom title is required'
    return
  }

  isSubmitting.value = true
  error.value = null

  try {
    await classroomApi.create({
      title: formData.value.title,
      description: formData.value.description,
    })
    closeModal()
    const event = new CustomEvent('classroomCreated')
    window.dispatchEvent(event)
  } catch (err) {
    error.value = 'Failed to create classroom'
    console.error('Error creating classroom:', err)
  } finally {
    isSubmitting.value = false
  }
}

function closeModal() {
  modalStore.close(modalId)
  formData.value = { title: '', description: '' }
  error.value = null
}

function openModal() {
  modalStore.open(modalId)
}

defineExpose({ openModal })
</script>

<template>
  <BlurModal :modal-id="modalId">
    <div class="modal-content">
      <h2>Create New Classroom</h2>
      <form @submit.prevent="handleSubmit">
        <div class="form-group">
          <label for="title">Classroom Title</label>
          <input
            id="title"
            v-model="formData.title"
            type="text"
            placeholder="Enter classroom title"
          />
        </div>

        <div class="form-group">
          <label for="description">Description (optional)</label>
          <textarea
            id="description"
            v-model="formData.description"
            placeholder="Enter classroom description"
            rows="4"
          ></textarea>
        </div>

        <div v-if="error" class="error">{{ error }}</div>

        <div class="form-actions">
          <button type="button" @click="closeModal">Cancel</button>
          <button type="submit" :disabled="isSubmitting">
            {{ isSubmitting ? 'Creating...' : 'Create Classroom' }}
          </button>
        </div>
      </form>
    </div>
  </BlurModal>
</template>

<style scoped>
.modal-content {
  padding: 24px;
  max-width: 500px;
}

h2 {
  margin: 0 0 20px 0;
}

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 8px;
  box-sizing: border-box;
}

.error {
  padding: 12px;
  margin-bottom: 16px;
}

.form-actions {
  display: flex;
  gap: 8px;
  justify-content: flex-end;
  margin-top: 24px;
}

.form-actions button {
  padding: 8px 16px;
}
</style>
