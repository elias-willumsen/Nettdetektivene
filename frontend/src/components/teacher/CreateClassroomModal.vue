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
    notification.showNotification('Må fylle ut klasseromnavn', 3000)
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
    notification.showNotification('Kunne ikke opprette klasserom', 5000)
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
      <h2>Opprett Nytt Klasserom</h2>
      <form @submit.prevent="handleSubmit">
        <div class="form-group">
          <label for="title">Klasseromnavn</label>
          <input
            id="title"
            v-model="formData.title"
            type="text"
            placeholder="Skriv inn klasseromnavn"
          />
        </div>

        <div class="form-group">
          <label for="description">Beskrivelse (valgfritt)</label>
          <textarea
            id="description"
            v-model="formData.description"
            placeholder="Skriv inn beskrivelse for klasserommet"
            rows="4"
          ></textarea>
        </div>

        <div class="form-actions">
          <button type="button" @click="closeModal">Avbryt</button>
          <button type="submit" :disabled="isSubmitting">
            {{ isSubmitting ? 'Laster...' : 'Opprett Klasserom' }}
          </button>
        </div>
      </form>
    </div>
  </BlurModal>
</template>

<style scoped>
.modal-content {
  background-color: var(--teacher-bg-surface);
  padding: 0;
  max-width: 500px;
  box-shadow: var(--teacher-card-shadow);
}

.modal-content h2 {
  color: var(--teacher-text-primary);
  margin: 0;
  padding: 1.5rem 2rem;
  font-size: 1.3rem;
  background-color: var(--teacher-bg-layout);
  border-bottom: 1px solid var(--teacher-border-card);
}

form {
  padding: 2rem;
}

.form-group {
  margin-bottom: 1.5rem;
}

.form-group:last-of-type {
  margin-bottom: 0;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  color: var(--teacher-text-primary);
  font-weight: 500;
  font-size: 0.9rem;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid var(--teacher-border-card);
  border-radius: var(--radius-md);
  font-family: inherit;
  font-size: 0.9rem;
  color: var(--teacher-text-primary);
  background-color: var(--teacher-bg-layout);
  transition: border-color 0.2s;
  box-sizing: border-box;
}

.form-group input:focus,
.form-group textarea:focus {
  outline: none;
  border-color: var(--teacher-primary);
  background-color: var(--teacher-bg-surface);
}

.form-group input::placeholder,
.form-group textarea::placeholder {
  color: var(--teacher-text-muted);
}

.form-actions {
  display: flex;
  gap: 0.75rem;
  justify-content: flex-end;
  padding: 1.5rem 2rem;
  margin: -2rem -2rem 0 -2rem;
}

.form-actions button {
  padding: 0.5rem 1.5rem;
  border-radius: var(--radius-md);
  font-size: 0.9rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  border: none;
}

.form-actions button[type='button'] {
  background-color: var(--teacher-btn-secondary-bg);
  color: var(--teacher-btn-secondary-text);
  border: 1px solid var(--teacher-border-card);
}

.form-actions button[type='button']:hover {
  background-color: var(--teacher-border-card);
}

.form-actions button[type='submit'] {
  background-color: var(--teacher-btn-primary-bg);
  color: var(--color-white);
}

.form-actions button[type='submit']:hover:not(:disabled) {
  background-color: var(--teacher-btn-primary-hover);
}

.form-actions button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>
