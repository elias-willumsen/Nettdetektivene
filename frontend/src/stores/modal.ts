import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

export const useModalStore = defineStore('modal', () => {
  const openModals = ref(new Set())
  const openModalList = computed(() => openModals.value)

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

  const closeAll = () => {
    return openModals.value.clear()
  }

  return { openModalList, open, close, toggle, isOpen, closeAll }
})
