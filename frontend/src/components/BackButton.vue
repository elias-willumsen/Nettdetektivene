<script setup lang="ts">
interface Props {
  onClick?: () => void
}

defineProps<Props>()
</script>

<template>
  <button type="button" class="back-button" @click="onClick">
    <svg
      width="24"
      height="24"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      stroke-width="2"
      stroke-linecap="round"
      stroke-linejoin="round"
      class="back-arrow"
    >
      <path d="M15 19l-7-7 7-7" />
    </svg>
  </button>
</template>

<style scoped>
.back-button {
  background: none;
  border: none;
  padding: 0;
  cursor: pointer;
  color: var(--color-text);
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
