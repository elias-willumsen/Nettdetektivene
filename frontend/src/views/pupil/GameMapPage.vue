<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import mapBackground from '@/assets/images/map_background.png'
import newsquarterImage from '@/assets/images/newsquarter.png'
import photoboothImage from '@/assets/images/photobooth.png'
import postofficeImage from '@/assets/images/postoffice.png'
import datacenterImage from '@/assets/images/datacenter.png'
import medalIcon from '@/assets/images/medalje.svg'
import { useModalStore } from '@/stores/modal'
import InfoModal from '@/components/InfoModal.vue'
import { useHelpStore } from '@/stores/helpStore'
import { useGameStore } from '@/stores/gameStore'
import type { StopPointProgressResponse } from '@/api/gameService'

const lockedModalId = 'locked-stop-modal'
const modalStore = useModalStore()
const helpStore = useHelpStore()

function openLockedModal() {
  modalStore.open(lockedModalId)
}

function closeLockedModal() {
  modalStore.close(lockedModalId)
}

type GameRouteName = 'newsQuarter' | 'gamePhotographer' | 'gamePostOffice' | 'gameDataCenter'

type StopMapItem = {
  title: string
  image: string
  locked: boolean
  completed: boolean
  showMedal: boolean
  routeName: GameRouteName
  stopPointIndex: number
}

const stopMetadataByTitle: Record<
  string,
  { image: string; routeName: GameRouteName }
> = {
  nyhetskvartalet: {
    image: newsquarterImage,
    routeName: 'newsQuarter',
  },
  fotografen: {
    image: photoboothImage,
    routeName: 'gamePhotographer',
  },
  postkontoret: {
    image: postofficeImage,
    routeName: 'gamePostOffice',
  },
  datasenteret: {
    image: datacenterImage,
    routeName: 'gameDataCenter',
  },
}

const items = ref<StopMapItem[]>([])
const MAX_STOPS = 4
const router = useRouter()
const gameStore = useGameStore()
const mapElement = ref<HTMLElement | null>(null)
const mapSize = ref({ width: 0, height: 0 })
let resizeObserver: ResizeObserver | null = null

type StopPosition = {
  x: number
  y: number
}

type PositionedStop = StopMapItem & StopPosition

const visibleItems = computed(() => items.value.slice(0, MAX_STOPS))

const positionedStops = computed<PositionedStop[]>(() => {
  const count = visibleItems.value.length

  if (count === 0) {
    return []
  }

  const width = mapSize.value.width
  const height = mapSize.value.height

  if (width <= 0 || height <= 0) {
    return []
  }

  const positions = generateStopPositions(count, width, height)

  return visibleItems.value.map((item, index) => {
    const position = positions[index]!

    return {
      ...item,
      ...position,
    }
  })
})

const splinePath = computed(() => buildSplinePath(positionedStops.value))
const mapBackgroundStyle = computed(() => ({
  backgroundImage: `url(${mapBackground})`,
}))

function normalizeStopTitle(title: string) {
  return title.trim().toLowerCase()
}

function isMedalEligibleStop(title: string) {
  const normalizedTitle = normalizeStopTitle(title)
  return normalizedTitle !== 'police' && normalizedTitle !== 'politistasjonen'
}

function toStopMapItem(stopPoint: StopPointProgressResponse): StopMapItem | null {
  const metadata = stopMetadataByTitle[normalizeStopTitle(stopPoint.name)]

  if (!metadata) {
    return null
  }

  return {
    title: stopPoint.name,
    image: metadata.image,
    locked: !stopPoint.unlocked,
    completed: stopPoint.completed,
    showMedal: stopPoint.completed && isMedalEligibleStop(stopPoint.name),
    routeName: metadata.routeName,
    stopPointIndex: stopPoint.stopPointIndex,
  }
}

function isNavigableStop(item: StopMapItem) {
  return Boolean(item.routeName)
}

function handleStopActivation(item: StopMapItem) {
  if (item.locked) {
    openLockedModal()
    return
  }

  router.push({ name: item.routeName })
}

async function loadItems() {
  try {
    const progress = await gameStore.loadProgress()

    items.value = [...progress.stopPoints]
      .sort((a, b) => a.stopPointIndex - b.stopPointIndex)
      .map(toStopMapItem)
      .filter((item): item is StopMapItem => item !== null)
  } catch (error) {
    console.error('Could not load game session progress for map', error)
    items.value = []
  }
}

function updateMapSize() {
  const element = mapElement.value

  if (!element) {
    return
  }

  const { width, height } = element.getBoundingClientRect()
  mapSize.value = {
    width,
    height,
  }
}

function setupResizeObserver() {
  const element = mapElement.value

  if (!element) {
    return
  }

  updateMapSize()

  resizeObserver = new ResizeObserver(() => {
    updateMapSize()
  })

  resizeObserver.observe(element)
}

function clamp(value: number, min: number, max: number) {
  return Math.min(Math.max(value, min), max)
}

function generateStopPositions(count: number, width: number, height: number): StopPosition[] {
  const safeCount = Math.min(Math.max(count, 1), MAX_STOPS)
  const cardWidth = Math.min(width * 0.2, 120)
  const bottomStopOffset = width * 0.1
  const marginLeft = Math.max(width * 0.12, cardWidth * 0.7)
  const marginRight = Math.max(width * 0.08, cardWidth * 0.45)
  const marginY = Math.max(height * 0.14, cardWidth * 0.75)
  const usableWidth = Math.max(width - marginLeft - marginRight, 0)
  const usableHeight = Math.max(height - marginY * 2, 0)
  const aspectRatio = clamp(width / Math.max(height, 1), 0.65, 1.8)
  const positions: StopPosition[] = []

  for (let index = 0; index < safeCount; index += 1) {
    const progress = safeCount === 1 ? 0 : index / (safeCount - 1)
    const y = height - marginY - usableHeight * progress - (index === 0 ? bottomStopOffset : 0)

    if (index === 0 || index === safeCount - 1) {
      positions.push({
        x: marginLeft,
        y,
      })
      continue
    }

    const wave = Math.sin(progress * Math.PI * 1.15)
    const sway = Math.sin(progress * Math.PI * (safeCount - 1) + aspectRatio * 1.4)
    const bend = Math.cos(progress * Math.PI * 2.2 - aspectRatio * 0.8)
    const normalizedX = clamp(0.25 + wave * 0.44 + sway * 0.16 + bend * 0.08, 0.2, 0.92)

    positions.push({
      x: marginLeft + usableWidth * normalizedX,
      y,
    })
  }

  return positions
}

function buildSplinePath(stops: StopPosition[]) {
  if (stops.length < 2) {
    return ''
  }

  if (stops.length === 2) {
    const start = stops[0]!
    const end = stops[1]!
    return `M ${start.x} ${start.y} L ${end.x} ${end.y}`
  }

  const firstStop = stops[0]!
  let path = `M ${firstStop.x} ${firstStop.y}`

  for (let index = 0; index < stops.length - 1; index += 1) {
    const current = stops[index]!
    const next = stops[index + 1]!
    const previous = stops[index - 1] ?? current
    const afterNext = stops[index + 2] ?? next

    const controlPointOneX = current.x + (next.x - previous.x) / 6
    const controlPointOneY = current.y + (next.y - previous.y) / 6
    const controlPointTwoX = next.x - (afterNext.x - current.x) / 6
    const controlPointTwoY = next.y - (afterNext.y - current.y) / 6

    path += ` C ${controlPointOneX} ${controlPointOneY}, ${controlPointTwoX} ${controlPointTwoY}, ${next.x} ${next.y}`
  }

  return path
}

onMounted(() => {
  helpStore.setHelpContent({
    title: 'Spillkart',
    text: 'Her kan du velge hvilket stoppested du vil gå til. Spillene skal spilles i rekkefølgen Nyhetskvartalet, Fotografen, Postkontoret og Datasenteret. Når et stoppested er fullført, kan du gå tilbake og spille det på nytt.',
    buttonColor: '#caa400',
    backgroundColor: '#fff8cf',
  })

  setupResizeObserver()
  loadItems()
})
onBeforeUnmount(() => {
  resizeObserver?.disconnect()
})
</script>
<template>
  <section ref="mapElement" class="game-map" :style="mapBackgroundStyle">
    <svg
      v-if="splinePath"
      class="map-path"
      :viewBox="`0 0 ${mapSize.width} ${mapSize.height}`"
      preserveAspectRatio="none"
      aria-hidden="true"
    >
      <path class="map-path__shadow" :d="splinePath" pathLength="1" />
      <path class="map-path__line" :d="splinePath" pathLength="1" />
    </svg>

    <article
      v-for="(item, index) in positionedStops"
      :key="`${item.title}-${index}`"
      class="stop-card"
      :class="{ 'stop-card--interactive': isNavigableStop(item) }"
      :style="{
        left: `${item.x}px`,
        top: `${item.y}px`,
      }"
      :role="isNavigableStop(item) ? 'button' : undefined"
      :tabindex="isNavigableStop(item) ? 0 : undefined"
      @click="handleStopActivation(item)"
      @keydown.enter.prevent="handleStopActivation(item)"
      @keydown.space.prevent="handleStopActivation(item)"
    >
      <div class="stop-card__image-wrap">
        <img :src="item.image" :alt="item.title" class="stop-card__image" />
        <img
          v-if="item.locked"
          src="@/assets/images/lock.svg"
          alt="Locked"
          class="stop-card__lock"
        />
        <img
          v-else-if="item.showMedal"
          :src="medalIcon"
          alt="Medalje"
          class="stop-card__lock"
        />
      </div>
      <h2 class="stop-card__title">{{ item.title }}</h2>
    </article>

    <InfoModal :modal-id="lockedModalId">
      <section class="locked-modal">
        <p class="locked-modal__message">Lås opp med å løse de tidligere oppgavene</p>
        <button type="button" class="locked-modal__button" @click="closeLockedModal">OK</button>
      </section>
    </InfoModal>
  </section>
</template>
<style scoped>
:deep(.blur-modal-overlay) {
  position: fixed;
  inset: 0;
  z-index: 1000;
  display: grid;
  place-items: center;
}

.game-map {
  position: relative;
  width: 100vw;
  min-height: 100dvh;
  overflow: hidden;
  padding: 4vh 4vw;
  background-position: center;
  background-repeat: no-repeat;
  background-size: cover;
}

.map-path {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  overflow: visible;
  pointer-events: none;
}

.map-path__shadow {
  fill: none;
  stroke: var(--color-paper-border);
  stroke-width: 2.6;
  stroke-linecap: round;
  stroke-linejoin: round;
}

.map-path__line {
  fill: none;
  stroke: var(--color-paper-border);
  stroke-width: 20px;
  stroke-linecap: round;
  stroke-linejoin: round;
  /* stroke-dasharray: 0.045 0.03; */
}

.stop-card {
  position: absolute;
  z-index: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  width: min(20vw, 7.5rem);
  transform: translate(-50%, -50%);
}

.stop-card--interactive {
  cursor: pointer;
}

.stop-card--interactive:focus-visible {
  outline: 3px solid var(--color-white);
  outline-offset: 6px;
}

.stop-card__image-wrap {
  position: relative;
  display: grid;
  place-items: center;
  width: 100%;
}

.stop-card__image {
  display: block;
  width: 100%;
  height: auto;
}

.stop-card__lock {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
}

.stop-card__title {
  margin: 0.5rem 0 0;
  max-width: 100%;
  font-size: clamp(0.85rem, 1.8vw, 1.1rem);
  line-height: 1.1;
  text-align: center;
  text-shadow: 0 1px 3px var(--color-white);
}

.locked-modal {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  align-items: center;
  min-width: min(24rem, 82vw);
  padding: 1.5rem;
  text-align: center;
}

.locked-modal__message {
  margin: 0;
  font-size: 1.05rem;
  font-weight: 600;
  color: var(--color-border-fail);
}

.locked-modal__button {
  border: 0;
  border-radius: 999px;
  padding: 0.7rem 1.25rem;
  background: var(--color-border-fail);
  color: var(--color-white);
  font: inherit;
  cursor: pointer;
}

.locked-modal__button:hover {
  background: var(--color-btn-fail);
}

@media (max-width: 640px) {
  .game-map {
    padding: 5vh 5vw;
  }

  .stop-card {
    width: min(26vw, 6.5rem);
  }
}
</style>
