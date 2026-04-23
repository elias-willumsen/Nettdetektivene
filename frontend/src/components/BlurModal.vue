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
        <div v-if="isOpen" class="blur-modal-overlay" @click.self="closeModal">
            <div class="blur-modal-backdrop"></div>
            <div class="blur-modal-panel">
                <div class="blur-modal-content">
                    <slot></slot>
                </div>
            </div>
        </div>
    </Teleport>
</template>

<style scoped>
.blur-modal-overlay {
    position: fixed;
    inset: 0;
    z-index: 1000;
    display: grid;
    place-items: center;
}

.blur-modal-backdrop {
    position: absolute;
    inset: 0;
    background: var(--color-modal-backdrop);
    backdrop-filter: blur(var(--blur-modal-backdrop));
}

.blur-modal-panel {
    position: relative;
    z-index: 1;
    background: #fff;
}

.blur-modal-content {
    color: #000;
}
</style>