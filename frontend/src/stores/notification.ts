import { defineStore } from 'pinia'
import { ref, type Ref } from 'vue'

export const useNotificationStore = defineStore('notification', () => {
  let notifications: Ref<{ id: number, message: String }[]> = ref([])
  let nextId = 0

  const showNotification = (message: String, duration: number) => {
    let id = nextId++

    notifications.value.push({ id, message })

    setTimeout(() => {
      deleteNotification(id)
    }, duration
    )
  }

  function deleteNotification(id: number) {
    notifications.value = notifications.value.filter(n => n.id !== id);
  }

  return { notifications, showNotification }
})
