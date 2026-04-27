<script setup lang="ts">
import { useRoute } from 'vue-router'

const route = useRoute()
const classroomId = route.params.classroomId as string
</script>

<template>
  <div class="manage-classroom-page">
    <h1>Manage Classroom</h1>
    <p>Classroom ID: {{ classroomId }}</p>
    <!-- Manage classroom content will be added here -->
  </div>
</template>

<style scoped>
.manage-classroom-page {
  padding: 24px;
}

h1 {
  margin-top: 0;
}
</style>
