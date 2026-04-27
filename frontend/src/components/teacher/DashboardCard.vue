<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useModalStore } from '@/stores/modal'

interface Props {
  id?: string
  title: string
  description?: string
  isCreateButton?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  isCreateButton: false,
})

const router = useRouter()
const modalStore = useModalStore()

function handleClick() {
  if (props.isCreateButton) {
    modalStore.open('create-classroom-modal')
    return
  }

  if (props.id) {
    router.push({
      name: 'manageClassroom',
      params: { classroomId: props.id },
    })
  }
}
</script>

<template>
  <div class="dashboard-card" @click="handleClick">
    <div class="card-content">
      <h3 class="card-title">{{ title }}</h3>
      <p v-if="description && !isCreateButton" class="card-description">{{ description }}</p>
      <div v-if="isCreateButton" class="create-icon">+</div>
    </div>
  </div>
</template>

<style scoped>
.dashboard-card {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 200px;
}

.card-content {
  width: 100%;
  text-align: center;
}

.card-title {
  margin: 0 0 12px 0;
}

.card-description {
  margin: 0;
  line-height: 1.4;
}

.create-icon {
  line-height: 1;
}
</style>
