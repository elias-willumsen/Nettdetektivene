<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useModalStore } from '@/stores/modal'

interface Props {
  id?: string
  title: string
  description?: string
  cardAction?: 'navigate' | 'createClassroom'
}

const props = withDefaults(defineProps<Props>(), {
  cardAction: 'navigate',
})

const router = useRouter()
const modalStore = useModalStore()

function handleClick() {
  if (props.cardAction === 'createClassroom') {
    modalStore.open('create-classroom-modal')
    return
  }

  if (props.id) {
    router.push({
      name: 'manageClassroom',
      params: {
        classroomId: props.id,
        classroomName: props.title,
      },
    })
  }
}
</script>

<template>
  <div class="dashboard-card" @click="handleClick">
    <div class="card-content">
      <h3 class="card-title">{{ title }}</h3>
      <p v-if="description" class="card-description">{{ description }}</p>
    </div>
  </div>
</template>

<style scoped>
.dashboard-card {
  border: 1px solid var(--teacher-border-card);
  border-radius: var(--teacher-card-radius);
  padding: 20px;
  cursor: pointer;
  transition: all 0.2s ease;
  min-height: 150px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  background-color: var(--teacher-bg-card);
  box-shadow: var(--teacher-card-shadow);
}

.dashboard-card:hover {
  border-color: var(--teacher-primary);
  box-shadow: var(--teacher-card-shadow-hover);
  transform: translateY(-2px);
}

.card-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  margin: 0;
  color: var(--teacher-text-primary);
  text-align: center;
}

.card-description {
  font-size: 14px;
  color: var(--teacher-text-secondary);
  margin: 0;
  line-height: 1.4;
  text-align: center;
}
</style>
