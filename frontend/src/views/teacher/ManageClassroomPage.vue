<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import BackButton from '@/components/BackButton.vue'
import BlurModal from '@/components/BlurModal.vue'
import ConfirmationModal from '@/components/ConfirmationModal.vue'
import { classroomApi, type Classroom, type ClassroomMember } from '@/api/classroomService'
import { notebookApi, type PrivateNoteResponse } from '@/api/notebookService'
import { useNotificationStore } from '@/stores/notification'
import { useModalStore } from '@/stores/modal'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const classroomId = route.params.classroomId as string
const notification = useNotificationStore()
const modalStore = useModalStore()
const authStore = useAuthStore()
const notesModalId = 'pupil-notes-modal'
const removePupilModalId = 'remove-pupil-confirmation-modal'
const leaveClassroomModalId = 'leave-classroom-confirmation-modal'
const deleteClassroomModalId = 'delete-classroom-confirmation-modal'

const classroom = ref<Classroom | null>(null)
const teacherMembers = ref<ClassroomMember[]>([])
const pupilMembers = ref<ClassroomMember[]>([])
const isLoading = ref(false)
const isSubmitting = ref(false)
const selectedPupil = ref<ClassroomMember | null>(null)
const pupilNotes = ref<PrivateNoteResponse[]>([])
const notesLoading = ref(false)

const pupilNotesByStop = computed(() => {
  const groups = new Map<string, PrivateNoteResponse[]>()
  for (const note of pupilNotes.value) {
    const existing = groups.get(note.stopTitle) ?? []
    existing.push(note)
    groups.set(note.stopTitle, existing)
  }
  return groups
})
const pupilToRemove = ref<ClassroomMember | null>(null)
const teacherUsername = ref('')
const pupilUsername = ref('')
const title = ref('')
const isEditing = ref(false)
const editTitle = ref('')
const editDescription = ref('')

const isOnlyTeacher = computed(() => {
  return (
    teacherMembers.value.length === 1 && authStore.username === teacherMembers.value[0]?.username
  )
})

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

async function openPupilNotes(pupil: ClassroomMember) {
  selectedPupil.value = pupil
  notesLoading.value = true
  pupilNotes.value = []
  modalStore.open(notesModalId)
  try {
    const { data } = await notebookApi.getStudentPrivateNotes(pupil.username)
    pupilNotes.value = data
  } catch {
    // silent — empty state shown in modal
  } finally {
    notesLoading.value = false
  }
}

function closePupilNotes() {
  modalStore.close(notesModalId)
  selectedPupil.value = null
  pupilNotes.value = []
}

function openRemovePupilConfirmation(pupil: ClassroomMember) {
  pupilToRemove.value = pupil
  modalStore.open(removePupilModalId)
}

function closeRemovePupilConfirmation() {
  modalStore.close(removePupilModalId)
  pupilToRemove.value = null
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

function addPupilErrorMessage(err: unknown): string {
  const status = (err as any)?.status
  const msg: string = (err as any)?.message ?? ''
  if (status === 404) return 'Finner ingen bruker med det brukernavnet.'
  if (status === 409) return 'Brukeren er allerede i klasserommet.'
  if (status === 400) {
    if (msg.includes('TEACHER role and cannot be added as a pupil'))
      return 'Brukeren er lærer og kan ikke legges til som elev.'
    if (msg.includes('does not belong to school'))
      return 'Brukeren tilhører ikke din skole.'
  }
  return 'Kunne ikke legge til elev. Prøv igjen.'
}

function addTeacherErrorMessage(err: unknown): string {
  const status = (err as any)?.status
  const msg: string = (err as any)?.message ?? ''
  if (status === 404) return 'Finner ingen bruker med det brukernavnet.'
  if (status === 409) return 'Brukeren er allerede i klasserommet.'
  if (status === 400) {
    if (msg.includes('does not have the TEACHER role'))
      return 'Brukeren er ikke lærer og kan ikke legges til som medlærer.'
    if (msg.includes('does not belong to school'))
      return 'Brukeren tilhører ikke din skole.'
  }
  return 'Kunne ikke legge til medlærer. Prøv igjen.'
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
    notification.showNotification(addPupilErrorMessage(err), 5000)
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
    notification.showNotification(addTeacherErrorMessage(err), 5000)
    console.error('Feil ved å legge til medlærer:', err)
  } finally {
    isSubmitting.value = false
  }
}

async function handleRemovePupil() {
  if (!pupilToRemove.value) return

  isSubmitting.value = true

  try {
    const response = await classroomApi.removePupil(classroomId, pupilToRemove.value.username)
    classroom.value = response.data as Classroom
    await fetchMembers()
    notification.showNotification(`${pupilToRemove.value.username} fjernet fra klasserommet`, 3000)
    closeRemovePupilConfirmation()
  } catch (err) {
    notification.showNotification('Kunne ikke fjerne elev fra klasserommet', 5000)
    console.error('Feil ved å fjerne elev:', err)
  } finally {
    isSubmitting.value = false
  }
}

async function handleLeaveClassroom() {
  isSubmitting.value = true

  try {
    await classroomApi.leave(classroomId)
    notification.showNotification('Du har forlatt klasserommet', 3000)
    modalStore.close(leaveClassroomModalId)
    router.push('/teacher/dashboard')
  } catch (err) {
    notification.showNotification('Kunne ikke forlate klasserommet', 5000)
    console.error('Feil ved å forlate klasserom:', err)
  } finally {
    isSubmitting.value = false
  }
}

async function handleDeleteClassroom() {
  isSubmitting.value = true

  try {
    await classroomApi.delete(classroomId)
    notification.showNotification('Klasserommet har blitt slettet', 3000)
    modalStore.close(deleteClassroomModalId)
    router.push('/teacher/dashboard')
  } catch (err) {
    notification.showNotification('Kunne ikke slette klasserommet', 5000)
    console.error('Feil ved sletting av klasserom:', err)
  } finally {
    isSubmitting.value = false
  }
}

function startEditing() {
  editTitle.value = classroom.value?.title ?? ''
  editDescription.value = classroom.value?.description ?? ''
  isEditing.value = true
}

function cancelEditing() {
  isEditing.value = false
}

async function handleUpdateClassroom() {
  const trimmed = editTitle.value.trim()
  if (!trimmed) {
    notification.showNotification('Klasseromsnavn er påkrevd', 3000)
    return
  }
  isSubmitting.value = true
  try {
    const response = await classroomApi.update(classroomId, {
      title: trimmed,
      description: editDescription.value.trim() || undefined,
    })
    classroom.value = response.data
    title.value = response.data.title
    isEditing.value = false
    notification.showNotification('Klasserommet er oppdatert', 3000)
  } catch (err) {
    const msg = (err as any)?.response?.data?.message
    notification.showNotification(msg || 'Kunne ikke oppdatere klasserommet', 5000)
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
      <div v-if="!isEditing" class="classroom-title-row">
        <h1 v-if="title" class="page-title">{{ title }}</h1>
        <button type="button" class="btn-edit-classroom" @click="startEditing">Rediger</button>
      </div>
      <form v-else class="edit-classroom-form" @submit.prevent="handleUpdateClassroom">
        <input
          v-model="editTitle"
          type="text"
          maxlength="50"
          placeholder="Klasseromsnavn"
          :disabled="isSubmitting"
        />
        <textarea
          v-model="editDescription"
          maxlength="500"
          placeholder="Beskrivelse (valgfri)"
          :disabled="isSubmitting"
        ></textarea>
        <div class="edit-classroom-actions">
          <button type="button" @click="cancelEditing" :disabled="isSubmitting">Avbryt</button>
          <button type="submit" :disabled="isSubmitting">
            {{ isSubmitting ? 'Lagrer...' : 'Lagre' }}
          </button>
        </div>
      </form>
      <BackButton :onClick="handleBack" />
    </header>

    <div v-if="isLoading" class="loading">Laster klasserom...</div>

    <div v-else>
      <section class="members-section">
        <h2>Klasserommedlemmer</h2>

        <div class="section-group">
          <p v-if="teacherMembers.length === 0" class="empty-state">
            Ingen medlærere er lagt til i dette klasserommet ennå.
          </p>

          <table class="teacher-table">
            <thead>
              <tr>
                <th>Navn</th>
                <th>Brukernavn</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="teacher in teacherMembers" :key="teacher.username" class="teacher-row">
                <td>{{ formatFullName(teacher) }}</td>
                <td>{{ teacher.username }}</td>
              </tr>
              <tr class="teacher-row">
                <td colspan="2">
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
        </div>

        <div class="section-group">
          <p v-if="pupilMembers.length === 0" class="empty-state">
            Ingen elever er lagt til i dette klasserommet ennå.
          </p>

          <table class="pupil-table">
            <thead>
              <tr>
                <th>Navn</th>
                <th>Brukernavn</th>
                <th>Notatblokk</th>
                <th>Fjern</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="pupil in pupilMembers" :key="pupil.username" class="pupil-row">
                <td>{{ formatFullName(pupil) }}</td>
                <td>{{ pupil.username }}</td>
                <td>
                  <button
                    type="button"
                    class="notes-icon-btn"
                    @click="openPupilNotes(pupil)"
                    title="Notater"
                  >
                    <svg
                      width="20"
                      height="20"
                      viewBox="0 0 24 24"
                      fill="none"
                      stroke="currentColor"
                      stroke-width="2"
                      stroke-linecap="round"
                      stroke-linejoin="round"
                    >
                      <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"></path>
                      <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"></path>
                    </svg>
                  </button>
                </td>
                <td>
                  <button
                    type="button"
                    class="remove-icon-btn"
                    @click="openRemovePupilConfirmation(pupil)"
                    title="Fjern elev"
                    :disabled="isSubmitting"
                  >
                    <svg
                      width="20"
                      height="20"
                      viewBox="0 0 24 24"
                      fill="none"
                      stroke="currentColor"
                      stroke-width="2"
                      stroke-linecap="round"
                      stroke-linejoin="round"
                    >
                      <polyline points="3 6 5 6 21 6"></polyline>
                      <path
                        d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"
                      ></path>
                      <line x1="10" y1="11" x2="10" y2="17"></line>
                      <line x1="14" y1="11" x2="14" y2="17"></line>
                    </svg>
                  </button>
                </td>
              </tr>
              <tr class="pupil-row">
                <td colspan="4">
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
        </div>
      </section>

      <section class="action-buttons">
        <button
          type="button"
          class="btn-leave"
          @click="modalStore.open(leaveClassroomModalId)"
          :disabled="isOnlyTeacher"
          title="Du kan ikke forlate klasserommet hvis du er den eneste læreren"
        >
          Forlat klasserommet
        </button>
        <button type="button" class="btn-delete" @click="modalStore.open(deleteClassroomModalId)">
          Slett klasserommet
        </button>
      </section>
    </div>

    <BlurModal :modal-id="notesModalId">
      <section class="modal">
        <header class="modal-header">
          <h3>Notatblokk</h3>
          <button type="button" @click="closePupilNotes">Lukk</button>
        </header>
        <div class="modal-body">
          <p v-if="selectedPupil" class="modal-pupil-name">
            Notater for <strong>{{ formatFullName(selectedPupil) }}</strong> ({{ selectedPupil.username }})
          </p>
          <p v-if="notesLoading" class="notes-loading">Laster notater...</p>
          <template v-else-if="pupilNotes.length > 0">
            <div
              v-for="[stopTitle, group] in pupilNotesByStop"
              :key="stopTitle"
              class="notes-stop-group"
            >
              <h4 class="notes-stop-title">{{ stopTitle }}</h4>
              <div v-for="note in group" :key="note.id" class="notes-note-card">
                <p>{{ note.content }}</p>
              </div>
            </div>
          </template>
          <p v-else class="notes-empty">Eleven har ingen notater ennå.</p>
        </div>
      </section>
    </BlurModal>

    <ConfirmationModal
      :modal-id="removePupilModalId"
      title="Fjern elev"
      confirm-text="Ja, fjern elev"
      confirm-loading-text="Fjerner..."
      cancel-text="Avbryt"
      variant="delete"
      :is-submitting="isSubmitting"
      @confirm="handleRemovePupil"
      @cancel="closeRemovePupilConfirmation"
    >
      <p v-if="pupilToRemove">
        Er du sikker på at du vil fjerne <strong>{{ formatFullName(pupilToRemove) }}</strong> ({{
          pupilToRemove.username
        }}) fra klasserommet?
      </p>
    </ConfirmationModal>

    <ConfirmationModal
      :modal-id="leaveClassroomModalId"
      title="Forlat klasserommet"
      confirm-text="Ja, forlat klasserommet"
      confirm-loading-text="Forlater..."
      cancel-text="Avbryt"
      variant="neutral"
      :is-submitting="isSubmitting"
      @confirm="handleLeaveClassroom"
      @cancel="modalStore.close(leaveClassroomModalId)"
    >
      <p>Er du sikker på at du vil forlate dette klasserommet?</p>
    </ConfirmationModal>

    <ConfirmationModal
      :modal-id="deleteClassroomModalId"
      title="Slett klasserommet"
      confirm-text="Ja, slett klasserommet"
      confirm-loading-text="Sletter..."
      cancel-text="Avbryt"
      variant="delete"
      :is-submitting="isSubmitting"
      @confirm="handleDeleteClassroom"
      @cancel="modalStore.close(deleteClassroomModalId)"
    >
      <p>
        <strong>Advarsel:</strong> Sletting av klasserommet kan ikke angres. Alle elever og data vil
        bli fjernet.
      </p>
      <p>Er du sikker på at du vil slette klasserommet?</p>
    </ConfirmationModal>
  </div>
</template>

<style scoped>
.manage-classroom-page {
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 2rem;
}

.classroom-title-row {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 0.5rem;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  margin: 0;
  color: var(--teacher-text-primary);
}

.btn-edit-classroom {
  padding: 0.3rem 0.9rem;
  background-color: transparent;
  color: var(--teacher-primary);
  border: 1px solid var(--teacher-primary);
  border-radius: var(--radius-md);
  font-size: 0.85rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-edit-classroom:hover {
  background-color: var(--teacher-primary);
  color: white;
}

.edit-classroom-form {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  max-width: 480px;
  margin-bottom: 0.5rem;
}

.edit-classroom-form input,
.edit-classroom-form textarea {
  padding: 0.5rem 0.75rem;
  border: 1px solid var(--teacher-border-card);
  border-radius: var(--radius-md);
  color: var(--teacher-text-primary);
  background-color: white;
  font-size: 1rem;
}

.edit-classroom-form input:focus,
.edit-classroom-form textarea:focus {
  outline: none;
  border-color: var(--teacher-primary);
}

.edit-classroom-form textarea {
  resize: vertical;
  min-height: 80px;
}

.edit-classroom-actions {
  display: flex;
  gap: 0.75rem;
}

.edit-classroom-actions button {
  padding: 0.4rem 1.2rem;
  border-radius: var(--radius-md);
  font-size: 0.9rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.edit-classroom-actions button[type='button'] {
  background-color: transparent;
  color: var(--teacher-text-secondary);
  border: 1px solid var(--teacher-border-card);
}

.edit-classroom-actions button[type='button']:hover:not(:disabled) {
  background-color: var(--teacher-bg-layout);
}

.edit-classroom-actions button[type='submit'] {
  background-color: var(--teacher-btn-primary-bg);
  color: white;
  border: none;
}

.edit-classroom-actions button[type='submit']:hover:not(:disabled) {
  background-color: var(--teacher-btn-primary-hover);
}

.edit-classroom-actions button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.loading {
  text-align: center;
  padding: 2rem;
  color: var(--teacher-text-secondary);
  font-size: 1.1rem;
}

.members-section {
  background-color: var(--teacher-bg-surface);
  border-radius: var(--teacher-card-radius);
  padding: 2rem;
  margin-bottom: 2rem;
  box-shadow: var(--teacher-card-shadow);
}

.members-section h2 {
  color: var(--teacher-text-primary);
  margin-top: 0;
  margin-bottom: 1.5rem;
  font-size: 1.3rem;
}

.section-group {
  margin-bottom: 2rem;
}

.section-group:last-child {
  margin-bottom: 0;
}

.empty-state {
  color: var(--teacher-text-muted);
  font-style: italic;
  text-align: center;
  padding: 2rem 0;
}

.teacher-table,
.pupil-table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 1rem;
}

.teacher-table thead,
.pupil-table thead {
  background-color: var(--teacher-bg-layout);
}

.teacher-table th,
.pupil-table th {
  padding: 1rem;
  text-align: left;
  font-weight: 600;
  color: var(--teacher-text-primary);
  border-bottom: 2px solid var(--teacher-border-card);
}

.teacher-row,
.pupil-row {
  border-bottom: 1px solid var(--teacher-divider);
}

.teacher-row:hover,
.pupil-row:hover {
  background-color: var(--teacher-bg-layout);
}

.teacher-table td,
.pupil-table td {
  padding: 1rem;
  color: var(--teacher-text-secondary);
}

.add-teacher-form,
.add-pupil-form {
  display: flex;
  gap: 0.75rem;
  align-items: flex-end;
  flex-wrap: wrap;
}

.add-teacher-form label,
.add-pupil-form label {
  color: var(--teacher-text-primary);
  font-weight: 500;
  margin-right: 0.5rem;
}

.add-teacher-form input,
.add-pupil-form input {
  flex: 1;
  min-width: 200px;
  padding: 0.5rem 0.75rem;
  border: 1px solid var(--teacher-border-card);
  border-radius: var(--radius-md);
  color: var(--teacher-text-primary);
  background-color: white;
}

.add-teacher-form input:focus,
.add-pupil-form input:focus {
  outline: none;
  border-color: var(--teacher-primary);
}

.add-teacher-form button,
.add-pupil-form button {
  padding: 0.5rem 1.5rem;
  background-color: var(--teacher-btn-primary-bg);
  color: var(--color-white);
  border: none;
  border-radius: var(--radius-md);
  font-size: 0.9rem;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.2s;
}

.add-teacher-form button:hover:not(:disabled),
.add-pupil-form button:hover:not(:disabled) {
  background-color: var(--teacher-btn-primary-hover);
}

.add-teacher-form button:disabled,
.add-pupil-form button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.pupil-row .notes-icon-btn,
.pupil-row .remove-icon-btn {
  padding: 0.5rem 1rem;
  background-color: var(--teacher-btn-secondary-bg);
  color: var(--teacher-btn-secondary-text);
  border: 1px solid var(--teacher-border-card);
  border-radius: var(--radius-md);
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s;
}

.pupil-row .notes-icon-btn:hover,
.pupil-row .remove-icon-btn:hover {
  background-color: var(--teacher-primary);
  color: white;
  border-color: var(--teacher-primary);
}

.notes-icon-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 0.5rem;
  background-color: var(--teacher-btn-secondary-bg);
  color: var(--teacher-btn-secondary-text);
  border: 1px solid var(--teacher-border-card);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all 0.2s;
}

.notes-icon-btn:hover {
  background-color: var(--teacher-primary);
  color: white;
  border-color: var(--teacher-primary);
}

.actions-cell {
  display: flex;
  gap: 0.5rem;
  align-items: center;
}

.remove-icon-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 0.5rem;
  background-color: var(--teacher-btn-secondary-bg);
  color: var(--teacher-btn-secondary-text);
  border: 1px solid var(--teacher-border-card);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all 0.2s;
}

.remove-icon-btn:hover:not(:disabled) {
  background-color: var(--teacher-btn-danger-bg);
  color: white;
  border-color: var(--teacher-btn-danger-bg);
}

.remove-icon-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.modal {
  background-color: var(--teacher-bg-surface);
  padding: 0;
  max-width: 500px;
  box-shadow: var(--teacher-card-shadow);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem 2rem;
  border-bottom: 1px solid var(--teacher-border-card);
  background-color: var(--teacher-bg-layout);
}

.modal-header h3 {
  margin: 0;
  color: var(--teacher-text-primary);
  font-size: 1.3rem;
}

.modal-header button {
  padding: 0.4rem 0.8rem;
  background-color: transparent;
  color: var(--teacher-text-secondary);
  border: 1px solid var(--teacher-border-card);
  border-radius: var(--radius-md);
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s;
  font-size: 0.85rem;
}

.modal-header button:hover {
  background-color: var(--teacher-border-card);
  color: var(--teacher-text-primary);
}

.modal-body {
  color: var(--teacher-text-secondary);
  line-height: 1.6;
  padding: 2rem;
}

.modal-body p {
  margin: 0.5rem 0;
}

.modal-body p:first-child {
  margin-top: 0;
}

.modal-body p:last-of-type {
  margin-bottom: 0;
}

.modal-pupil-name {
  margin-bottom: 1rem;
}

.notes-loading,
.notes-empty {
  color: var(--teacher-text-muted);
  font-style: italic;
}

.notes-stop-group {
  margin-bottom: 1.25rem;
}

.notes-stop-title {
  margin: 0 0 0.5rem;
  font-size: 0.95rem;
  color: var(--teacher-text-primary);
  border-bottom: 1px solid var(--teacher-divider);
  padding-bottom: 4px;
}

.notes-note-card {
  background: var(--teacher-bg-layout);
  border-radius: var(--radius-md);
  padding: 0.6rem 0.75rem;
  margin-bottom: 0.5rem;
}

.notes-note-card p {
  margin: 0;
  line-height: 1.5;
  white-space: pre-wrap;
}

.action-buttons {
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
  background-color: var(--teacher-bg-surface);
  border-radius: var(--teacher-card-radius);
  padding: 2rem;
  box-shadow: var(--teacher-card-shadow);
}

.btn-leave {
  padding: 0.5rem 1.5rem;
  background-color: transparent;
  color: var(--teacher-btn-danger-text);
  border: 2px solid var(--teacher-btn-danger-text);
  border-radius: var(--radius-md);
  font-size: 0.9rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-leave:hover:not(:disabled) {
  background-color: var(--teacher-btn-danger-light-bg);
  border-color: var(--teacher-btn-danger-hover);
  color: var(--teacher-btn-danger-hover);
}

.btn-leave:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  border-color: #ccc;
  color: #999;
}

.btn-delete {
  padding: 0.5rem 1.5rem;
  background-color: var(--teacher-btn-danger-bg);
  color: var(--color-white);
  border: none;
  border-radius: var(--radius-md);
  font-size: 0.9rem;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.2s;
}

.btn-delete:hover:not(:disabled) {
  background-color: var(--teacher-btn-danger-hover);
}

.btn-delete:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>
