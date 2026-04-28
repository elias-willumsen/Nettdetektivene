<script setup lang="ts">
import NotificationContainer from '@/components/NotificationContainer.vue'
</script>

<template>
	<div class="teacher-layout">
		<NotificationContainer />
		<main class="teacher-content">
			<router-view />
		</main>
	</div>
</template>

<style scoped>

.teacher-layout {
  display: flex;
  flex-direction: column;
  width: 100vw;
  height: 100vh;
  padding: 2rem;
}

</style>