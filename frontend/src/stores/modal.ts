import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

export const useModalStore = defineStore('modal', () => {
  const openModals = ref(new Set<string>())
  const openModalList = computed(() => openModals.value)

  const open = (modalId: string) => {
    openModals.value.add(modalId)
  }

  const close = (modalId: string) => {
    openModals.value.delete(modalId)
  }

  const toggle = (modalId: string) => {
    openModals.value.has(modalId) ? close(modalId) : open(modalId)
  }

  const isOpen = (modalId: string) => {
    return openModals.value.has(modalId)
  }

  const closeAll = () => {
    return openModals.value.clear()
  }

  return { openModalList, open, close, toggle, isOpen, closeAll }
})
