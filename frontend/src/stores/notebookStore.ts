import { defineStore } from 'pinia'
import { levelApi } from '@/api/levelService'
import { useGameStore } from '@/stores/gameStore'

const STOP_POINT_TO_LOCATION: Record<number, number> = {
  0: 0, // Nyhetskvartalet
  1: 2, // Fotografen
  2: 1, // Postkontoret
  3: 3, // Datasenteret
}

const STOP_POINT_DISPLAY_NAMES: Record<number, string> = {
  0: 'Nyhetskvartalet',
  1: 'Fotografen',
  2: 'Postkontoret',
  3: 'Datasenteret',
}

export interface NotebookTip {
  taskNumber: number
  title: string
  tip: string
}

export interface NotebookSection {
  stopPointIndex: number
  name: string
  unlocked: boolean
  completed: boolean
  tips: NotebookTip[]
}

export const useNotebookStore = defineStore('notebook', {
  state: () => ({
    sections: [] as NotebookSection[],
    isLoading: false,
    error: null as string | null,
  }),

  getters: {
    unlockedSections: (state) => state.sections.filter((section) => section.unlocked),

    lockedSections: (state) => state.sections.filter((section) => !section.unlocked),

    totalTips: (state) =>
      state.sections.reduce((sum, section) => sum + section.tips.length, 0),

    hasTips: (state) =>
      state.sections.some((section) => section.tips.length > 0),
  },

  actions: {
    async loadNotebook() {
      this.isLoading = true
      this.error = null

      try {
        const gameStore = useGameStore()
        const loadedProgress = await gameStore.loadProgress()
        const progress = loadedProgress ?? gameStore.progress

        if (!progress) {
          this.sections = []
          return
        }

        const sortedStopPoints = [...progress.stopPoints].sort(
          (a, b) => a.stopPointIndex - b.stopPointIndex,
        )

        const sectionPromises = sortedStopPoints.map(async (stopPoint) => {
          const locationId = STOP_POINT_TO_LOCATION[stopPoint.stopPointIndex]

          const displayName =
            STOP_POINT_DISPLAY_NAMES[stopPoint.stopPointIndex] ?? stopPoint.name

          const completedTasks = [...stopPoint.tasks]
            .filter((task) => task.completed)
            .sort((a, b) => a.taskNumber - b.taskNumber)

          if (locationId === undefined) {
            return {
              stopPointIndex: stopPoint.stopPointIndex,
              name: displayName,
              unlocked: stopPoint.unlocked,
              completed: stopPoint.completed,
              tips: [],
            } as NotebookSection
          }

          const tipPromises = completedTasks.map(async (task) => {
            try {
              const levelResponse = await levelApi.fetchLevel(locationId, task.taskNumber)
              const level = levelResponse.data

              const tip = extractNotebookTip(level)

              if (!tip) return null

              return {
                taskNumber: task.taskNumber,
                title: level?.description || `Oppgave ${task.taskNumber}`,
                tip,
              } as NotebookTip
            } catch (err) {
              console.error(
                `Kunne ikke hente tips for stopPoint=${stopPoint.stopPointIndex}, task=${task.taskNumber}`,
                err,
              )
              return null
            }
          })

          const tips = (await Promise.all(tipPromises)).filter(
            (tip): tip is NotebookTip => tip !== null,
          )

          return {
            stopPointIndex: stopPoint.stopPointIndex,
            name: displayName,
            unlocked: stopPoint.unlocked,
            completed: stopPoint.completed,
            tips,
          } as NotebookSection
        })

        this.sections = await Promise.all(sectionPromises)
      } catch (err) {
        console.error('Feil ved lasting av notatblokk:', err)
        this.error = 'Kunne ikke laste notatblokken. Prøv igjen.'
      } finally {
        this.isLoading = false
      }
    },

    clearNotebook() {
      this.sections = []
      this.error = null
      this.isLoading = false
    },
  },
})

function extractNotebookTip(level: any): string {
  if (!level) return ''

  const content = level.content as any

  if (typeof level.notebookTip === 'string' && level.notebookTip.trim()) {
    return level.notebookTip
  }

  if (typeof content?.notebookTip === 'string' && content.notebookTip.trim()) {
    return content.notebookTip
  }

  if (typeof content?.noteText === 'string' && content.noteText.trim()) {
    return content.noteText
  }

  if (Array.isArray(content)) {
    const itemWithNotebookTip = content.find(
      (item) => typeof item?.notebookTip === 'string' && item.notebookTip.trim(),
    )

    if (itemWithNotebookTip?.notebookTip) {
      return itemWithNotebookTip.notebookTip
    }

    const itemWithExplanation = content.find(
      (item) => typeof item?.explanation === 'string' && item.explanation.trim(),
    )

    if (itemWithExplanation?.explanation) {
      return itemWithExplanation.explanation
    }
  }

  if (typeof level.explanation === 'string' && level.explanation.trim()) {
    return level.explanation
  }

  return ''
}