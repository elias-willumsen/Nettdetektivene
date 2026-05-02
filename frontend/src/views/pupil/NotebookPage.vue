<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import {
  notebookApi,
  type OfficialNoteResponse,
  type PrivateNoteResponse,
  type StopResponse,
} from '@/api/notebookService'

const stops = ref<StopResponse[]>([])
const officialNotes = ref<OfficialNoteResponse[]>([])
const privateNotes = ref<PrivateNoteResponse[]>([])
const selectedStop = ref<StopResponse | null>(null)
const newNoteContent = ref('')
const editingNoteId = ref<string | null>(null)
const editingContent = ref('')
const isLoading = ref(true)
const isSaving = ref(false)
const errorMessage = ref('')

const stopColors = ['tab-pink', 'tab-blue', 'tab-green', 'tab-yellow']

const hintsForStop = computed(() =>
  officialNotes.value.filter((n) => n.stopPoint === selectedStop.value?.id),
)

function getTabColor(index: number) {
  return stopColors[index % stopColors.length]
}

async function selectStop(stop: StopResponse) {
  selectedStop.value = stop
  editingNoteId.value = null
  newNoteContent.value = ''
  errorMessage.value = ''
  const [{ data: hints }, { data: notes }] = await Promise.all([
    notebookApi.getOfficialNotes(),
    notebookApi.getPrivateNotesForStop(stop.id),
  ])
  officialNotes.value = hints
  privateNotes.value = notes
}

async function handleCreate() {
  if (!selectedStop.value || !newNoteContent.value.trim()) return
  isSaving.value = true
  try {
    await notebookApi.createPrivateNote(selectedStop.value.id, { content: newNoteContent.value })
    newNoteContent.value = ''
    const { data } = await notebookApi.getPrivateNotesForStop(selectedStop.value.id)
    privateNotes.value = data
  } catch {
    errorMessage.value = 'Kunne ikke lagre notatet.'
  } finally {
    isSaving.value = false
  }
}

function startEditing(note: PrivateNoteResponse) {
  editingNoteId.value = note.id
  editingContent.value = note.content ?? ''
}

function cancelEditing() {
  editingNoteId.value = null
}

async function handleUpdate(noteId: string) {
  if (!selectedStop.value) return
  isSaving.value = true
  try {
    await notebookApi.updatePrivateNote(noteId, { content: editingContent.value })
    editingNoteId.value = null
    const { data } = await notebookApi.getPrivateNotesForStop(selectedStop.value.id)
    privateNotes.value = data
  } catch {
    errorMessage.value = 'Kunne ikke oppdatere notatet.'
  } finally {
    isSaving.value = false
  }
}

async function handleDelete(noteId: string) {
  if (!selectedStop.value) return
  try {
    await notebookApi.deletePrivateNote(noteId)
    const { data } = await notebookApi.getPrivateNotesForStop(selectedStop.value.id)
    privateNotes.value = data
  } catch {
    errorMessage.value = 'Kunne ikke slette notatet.'
  }
}

onMounted(async () => {
  try {
    const { data } = await notebookApi.getStops()
    stops.value = data
    const first = data[0]
    if (first) await selectStop(first)
  } catch {
    errorMessage.value = 'Kunne ikke laste notatboken.'
  } finally {
    isLoading.value = false
  }
})
</script>

<template>
  <div class="notebook-page">
    <div v-if="isLoading" class="status-card">Laster notatbok...</div>

    <div v-else-if="stops.length === 0" class="status-card">
      Du har ikke låst opp noen stoppesteder ennå. Spill spillet for å se notater her!
    </div>

    <div v-else class="notebook-wrapper">
      <nav class="stop-tabs">
        <button
          v-for="(stop, index) in stops"
          :key="stop.id"
          class="stop-tab"
          :class="[getTabColor(index), { active: stop.id === selectedStop?.id }]"
          @click="selectStop(stop)"
        >
          {{ stop.name }}
        </button>
      </nav>

      <section class="notebook-book">
        <div class="book-page hint-page">
          <h2>Hint</h2>

          <div v-if="hintsForStop.length === 0" class="empty-state">
            Ingen hint tilgjengelig for dette stoppestedet ennå.
          </div>

          <div v-else class="hint-list">
            <div v-for="hint in hintsForStop" :key="hint.id" class="hint-card">
              <span class="hint-icon">💡</span>
              <p>{{ hint.content }}</p>
            </div>
          </div>
        </div>

        <div class="book-spine"></div>

        <div class="book-page note-page">
          <h2>Mine notater</h2>

          <p v-if="errorMessage" class="inline-error">{{ errorMessage }}</p>

          <div class="note-list">
            <div v-for="note in privateNotes" :key="note.id" class="note-card">
              <template v-if="editingNoteId === note.id">
                <textarea
                  v-model="editingContent"
                  class="note-textarea"
                  maxlength="5000"
                  :disabled="isSaving"
                />
                <div class="note-card-actions">
                  <button class="btn-save" :disabled="isSaving" @click="handleUpdate(note.id)">
                    {{ isSaving ? 'Lagrer...' : 'Lagre' }}
                  </button>
                  <button class="btn-secondary" @click="cancelEditing">Avbryt</button>
                </div>
              </template>
              <template v-else>
                <p class="note-content">{{ note.content }}</p>
                <div class="note-card-actions">
                  <button class="btn-secondary" @click="startEditing(note)">Rediger</button>
                  <button class="btn-delete" @click="handleDelete(note.id)">Slett</button>
                </div>
              </template>
            </div>
          </div>

          <div class="new-note">
            <textarea
              v-model="newNoteContent"
              class="note-textarea"
              maxlength="5000"
              placeholder="Skriv et nytt notat..."
              :disabled="isSaving"
            />
            <div class="note-actions">
              <button
                class="btn-save"
                :disabled="isSaving || !newNoteContent.trim()"
                @click="handleCreate"
              >
                {{ isSaving ? 'Lagrer...' : 'Legg til notat' }}
              </button>
            </div>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.notebook-page {
  min-height: 100%;
  padding: 24px;
  box-sizing: border-box;
  background: repeating-linear-gradient(
    to right,
    #d3efff 0px,
    #d3efff 34px,
    #eef8ff 34px,
    #eef8ff 68px
  );
}

.status-card {
  background: white;
  border-radius: 16px;
  padding: 18px;
}

.notebook-wrapper {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding-top: 60px;
}

.stop-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding: 0 4px;
}

.stop-tab {
  border: none;
  padding: 8px 18px;
  border-radius: 20px;
  cursor: pointer;
  font-size: 13px;
  font-weight: 600;
  color: #333;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
  transition: transform 0.1s, box-shadow 0.1s;
}

.stop-tab.active {
  transform: scale(1.07);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.18);
  outline: 2px solid #33333333;
}

.tab-pink   { background: #ff9fd0; }
.tab-blue   { background: #7fd3ff; }
.tab-green  { background: #95e38a; }
.tab-yellow { background: #ffd96b; }

.notebook-book {
  display: grid;
  grid-template-columns: 1fr 28px 1fr;
  min-height: 500px;
  background: #d2f0d0;
  border: 4px solid #82b470;
  border-radius: 18px;
  padding: 14px;
  box-shadow: 0 10px 28px rgba(0, 0, 0, 0.12);
}

.book-page {
  background: #fffefc;
  border-radius: 12px;
  padding: 22px 20px;
  box-sizing: border-box;
  overflow-y: auto;
  max-height: 600px;
}

.book-page h2 {
  margin-top: 0;
  text-align: center;
  color: #444;
}

.book-spine {
  background: linear-gradient(to right, #ececec, #cfcfcf, #ececec);
  border-radius: 20px;
  margin: 0 4px;
  position: relative;
}

.book-spine::before {
  content: '';
  position: absolute;
  top: 18px;
  bottom: 18px;
  left: 50%;
  width: 10px;
  transform: translateX(-50%);
  background: radial-gradient(circle, #bfbfbf 28%, transparent 30%) center top / 10px 34px repeat-y;
}

.hint-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.hint-card {
  display: flex;
  gap: 12px;
  align-items: flex-start;
  background: #fffdf7;
  border: 1px solid #ececec;
  border-radius: 12px;
  padding: 12px;
}

.hint-icon {
  font-size: 20px;
  flex-shrink: 0;
}

.hint-card p {
  margin: 0;
  line-height: 1.5;
}

.note-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 16px;
}

.note-card {
  background: #fffdf7;
  border: 1px solid #ececec;
  border-radius: 12px;
  padding: 12px;
}

.note-content {
  margin: 0 0 8px;
  line-height: 1.5;
  white-space: pre-wrap;
}

.note-card-actions {
  display: flex;
  gap: 8px;
  justify-content: flex-end;
}

.new-note {
  border-top: 1px solid #e8e8e8;
  padding-top: 14px;
}

.note-textarea {
  width: 100%;
  border: 1px solid #d8d8d8;
  border-radius: 10px;
  padding: 10px;
  box-sizing: border-box;
  font: inherit;
  background: #fff;
  min-height: 90px;
  resize: vertical;
  line-height: 1.5;
  margin-bottom: 8px;
}

.note-actions {
  display: flex;
  justify-content: flex-end;
}

.btn-save {
  background: #4da8ff;
  color: white;
  border: none;
  border-radius: 8px;
  padding: 7px 14px;
  cursor: pointer;
  font-weight: 600;
  font-size: 13px;
}

.btn-save:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-secondary {
  background: #f0f0f0;
  color: #333;
  border: none;
  border-radius: 8px;
  padding: 5px 10px;
  cursor: pointer;
  font-size: 12px;
}

.btn-delete {
  background: #ffe0e0;
  color: #b00020;
  border: none;
  border-radius: 8px;
  padding: 5px 10px;
  cursor: pointer;
  font-size: 12px;
}

.empty-state {
  color: #888;
  font-size: 14px;
  margin-top: 8px;
}

.inline-error {
  color: #b00020;
  font-size: 14px;
  margin-bottom: 8px;
}

@media (max-width: 768px) {
  .notebook-book {
    grid-template-columns: 1fr;
  }

  .book-spine {
    display: none;
  }
}
</style>
