<script setup lang="ts">
import leaderboardBackground from '@/assets/images/leaderboard_bakgrunn.svg'
import leaderboardTitle from '@/assets/images/leaderboard_tittel.svg'
import firstPlaceMedal from '@/assets/images/forsteplass.svg'
import secondPlaceMedal from '@/assets/images/andreplass.svg'
import thirdPlaceMedal from '@/assets/images/tredjeplass.svg'
import { onMounted } from 'vue'
import { useHelpStore } from '@/stores/helpStore'

const helpStore = useHelpStore()

onMounted(() => {
  helpStore.setHelpContent({
    title: 'Ledertavle',
    text: 'Her kan du se en oversikt over klasser og poeng. Ledertavlen viser hvem som ligger best an, og markerer din klasse når den er med i listen.',
    buttonColor: '#5ec4ef',
    backgroundColor: '#eefbea',
  })
})

import { leaderboardApi } from '@/api/leaderboardService'
import {ref, onMounted} from 'vue'

type LeaderboardEntry = {
  id: number
  className: string
  points: number
  isCurrentClass?: boolean
  medal?: string
}

const classrooms = ref<LeaderboardEntry[]>([])
const medals = [firstPlaceMedal, secondPlaceMedal, thirdPlaceMedal]

async function getScore() {
  try {
    const response = await leaderboardApi.getScore({
      request: localStorage.getItem('username')
    })

    const classroomTitles : string[] = response.data.classroomTitle.split(',').map(c => c.trim());

    response.data.leaderboardResponses.sort(function(a, b){return b.score-a.score});

    classrooms.value = response.data.leaderboardResponses.map(
      (item, index): LeaderboardEntry => ({
        id: index +1,
        className: item.classTitle,
        points: item.score,
        isCurrentClass: classroomTitles.includes(item.classTitle),
        medal: medals[index]
      })
    )

  } catch (error) {

  }
}

onMounted(()=> {
  getScore()
})

</script>

<template>
  <section class="leaderboard-page">
    <div
      class="leaderboard-background"
      :style="{ backgroundImage: `url(${leaderboardBackground})` }"
      aria-hidden="true"
    ></div>

    <div class="leaderboard-content">
      <header class="leaderboard-title-wrap">
        <img :src="leaderboardTitle" alt="" class="leaderboard-title-banner" />
        <h1>Ledertavle</h1>
      </header>

      <article class="leaderboard-board surface-card">
        <div class="leaderboard-list">
          <div v-for="entry in classrooms" :key="entry.id" class="leaderboard-row-wrap">
            <div class="leaderboard-medal-slot">
              <img
                v-if="entry.medal"
                :src="entry.medal"
                :alt="`Plass ${entry.id}`"
                class="leaderboard-medal"
              />
            </div>

            <div class="leaderboard-row" :class="{ 'is-current-class': entry.isCurrentClass }">
              <div class="leaderboard-class">
                <span class="leaderboard-class-name">{{ entry.className }}</span>
                <span v-if="entry.isCurrentClass" class="leaderboard-class-note">Din klasse!</span>
              </div>

              <span class="leaderboard-points">{{ entry.points }}p</span>
            </div>
          </div>
        </div>
      </article>
    </div>
  </section>
</template>

<style scoped>
.leaderboard-page {
  position: relative;
  min-height: 100%;
}

.leaderboard-background {
  position: fixed;
  top: 0;
  right: -1rem;
  bottom: 0;
  left: -1rem;
  background-position: center top;
  background-repeat: no-repeat;
  background-size: cover;
  pointer-events: none;
  z-index: 0;
}

.leaderboard-content {
  position: relative;
  z-index: 1;
  padding: 4.05rem 1rem calc(118px + 0.85rem);
}

.leaderboard-title-wrap {
  position: relative;
  width: min(100%, 540px);
  margin: 0 auto 0.9rem;
  display: flex;
  align-items: center;
  justify-content: center;
}

.leaderboard-title-banner {
  display: block;
  width: 100%;
  height: auto;
}

.leaderboard-title-wrap h1 {
  position: absolute;
  inset: 0;
  margin: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #17130f;
  font-size: clamp(1.55rem, 3vw, 2.45rem);
  font-weight: 400;
}

.leaderboard-board {
  width: min(100%, 920px);
  margin: 0 auto;
  padding: 1.15rem 0.95rem 1.25rem;
  border-radius: 1.75rem;
  background: rgba(245, 252, 238, 0.92);
}

.leaderboard-list {
  display: flex;
  flex-direction: column;
  gap: 0.8rem;
}

.leaderboard-row-wrap {
  display: grid;
  grid-template-columns: 46px minmax(0, 1fr);
  align-items: center;
  gap: 0.65rem;
}

.leaderboard-medal-slot {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 1px;
}

.leaderboard-medal {
  width: 40px;
  height: auto;
}

.leaderboard-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.8rem;
  min-height: 56px;
  padding: 0.62rem 0.95rem;
  border-radius: 1rem;
  background: rgba(162, 198, 220, 0.96);
}

.leaderboard-row.is-current-class {
  background: rgba(94, 196, 239, 0.96);
}

.leaderboard-class {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.leaderboard-class-name {
  font-size: clamp(1.2rem, 2.2vw, 2rem);
  color: #17130f;
  line-height: 1;
  text-transform: lowercase;
}

.leaderboard-class-note {
  margin-top: 0.1rem;
  font-size: 0.8rem;
  color: #2c4d62;
}

.leaderboard-points {
  flex-shrink: 0;
  font-size: clamp(1.35rem, 2.35vw, 2.2rem);
  color: #17130f;
  line-height: 1;
}

@media (max-width: 900px) {
  .leaderboard-board {
    width: min(100%, 820px);
    padding: 1rem 0.8rem 1.15rem;
  }

  .leaderboard-row {
    min-height: 54px;
    padding: 0.62rem 0.8rem;
  }

  .leaderboard-medal {
    width: 36px;
  }
}

@media (max-width: 620px) {
  .leaderboard-content {
    padding: 4.25rem 0.75rem calc(124px + 1rem);
  }

  .leaderboard-title-wrap {
    margin-bottom: 1rem;
    width: min(100%, 460px);
  }

  .leaderboard-board {
    border-radius: 1.45rem;
    padding: 0.95rem 0.65rem 1.05rem;
  }

  .leaderboard-row-wrap {
    grid-template-columns: 34px minmax(0, 1fr);
    gap: 0.5rem;
  }

  .leaderboard-medal {
    width: 30px;
  }

  .leaderboard-row {
    min-height: 50px;
    padding: 0.55rem 0.7rem;
    border-radius: 0.85rem;
  }

  .leaderboard-class-name {
    font-size: clamp(1rem, 5vw, 1.45rem);
  }

  .leaderboard-class-note {
    font-size: 0.72rem;
  }

  .leaderboard-points {
    font-size: clamp(1.05rem, 4.5vw, 1.55rem);
  }
}
</style>
