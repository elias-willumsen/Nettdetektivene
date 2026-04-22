<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import MainLayout from "@/view/layouts/MainLayout.vue";
import {
    notebookApi,
    type OfficialNoteResponse
} from '@/api/notebookServices'

type StopTab = {
    id: number
    title: string
}
const username = 'feidafe' // for å teste

const officialNotes = ref<OfficialNoteResponse[]>([])
const selectedStopId = ref<number | null>(null)

const noteTitle = ref('')
const noteContent = ref('')

const isLoading = ref(true)
const isSaving = ref(false)
const saveMessage = ref('')
const errorMessage = ref('')

const stopColors = ['tab-pink', 'tab-blue', 'tab-green', 'tab-yellow']

const stops = computed<StopTab[]>(() => {
    const uniqueStops = new Map<number, string>()
    for (const note of officialNotes.value) {
        if (!uniqueStops.has(note.stopId)) {
            uniqueStops.set(note.stopId, note.stopTitle)
        }
    }
    return Array.from(uniqueStops.entries()).map(([id, title]) => ({
        id,
        title
    }))
})

const groupedHints = computed(() => {
    if (selectedStopId.value === null) {
        return []
    }
    const filteredNotes = officialNotes.value.filter((note) => note.stopId === selectedStopId.value)

    const groups = new Map<number, OfficialNoteResponse[]>()
    for (const note of filteredNotes) {
        const existingNotes = groups.get(note.levelId) ?? []
        existingNotes.push(note)
        groups.set(note.levelId, existingNotes)
    }
    return Array.from(groups.entries()).sort((a, b) => a[0] - b[0])
    .map(([levelId, notes]) => ({
        levelId,
        notes
    }))
})

function getStopTabColor(index: number) {
    return stopColors[index % stopColors.length]
}

async function loadOfficialNotes() {
    officialNotes.value = await notebookApi.getOfficialNotes(username)
    const firstNote = officialNotes.value[0]
    if (firstNote && selectedStopId.value === null) {
        selectedStopId.value = firstNote.stopId
    }
}

async function loadPrivateNote(stopId:number) {
    const privateNote = await notebookApi.getPrivateNoteForStop(username, stopId)
    noteTitle.value = privateNote.title
    noteContent.value = privateNote.content
}

async function selectStop(stopId:number) {
    selectedStopId.value = stopId
    saveMessage.value = ''
    errorMessage.value = ''

    try {
        await loadPrivateNote(stopId)
    } catch (error: any) {
        console.error('Could not load private note:', error)
        errorMessage.value = error?.message || 'Kunne ikke lastet notatet'
    }
}

async function handleSave() {
    if (selectedStopId.value === null) {
        return
    }
    isSaving.value = true
    saveMessage.value = ''
    errorMessage.value = ''

    try {
        const savedNote = await notebookApi.savePrivateNote(username, selectedStopId.value, {
            title: noteTitle.value,
            content: noteContent.value
        })
        noteTitle.value = savedNote.title
        noteContent.value = savedNote.content
        saveMessage.value = 'Notat ble lagret.'
    } catch (error: any) {
        console.error('Could not save private note:', error)
        errorMessage.value = error?.message || 'Kunne ikke lagre notatet.'
    } finally {
        isSaving.value = false
    }
}

function goBack() {
    window.history.back()
}

onMounted(async () => {
    try {
        await loadOfficialNotes()
        if (selectedStopId.value !== null) {
            await loadPrivateNote(selectedStopId.value)
        }
    } catch (error: any) {
        console.error('Could not load notebook data:', error)
        errorMessage.value = error?.message || 'Kunne ikke laste notebook data.'
    } finally {
        isLoading.value = false
    }
})


</script>
<template>
  <MainLayout>
    <div class="notebook-page">
      <div class="page-header">
        <h1>Notatblokk</h1>
      </div>

      <div v-if="isLoading" class="status-card">
        Laster notebook...
      </div>

      <div v-else-if="errorMessage && officialNotes.length === 0" class="status-card error">
        {{ errorMessage }}
      </div>

      <div v-else class="board-wrapper">
        <aside class="side-tabs left-tabs">
          <button
            v-for="(stop, index) in stops.slice(0, Math.ceil(stops.length / 2))"
            :key="stop.id"
            class="stop-tab"
            :class="[getStopTabColor(index), { active: stop.id === selectedStopId }]"
            @click="selectStop(stop.id)"
          >
            {{ stop.title }}
          </button>
        </aside>

        <section class="notebook-book">
          <div class="book-page hint-page">
            <h2>Tips</h2>

            <div v-if="groupedHints.length === 0" class="empty-state">
              Ingen tips tilgjengelig ennå!
            </div>

            <div v-else class="hint-groups">
              <div
                v-for="group in groupedHints"
                :key="group.levelId"
                class="hint-group"
              >
                <h3>Oppgave {{ group.levelId }}</h3>

                <div
                  v-for="note in group.notes"
                  :key="note.id"
                  class="hint-card"
                >
                  <strong>{{ note.title }}</strong>
                  <p>{{ note.content }}</p>
                </div>
              </div>
            </div>
          </div>

          <div class="book-spine"></div>

          <div class="book-page note-page">
            <div class="note-header">
              <h2>Mine notater</h2>
              <span v-if="saveMessage" class="save-message">{{ saveMessage }}</span>
            </div>

            <div v-if="errorMessage && officialNotes.length > 0" class="inline-error">
              {{ errorMessage }}
            </div>

            <input
              v-model="noteTitle"
              class="title-input"
              type="text"
              maxlength="50"
              placeholder="Skriv tittel..."
            />

            <textarea
              v-model="noteContent"
              class="note-textarea"
              maxlength="5000"
              placeholder="Skriv et nytt notat..."
            />

            <div class="note-actions">
              <button class="save-button" :disabled="isSaving" @click="handleSave">
                {{ isSaving ? 'Lagrer...' : 'Lagre notat' }}
              </button>
            </div>
          </div>
        </section>

        <aside class="side-tabs right-tabs">
          <button
            v-for="(stop, index) in stops.slice(Math.ceil(stops.length / 2))"
            :key="stop.id"
            class="stop-tab"
            :class="[getStopTabColor(index + Math.ceil(stops.length / 2)), { active: stop.id === selectedStopId }]"
            @click="selectStop(stop.id)"
          >
            {{ stop.title }}
          </button>
        </aside>
      </div>
    </div>
  </MainLayout>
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

.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 18px;
}

.page-header h1 {
  margin: 0;
  font-size: 34px;
  color: #5c5c5c;
}

.status-card {
  background: white;
  border-radius: 16px;
  padding: 18px;
}

.status-card.error,
.inline-error {
  color: #b00020;
}

.board-wrapper {
  display: grid;
  grid-template-columns: 120px 1fr 120px;
  gap: 18px;
  align-items: center;
}

.side-tabs {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.left-tabs {
  align-items: flex-end;
}

.right-tabs {
  align-items: flex-start;
}

.stop-tab {
  border: none;
  min-width: 92px;
  padding: 10px 12px;
  border-radius: 0 8px 8px 0;
  cursor: pointer;
  font-size: 13px;
  font-weight: 600;
  color: #333;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.08);
}

.right-tabs .stop-tab {
  border-radius: 8px 0 0 8px;
}

.stop-tab.active {
  transform: scale(1.05);
  outline: 2px solid #33333322;
}

.tab-pink { background: #ff9fd0; }
.tab-blue { background: #7fd3ff; }
.tab-green { background: #95e38a; }
.tab-yellow { background: #ffd96b; }

.notebook-book {
  position: relative;
  display: grid;
  grid-template-columns: 1fr 28px 1fr;
  min-height: 540px;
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
  min-height: 100%;
  box-sizing: border-box;
}

.book-page h2 {
  margin-top: 0;
  text-align: center;
  color: #444;
}

.book-spine {
  position: relative;
  background: linear-gradient(to right, #ececec, #cfcfcf, #ececec);
  border-radius: 20px;
  margin: 0 4px;
}

.book-spine::before {
  content: '';
  position: absolute;
  top: 18px;
  bottom: 18px;
  left: 50%;
  width: 10px;
  transform: translateX(-50%);
  background:
    radial-gradient(circle, #bfbfbf 28%, transparent 30%) center top / 10px 34px repeat-y;
}

.hint-groups {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.hint-group h3 {
  margin: 0 0 10px;
  color: #666;
}

.hint-card {
  background: #fffdf7;
  border: 1px solid #ececec;
  border-radius: 12px;
  padding: 12px;
  margin-bottom: 10px;
}

.hint-card p {
  margin: 8px 0 0;
  line-height: 1.5;
}

.note-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.save-message {
  color: #2e7d32;
  font-size: 14px;
  font-weight: 600;
}

.title-input,
.note-textarea {
  width: 100%;
  border: 1px solid #d8d8d8;
  border-radius: 10px;
  padding: 12px;
  box-sizing: border-box;
  font: inherit;
  background: #fff;
}

.title-input {
  margin-bottom: 14px;
}

.note-textarea {
    min-height: 320px;
    resize: vertical;
    margin-bottom: 14px;
    line-height: 1.6;
}

.note-actions {
    display: flex;
    justify-content: flex-end;
}

.save-button {
    border: none;
    background: #4da8ff;
    color: white;
    border-radius: 10px;
    padding: 10px 18px;
    cursor: pointer;
    font-weight: 700;
}

.save-button:disabled {
    opacity: 0.7;
    cursor: not-allowed;
}

.empty-state {
    color: #666;
    margin-top: 12px;
}

@media (max-width: 1200px) {
  .notebook-layout {
    grid-template-columns: 1fr;
  }

  .side-tabs {
    flex-direction: row;
    flex-wrap: wrap;
    justify-content: center;
    align-items: center;
  }

  .left-tabs,
  .right-tabs {
    align-items: center;
  }

  .stop-tabs,
  .right-tabs .stop-tab {
    border-radius: 8px;
  }
}

@media (max-width: 768px) {
    .notebook-book {
        grid-template-columns: 1fr;
    }

    .book-spine {
        display: none;
    }

    .page-header {
        flex-direction: column;
        align-items: flex-start;
    }
}
</style>