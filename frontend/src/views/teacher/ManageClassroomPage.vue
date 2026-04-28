<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import BackButton from '@/components/BackButton.vue'
import BlurModal from '@/components/BlurModal.vue'
import { classroomApi, type Classroom, type ClassroomMember } from '@/api/classroomService'
import { useNotificationStore } from '@/stores/notification'
import { useModalStore } from '@/stores/modal'

const route = useRoute()
const router = useRouter()
const classroomId = route.params.classroomId as string
const notification = useNotificationStore()
const modalStore = useModalStore()
const notesModalId = 'pupil-notes-modal'

const classroom = ref<Classroom | null>(null)
const teacherMembers = ref<ClassroomMember[]>([])
const pupilMembers = ref<ClassroomMember[]>([])
const isLoading = ref(false)
const isSubmitting = ref(false)
const selectedPupil = ref<ClassroomMember | null>(null)
const teacherUsername = ref('')
const pupilUsername = ref('')
const title = ref('')

function handleBack() {
  if (window.history.length > 1) {
    router.back()
    return
  }

  router.push('/teacher/dashboard')
}

function formatFullName(member: ClassroomMember) {
  const fullName = `${member.firstName} ${member.lastName}`.trim()
  return fullName || member.username
}

async function fetchMembers() {
  const [teachersResponse, pupilsResponse] = await Promise.all([
    classroomApi.listTeachers(classroomId),
    classroomApi.listPupils(classroomId),
  ])
  teacherMembers.value = teachersResponse.data
  pupilMembers.value = pupilsResponse.data
}

function openPupilNotes(pupil: ClassroomMember) {
  selectedPupil.value = pupil
  modalStore.open(notesModalId)
}

function closePupilNotes() {
  modalStore.close(notesModalId)
  selectedPupil.value = null
}

async function fetchClassroom() {
  isLoading.value = true

  try {
    const [classroomResponse] = await Promise.all([
      classroomApi.getById(classroomId),
      fetchMembers(),
    ])
    classroom.value = classroomResponse.data
    title.value = classroom.value?.title || 'Administrer klasserom'
  } catch (err) {
    notification.showNotification('Kunne ikke laste klasseromdetaljer', 5000)
    console.error('Feil ved lasting av klasserom:', err)
  } finally {
    isLoading.value = false
  }
}

async function handleAddPupil() {
  const trimmedUsername = pupilUsername.value.trim()

  if (!trimmedUsername) {
    notification.showNotification('Brukernavn er påkrevd', 3000)
    return
  }

  isSubmitting.value = true

  try {
    const response = await classroomApi.addPupil(classroomId, { username: trimmedUsername })
    classroom.value = response.data as Classroom
    await fetchMembers()
    pupilUsername.value = ''
    notification.showNotification(`${trimmedUsername} lagt til i klasserommet`, 3000)
  } catch (err) {
    notification.showNotification('Kunne ikke legge til elev. Sjekk at brukernavnet finnes.', 5000)
    console.error('Feil ved å legge til elev:', err)
  } finally {
    isSubmitting.value = false
  }
}

async function handleAddTeacher() {
  const trimmedUsername = teacherUsername.value.trim()

  if (!trimmedUsername) {
    notification.showNotification('Brukernavn er påkrevd', 3000)
    return
  }

  isSubmitting.value = true

  try {
    const response = await classroomApi.addTeacher(classroomId, { username: trimmedUsername })
    classroom.value = response.data as Classroom
    await fetchMembers()
    teacherUsername.value = ''
    notification.showNotification(`${trimmedUsername} lagt til som medlærer`, 3000)
  } catch (err) {
    notification.showNotification('Kunne ikke legge til medlærer. Sjekk at brukernavnet finnes.', 5000)
    console.error('Feil ved å legge til medlærer:', err)
  } finally {
    isSubmitting.value = false
  }
}

onMounted(() => {
  fetchClassroom()
})
</script>

<template>
  <div class="manage-classroom-page">
    <header class="page-header">
      <h1 v-if="title" class="page-title">{{ title }}</h1>
      <BackButton :onClick="handleBack" />
    </header>

    <div v-if="isLoading" class="loading">Laster klasserom...</div>

    <div v-else>
      <section class="teacher-section">
        <h2>Lærere</h2>

        <p v-if="teacherMembers.length === 0" class="empty-state">
          Ingen medlærere er lagt til i dette klasserommet ennå.
        </p>

        <table class="teacher-table">
          <thead>
            <tr>
              <th>Navn</th>
              <th>Brukernavn</th>
              <th>Kolonne 1</th>
              <th>Kolonne 2</th>
              <th>Kolonne 3</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="teacher in teacherMembers" :key="teacher.username" class="teacher-row">
              <td>{{ formatFullName(teacher) }}</td>
              <td>{{ teacher.username }}</td>
              <td>--</td>
              <td>--</td>
              <td>--</td>
            </tr>
            <tr class="teacher-row">
              <td colspan="5">
                <form class="add-teacher-form" @submit.prevent="handleAddTeacher">
                  <label for="teacher-username">Brukernavn</label>
                  <input
                    id="teacher-username"
                    v-model="teacherUsername"
                    type="text"
                    placeholder="Skriv inn lærerbrukernavn"
                    :disabled="isSubmitting"
                  />

                  <button type="submit" :disabled="isSubmitting">
                    {{ isSubmitting ? 'Legger til...' : 'Legg til medlærer' }}
                  </button>
                </form>
              </td>
            </tr>
          </tbody>
        </table>
      </section>

      <section class="pupil-section">
        <h2>Elever</h2>

        <p v-if="pupilMembers.length === 0" class="empty-state">
          Ingen elever er lagt til i dette klasserommet ennå.
        </p>

        <table class="pupil-table">
          <thead>
            <tr>
              <th>Navn</th>
              <th>Brukernavn</th>
              <th>Notatblokk</th>
              <th>Kolonne 1</th>
              <th>Kolonne 2</th>
              <th>Kolonne 3</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="pupil in pupilMembers" :key="pupil.username" class="pupil-row">
              <td>{{ formatFullName(pupil) }}</td>
              <td>{{ pupil.username }}</td>
              <td>
                <button type="button" @click="openPupilNotes(pupil)">Notater</button>
              </td>
              <td>--</td>
              <td>--</td>
              <td>--</td>
            </tr>
            <tr class="pupil-row">
              <td colspan="6">
                <form class="add-pupil-form" @submit.prevent="handleAddPupil">
                  <label for="pupil-username">Brukernavn</label>
                  <input
                    id="pupil-username"
                    v-model="pupilUsername"
                    type="text"
                    placeholder="Skriv inn elevbrukernavn"
                    :disabled="isSubmitting"
                  />

                  <button type="submit" :disabled="isSubmitting">
                    {{ isSubmitting ? 'Legger til...' : 'Legg til elev' }}
                  </button>
                </form>
              </td>
            </tr>
          </tbody>
        </table>
      </section>
    </div>

    <BlurModal :modal-id="notesModalId">
      <section class="modal">
        <header class="modal-header">
          <h3>Notatblokk</h3>
          <button type="button" @click="closePupilNotes">Lukk</button>
        </header>
        <div class="modal-body">
          <p v-if="selectedPupil">
            Notater for {{ formatFullName(selectedPupil) }} ({{ selectedPupil.username }})
          </p>
          <p>Notater blir tilgjengelig her.</p>
        </div>
      </section>
    </BlurModal>
  </div>
</template>

<style scoped>
.page-header {
  margin-bottom: 1rem;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  margin: 0;
  color: var(--color-text);
}
</style>