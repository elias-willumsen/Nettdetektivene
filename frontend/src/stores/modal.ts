import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useModalStore = defineStore('modal', () => {
  const openModals = ref(new Set())

  const open = (modalId: String) => {
    openModals.value.add(modalId)
  }

  const close = (modalId: String) => {
    openModals.value.delete(modalId)
  }

  const toggle = (modalId: String) => {
    openModals.value.has(modalId) ? close(modalId) : open(modalId)
  }

  const isOpen = (modalId: String) => {
    return openModals.value.has(modalId)
  }

  const closeAll = (modalId: String) => {
    return openModals.value.clear()
  }

  return { open, close, toggle, isOpen, closeAll }
})
