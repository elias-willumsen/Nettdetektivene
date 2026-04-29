<script setup lang="ts">
import { useNotificationStore } from '@/stores/notification'

const notification = useNotificationStore()
</script>

<template>
  <div class="notification-container">
    <div v-for="notif in notification.notificationList" :key="notif.id" class="notification">
      {{ notif.message }}
    </div>
  </div>
</template>

<style scoped>
.notification-container {
  position: fixed;
  top: 20px;
  right: 20px;
  z-index: 1000;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.notification {
  padding: 12px 16px;
  background-color: var(--color-border);
  color: var(--color-white);
  border-radius: var(--btn-radius);
  box-shadow: var(--shadow-paper);
  max-width: 400px;
  word-break: break-word;
}
</style>
