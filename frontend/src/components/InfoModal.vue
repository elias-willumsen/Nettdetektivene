<script setup lang="ts">
import { computed } from 'vue'
import { useModalStore } from '@/stores/modal'

const props = withDefaults(
  defineProps<{
    modalId?: string
  }>(),
  {
    modalId: 'blur-modal',
  },
)

const modalStore = useModalStore()
const isOpen = computed(() => modalStore.isOpen(props.modalId))

function closeModal() {
  modalStore.close(props.modalId)
}
</script>

<template>
  <Teleport to="body">
    <div v-if="isOpen" class="info-modal-overlay" @click="closeModal">
      <div class="info-modal-backdrop"></div>
      <div class="info-modal-panel" @click.stop>
        <div class="info-modal-content">
          <slot></slot>
        </div>
      </div>
    </div>
  </Teleport>
</template>

<style scoped>
.info-modal-overlay {
  position: fixed;
  inset: 0;
  z-index: 1000;
  display: grid;
  place-items: center;
}

.info-modal-backdrop {
  position: absolute;
  inset: 0;
  background: var(--color-modal-backdrop);
  backdrop-filter: blur(var(--blur-normal));
}

.info-modal-panel {
  position: relative;
  z-index: 1;
  background: #fff;
  border-radius: var(--teacher-card-radius);
  overflow: hidden;
}

.info-modal-content {
  border-radius: 0;
}
</style>
