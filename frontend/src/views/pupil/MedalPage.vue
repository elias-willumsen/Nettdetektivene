<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useHelpStore } from '@/stores/helpStore'
import { useGameStore } from '@/stores/gameStore'
import type { StopPointProgressResponse } from '@/api/gameService'

import medalIcon from '@/assets/images/medalje.svg'
import lockIcon from '@/assets/images/lock.svg'
import boss from '@/assets/images/boss_laugh.svg'
import news from '@/assets/images/newspaper.svg'
import photo from '@/assets/images/photo.svg'
import mail from '@/assets/images/mail.svg'

const helpStore = useHelpStore()
const gameStore = useGameStore()

type MedalCard = {
  title: string
  context: string
  picture: string
  completed: boolean
  stopPointIndex: number
}

const medalMetadataByTitle: Record<
  string,
  { title: string; context: string; picture: string }
> = {
  nyhetskvartalet: {
    title: 'Nyhetskvartalet',
    context: 'Avsløre falsk nyhet',
    picture: news,
  },
  fotografen: {
    title: 'Fotografen',
    context: 'Avsløre falske bilder',
    picture: photo,
  },
  postkontoret: {
    title: 'Postkontoret',
    context: 'Avsløre falske poster',
    picture: mail,
  },
  datasenteret: {
    title: 'Datasenteret',
    context: 'Avsløre datatyven',
    picture: boss,
  },
}

const medalCards = computed<MedalCard[]>(() =>
  [...(gameStore.progress?.stopPoints ?? [])]
    .filter((stopPoint) => isMedalEligibleStop(stopPoint.name))
    .sort((a, b) => a.stopPointIndex - b.stopPointIndex)
    .map(toMedalCard)
    .filter((card): card is MedalCard => card !== null),
)

const collectedMedals = computed(
  () => medalCards.value.filter((card) => card.completed).length,
)
const totalMedals = computed(() => medalCards.value.length)

function normalizeStopTitle(title: string) {
  return title.trim().toLowerCase()
}

function isMedalEligibleStop(title: string) {
  const normalizedTitle = normalizeStopTitle(title)
  return normalizedTitle !== 'police' && normalizedTitle !== 'politistasjonen'
}

function toMedalCard(stopPoint: StopPointProgressResponse): MedalCard | null {
  const metadata = medalMetadataByTitle[normalizeStopTitle(stopPoint.name)]

  if (!metadata) {
    return null
  }

  return {
    ...metadata,
    completed: stopPoint.completed,
    stopPointIndex: stopPoint.stopPointIndex,
  }
}

onMounted(() => {
  helpStore.setHelpContent({
    title: 'Medaljer',
    text: 'Her vil du kunne se medaljer og merker du har samlet. Medaljene kan brukes til å vise hva du har fullført og mestret i spillet.',
    buttonColor: '#f4a62a',
    backgroundColor: '#fff8cf',
  })

  void gameStore.loadProgress()
})
</script>

<template>
  <div class="wrapper">
    <div class="leftSide"></div>

    <div class="middle">
      <div
        v-for="value in medalCards"
        :key="value.stopPointIndex"
        class="cube"
        :class="{ 'cube--completed': value.completed, 'cube--locked': !value.completed }"
      >
        <p class="cube__title">{{ value.title }}</p>
        <p class="cube__context">{{ value.context }}</p>
        <div class="cube__image-wrap">
          <img :src="value.picture" :alt="value.title" class="cube__image" />
          <img
            v-if="value.completed"
            :src="medalIcon"
            alt="Medalje"
            class="cube__status cube__status--medal"
          />
          <img v-else :src="lockIcon" alt="Låst" class="cube__status cube__status--lock" />
        </div>
      </div>
    </div>

    <div class="rightSide">
      <div class="rightSideContent">
        <p><strong>{{ collectedMedals }} av {{ totalMedals }}</strong><br />Medaljer</p>
        <img :src="medalIcon" alt="Medaljeoversikt" />
      </div>
    </div>
  </div>
</template>

<style scoped>
@media (max-width: 800px) {
  .middle {
    display: flex !important;
    flex-direction: column;
    overflow-y: auto;
    height: 100%;
    width: 100%;
  }

  .cube {
    width: 100%;
    min-height: 120px;
    aspect-ratio: auto;
  }

  .cube__title,
  .cube__context {
    max-width: 90%;
  }
}

.wrapper {
  width: 100vw;
  height: 100dvh;
  padding-top: 20px;
  display: grid;
  grid-template-columns: 20% 60% 20%;
  background-color: rgba(255, 234, 0, 0.675);
  overflow-y: auto;
}

.leftSide {
  grid-column: 1;
}

.middle {
  grid-column: 2;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  grid-template-rows: repeat(3, 1fr);
  padding: 10px;
  gap: 10px;
  height: 100%;
  width: 100%;
}

.rightSide {
  grid-column: 3;
  display: flex;
  justify-content: flex-start;
  align-items: center;
  position: relative;
  flex-direction: column;
}

.rightSideContent {
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
  flex-direction: column;
}

.rightSideContent img {
  width: min(180px, 100%);
  height: auto;
}

.rightSideContent p {
  position: absolute;
  z-index: 2;
  text-align: center;
}

.cube {
  width: 80%;
  height: 80%;
  aspect-ratio: 1 / 1;
  border-radius: 20%;
  display: flex;
  justify-content: center;
  align-items: center;
  flex-direction: column;
  border: 4px inset goldenrod;
  padding: 0.75rem;
  text-align: center;
}

.cube--completed {
  background-color: #f2c94c;
}

.cube--locked {
  background-color: lightgray;
}

.cube__image-wrap {
  position: relative;
  width: 20%;
  aspect-ratio: 1 / 1;
  display: grid;
  place-items: center;
  flex-shrink: 0;
}

.cube__image {
  width: 100%;
  aspect-ratio: 1 / 1;
}

.cube__status {
  position: absolute;
  right: -18%;
  bottom: -18%;
}

.cube__status--medal {
  width: 60%;
  height: 60%;
}

.cube__status--lock {
  width: 68%;
  height: 68%;
}

.cube__title {
  margin: 0 0 0.3rem;
  font-size: 100%;
  font-weight: 700;
}

.cube__context {
  margin: 0 0 0.6rem;
  font-size: 100%;
}
</style>
