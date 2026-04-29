<script setup lang="ts">
import BlurModal from '@/components/BlurModal.vue'
import { useModalStore } from '@/stores/modal'

interface Props {
  modalId: string
  title: string
  confirmText?: string
  confirmLoadingText?: string
  cancelText?: string
  variant?: 'delete' | 'neutral'
  isSubmitting?: boolean
}

interface Emits {
  (e: 'confirm'): void
  (e: 'cancel'): void
}

const props = withDefaults(defineProps<Props>(), {
  confirmText: 'Confirm',
  confirmLoadingText: 'Loading...',
  cancelText: 'Cancel',
  variant: 'delete',
  isSubmitting: false,
})

defineEmits<Emits>()

const modalStore = useModalStore()

function handleCancel() {
  modalStore.close(props.modalId)
}
</script>

<template>
  <BlurModal :modal-id="modalId">
    <section class="modal">
      <header class="modal-header">
        <h3>{{ title }}</h3>
        <button type="button" @click="handleCancel">Lukk</button>
      </header>
      <div class="modal-body">
        <slot></slot>
        <div class="modal-actions">
          <button type="button" class="btn-cancel" @click="handleCancel" :disabled="isSubmitting">
            {{ cancelText }}
          </button>
          <button
            type="button"
            :class="{
              'btn-confirm-delete': variant === 'delete',
              'btn-confirm-neutral': variant === 'neutral',
            }"
            @click="$emit('confirm')"
            :disabled="isSubmitting"
          >
            {{ isSubmitting ? confirmLoadingText : confirmText }}
          </button>
        </div>
      </div>
    </section>
  </BlurModal>
</template>

<style scoped>
.modal {
  background-color: var(--teacher-bg-surface);
  padding: 0;
  max-width: 500px;
  box-shadow: var(--teacher-card-shadow);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem 2rem;
  border-bottom: 1px solid var(--teacher-border-card);
  background-color: var(--teacher-bg-layout);
}

.modal-header h3 {
  margin: 0;
  color: var(--teacher-text-primary);
  font-size: 1.3rem;
}

.modal-header button {
  padding: 0.4rem 0.8rem;
  background-color: transparent;
  color: var(--teacher-text-secondary);
  border: 1px solid var(--teacher-border-card);
  border-radius: var(--radius-md);
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s;
  font-size: 0.85rem;
}

.modal-header button:hover {
  background-color: var(--teacher-border-card);
  color: var(--teacher-text-primary);
}

.modal-body {
  color: var(--teacher-text-secondary);
  line-height: 1.6;
  padding: 2rem;
}

.modal-body p {
  margin: 0.5rem 0;
}

.modal-body p:first-child {
  margin-top: 0;
}

.modal-body p:last-of-type {
  margin-bottom: 0;
}

.modal-actions {
  display: flex;
  gap: 0.75rem;
  justify-content: flex-end;
  padding: 1.5rem 2rem;
}

.btn-cancel {
  padding: 0.5rem 1.5rem;
  background-color: var(--teacher-btn-secondary-bg);
  color: var(--teacher-btn-secondary-text);
  border: 1px solid var(--teacher-border-card);
  border-radius: var(--radius-md);
  cursor: pointer;
  font-weight: 500;
  font-size: 0.9rem;
  transition: all 0.2s;
}

.btn-cancel:hover:not(:disabled) {
  background-color: var(--teacher-border-card);
}

.btn-cancel:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-confirm-delete {
  padding: 0.5rem 1.5rem;
  background-color: var(--teacher-btn-danger-bg);
  color: white;
  border: none;
  border-radius: var(--radius-md);
  cursor: pointer;
  font-weight: 500;
  font-size: 0.9rem;
  transition: background-color 0.2s;
}

.btn-confirm-delete:hover:not(:disabled) {
  background-color: var(--teacher-btn-danger-hover);
}

.btn-confirm-delete:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-confirm-neutral {
  padding: 0.5rem 1.5rem;
  background-color: transparent;
  color: var(--teacher-btn-danger-text);
  border: 2px solid var(--teacher-btn-danger-text);
  border-radius: var(--radius-md);
  cursor: pointer;
  font-weight: 500;
  font-size: 0.9rem;
  transition: all 0.2s;
}

.btn-confirm-neutral:hover:not(:disabled) {
  background-color: var(--teacher-btn-danger-light-bg);
  border-color: var(--teacher-btn-danger-hover);
  color: var(--teacher-btn-danger-hover);
}

.btn-confirm-neutral:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  border-color: #ccc;
  color: #999;
}
</style>
