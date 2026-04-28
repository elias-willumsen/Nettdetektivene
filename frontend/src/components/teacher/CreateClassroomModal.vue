<script setup lang="ts">
import { computed, ref } from 'vue'
import { useModalStore } from '@/stores/modal'
import { useNotificationStore } from '@/stores/notification'
import BlurModal from '@/components/BlurModal.vue'
import { classroomApi } from '@/api/classroomService'

const modalId = 'create-classroom-modal'
const modalStore = useModalStore()
const notification = useNotificationStore()

const formData = ref({
  title: '',
  description: '',
})
const isSubmitting = ref(false)

const isOpen = computed(() => modalStore.isOpen(modalId))

async function handleSubmit() {
  if (!formData.value.title.trim()) {
    notification.showNotification('Classroom title is required', 3000)
    return
  }

  isSubmitting.value = true

  try {
    await classroomApi.create({
      title: formData.value.title,
      description: formData.value.description,
    })
    closeModal()
    const event = new CustomEvent('classroomCreated')
    window.dispatchEvent(event)
  } catch (err) {
    notification.showNotification('Failed to create classroom', 5000)
    console.error('Error creating classroom:', err)
  } finally {
    isSubmitting.value = false
  }
}

function closeModal() {
  modalStore.close(modalId)
  formData.value = { title: '', description: '' }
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
</style>