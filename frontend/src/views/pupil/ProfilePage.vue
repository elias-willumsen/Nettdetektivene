<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import wardrobeIcon from '@/assets/images/wardrobe.svg'
import newsquarterImage from '@/assets/images/newsquarter.png'
import postofficeImage from '@/assets/images/postoffice.png'
import photoboothImage from '@/assets/images/photobooth.png'
import datacenterImage from '@/assets/images/datacenter.png'
import lockIcon from '@/assets/images/lock.svg'
import filledStar from '@/assets/images/filled_star.svg'
import emptyStar from '@/assets/images/empty_star.svg'
import medalIcon from '@/assets/images/medalje.svg'
import hatIcon from '@/assets/images/avatar/accessories/top_hat.svg'
import trophyIcon from '@/assets/images/trophy.svg'
import profileBackground from '@/assets/images/profile_background.svg'
import { useHelpStore } from '@/stores/helpStore'
import { useGameStore } from '@/stores/gameStore'
import AvatarFigure from '@/components/avatar/AvatarFigure.vue'
import { avatarApi, type AvatarResponse } from '@/api/avatarService'
import type { StopPointProgressResponse } from '@/api/gameService'
import { defaultColors, getAccessoryDefinition } from '@/components/avatar/avatarFigureConfig'

const helpStore = useHelpStore()
const gameStore = useGameStore()

const defaultDisplayName = localStorage.getItem('username') || 'Detektiv X'

const profileAvatar = ref<AvatarResponse | null>(null)

type ProfileProgressStop = {
  title: string
  image: string
  stars: number
  totalStars: number
  locked: boolean
  stopPointIndex: number
}

const stopProfileMetadata: Record<
  string,
  { title: string; image: string }
> = {
  nyhetskvartalet: {
    title: 'Nyhetskvartalet',
    image: newsquarterImage,
  },
  fotografen: {
    title: 'Fotografen',
    image: photoboothImage,
  },
  postkontoret: {
    title: 'Postkontoret',
    image: postofficeImage,
  },
  datasenteret: {
    title: 'Datasenteret',
    image: datacenterImage,
  },
}

const profileDisplayName = computed(() => profileAvatar.value?.displayName || defaultDisplayName)
const profileGender = computed(() => profileAvatar.value?.gender || 'Jente')
const profileAccessory = computed(() => profileAvatar.value?.equippedObjectKey || null)
const currentLevel = computed(() => profileAvatar.value?.currentLevel || 1)
const currentXp = computed(() => profileAvatar.value?.score || 0)
const xpToNextLevel = computed(() => profileAvatar.value?.xpToNextLevel || 373)
const xpProgress = computed(() => profileAvatar.value?.xpProgressPercent || 0)
const nextRewardKey = computed(() => profileAvatar.value?.nextRewardKey || null)
const nextRewardLevel = computed(() => profileAvatar.value?.nextRewardLevel || null)
const nextRewardDefinition = computed(() => getAccessoryDefinition(nextRewardKey.value))
const nextRewardImage = computed(() => nextRewardDefinition.value?.image || hatIcon)
const nextRewardName = computed(() => nextRewardDefinition.value?.name || 'Alle premier')
const profileColors = computed(() => ({
  Hudfarge: profileAvatar.value?.skinColor || defaultColors.Hudfarge,
  Hår: profileAvatar.value?.hairColor || defaultColors.Hår,
  Øyne: profileAvatar.value?.eyeColor || defaultColors.Øyne,
  Klær: profileAvatar.value?.clothingColor || defaultColors.Klær,
}))
const progressStops = computed<ProfileProgressStop[]>(() =>
  [...(gameStore.progress?.stopPoints ?? [])]
    .sort((a, b) => a.stopPointIndex - b.stopPointIndex)
    .map(toProfileProgressStop)
    .filter((stop): stop is ProfileProgressStop => stop !== null),
)
const medalEligibleStops = computed(() =>
  (gameStore.progress?.stopPoints ?? []).filter((stopPoint) => isMedalEligibleStop(stopPoint.name)),
)
const collectedMedals = computed(
  () => medalEligibleStops.value.filter((stopPoint) => stopPoint.completed).length,
)
const totalMedals = computed(() => medalEligibleStops.value.length)

function normalizeStopTitle(title: string) {
  return title.trim().toLowerCase()
}

function isMedalEligibleStop(title: string) {
  const normalizedTitle = normalizeStopTitle(title)
  return normalizedTitle !== 'police' && normalizedTitle !== 'politistasjonen'
}

function toProfileProgressStop(stopPoint: StopPointProgressResponse): ProfileProgressStop | null {
  const metadata = stopProfileMetadata[normalizeStopTitle(stopPoint.name)]

  if (!metadata) {
    return null
  }

  return {
    title: metadata.title,
    image: metadata.image,
    stars: stopPoint.tasks.filter((task) => task.completed).length,
    totalStars: stopPoint.tasks.length,
    locked: !stopPoint.unlocked,
    stopPointIndex: stopPoint.stopPointIndex,
  }
}

function filledStars(total: number) {
  return Array.from({ length: total }, (_, index) => index)
}

onMounted(() => {
  helpStore.setHelpContent({
    title: 'Min profil',
    text: 'Her kan du se avataren din, garderoben, fremgangen din i spillene, medaljer, neste premie og nivået ditt. Trykk på garderoben for å endre avatar.',
    buttonColor: '#ffa11c',
    backgroundColor: '#fff8cf',
    buttonText: 'Skjønner',
  })

  void loadProfileAvatar()
  void gameStore.loadProgress()
})

async function loadProfileAvatar() {
  try {
    const response = await avatarApi.getMine()
    profileAvatar.value = response.data
  } catch {
    profileAvatar.value = null
  }
}
</script>

<template>
  <section class="profile-page">
    <div
      class="profile-background"
      :style="{ backgroundImage: `url(${profileBackground})` }"
      aria-hidden="true"
    ></div>

    <div class="profile-content">
      <div class="profile-grid">
        <div class="left-column">
          <article class="surface-card portrait-card">
            <div class="ui-tape tape tape-left"></div>
            <div class="ui-tape tape tape-right"></div>

            <div class="surface-frame portrait-frame">
              <div class="portrait-figure-shell">
                <AvatarFigure
                  :gender="profileGender"
                  :colors="profileColors"
                  :equipped-accessory-key="profileAccessory"
                />
              </div>
            </div>

            <p class="detective-name">{{ profileDisplayName }}</p>
          </article>

          <router-link to="/pupil/avatar" class="surface-card wardrobe-card">
            <span class="wardrobe-title">Garderobe</span>
            <img :src="wardrobeIcon" alt="Garderobe" class="wardrobe-image" />
          </router-link>
        </div>

        <div class="right-column">
          <article class="surface-card progress-panel">
            <h2>Fremgang</h2>

            <div class="progress-list">
              <div
                v-for="stop in progressStops"
                :key="stop.title"
                class="progress-stop"
                :class="{ locked: stop.locked }"
              >
                <div class="stop-image-wrap">
                  <img :src="stop.image" :alt="stop.title" class="stop-image" />
                  <img v-if="stop.locked" :src="lockIcon" alt="Låst" class="stop-lock" />
                </div>

                <div class="stars-row">
                  <img
                    v-for="starIndex in filledStars(stop.totalStars)"
                    :key="starIndex"
                    :src="starIndex < stop.stars ? filledStar : emptyStar"
                    alt="Stjerne"
                    class="star-icon"
                  />
                </div>
              </div>
            </div>
          </article>

          <div class="stats-row">
            <article class="surface-card stat-card medals-card">
              <h3>{{ collectedMedals }} av {{ totalMedals }}</h3>
              <img :src="medalIcon" alt="Medalje" class="medal-image" />
              <p>samlet</p>
            </article>

            <article class="surface-card stat-card reward-card">
              <h3>Neste premie</h3>
              <img :src="nextRewardImage" :alt="nextRewardName" class="reward-image" />
              <p v-if="nextRewardLevel">Låses opp i nivå {{ nextRewardLevel }}</p>
              <p v-else>Alle premier er låst opp</p>
            </article>
          </div>

          <article class="surface-card level-card">
            <div class="level-badge">
              <span class="level-label">Nivå</span>
              <div class="trophy-wrap">
                <img :src="trophyIcon" alt="Pokal" class="trophy-image" />
                <span class="level-number">{{ currentLevel }}</span>
              </div>
            </div>

            <div class="xp-section">
              <p class="xp-total">{{ currentXp }}xp</p>
              <div class="progress-track xp-bar">
                <div class="progress-fill xp-fill" :style="{ width: `${xpProgress}%` }"></div>
              </div>
              <p class="xp-next">{{ xpToNextLevel }}xp til nivå {{ currentLevel + 1 }}</p>
            </div>
          </article>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.profile-page {
  position: relative;
  min-height: 100%;
}

.profile-content {
  position: relative;
  z-index: 1;
  padding: 4.8rem 1rem calc(118px + 0.75rem);
}

.profile-background {
  position: fixed;
  top: -110px;
  left: 0;
  height: 100vh;
  height: calc(100dvh + 110px);
  right: 0;
  background-position: top center;
  background-repeat: no-repeat;
  background-size: cover;
  transform: scale(1.065);
  transform-origin: top center;
  pointer-events: none;
  z-index: 0;
}

.profile-grid {
  display: grid;
  grid-template-columns: minmax(230px, 320px) minmax(0, 1fr);
  gap: 1.1rem;
  max-width: 1180px;
  margin: 0 auto;
  align-items: start;
}

.left-column,
.right-column {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.portrait-card {
  position: relative;
  padding: 1rem 1rem 0.8rem;
}

.tape {
  position: absolute;
  top: 0.3rem;
  width: 92px;
  height: 16px;
  opacity: 0.9;
}

.tape-left {
  left: -1.75rem;
  transform: rotate(-38deg);
}

.tape-right {
  right: -1.75rem;
  transform: rotate(38deg);
}

.portrait-frame {
  aspect-ratio: 1 / 1.42;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 0.75rem;
  padding: 0.45rem 0.75rem 0.3rem;
}

.portrait-figure-shell {
  width: min(100%, 190px);
}

.detective-name {
  margin: 0;
  padding-top: 0.7rem;
  text-align: center;
  font-size: clamp(1.5rem, 2.3vw, 2.15rem);
  color: var(--color-ink-strong);
}

.wardrobe-card {
  width: min(100%, 220px);
  padding: 0.7rem 0.9rem 0.85rem;
  align-self: center;
  text-align: center;
  color: inherit;
  text-decoration: none;
}

.wardrobe-title {
  display: block;
  margin-bottom: 0.35rem;
  font-size: 1.1rem;
  color: var(--color-ink-strong);
}

.wardrobe-image {
  width: min(100%, 88px);
  height: auto;
}

.progress-panel {
  padding: 0.85rem 1rem 1rem;
}

.progress-panel h2 {
  margin: 0 0 0.65rem;
  text-align: center;
  font-size: clamp(1.8rem, 2.5vw, 2.6rem);
  font-weight: 500;
  color: var(--color-ink-strong);
}

.progress-list {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 0.75rem;
}

.progress-stop {
  text-align: center;
}

.stop-image-wrap {
  position: relative;
  min-height: 126px;
  display: flex;
  align-items: flex-end;
  justify-content: center;
  padding: 0.35rem;
}

.stop-image {
  max-width: 100%;
  max-height: 104px;
  object-fit: contain;
}

.stop-lock {
  position: absolute;
  width: 44px;
  bottom: 14px;
}

.stars-row {
  display: flex;
  justify-content: center;
  gap: 0.2rem;
  margin-top: 0.2rem;
}

.star-icon {
  width: 22px;
  height: 22px;
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 1rem;
}

.stat-card {
  min-height: 180px;
  padding: 0.85rem 1rem;
  text-align: center;
}

.stat-card h3 {
  margin: 0 0 0.45rem;
  font-size: clamp(1.6rem, 2.2vw, 2.15rem);
  font-weight: 500;
  color: var(--color-ink-soft);
}

.stat-card p {
  margin: 0.4rem 0 0;
  font-size: 1rem;
  color: var(--color-ink-soft);
}

.medal-image {
  width: 82px;
  height: auto;
}

.reward-image {
  width: min(100%, 98px);
  height: auto;
  margin-top: 0.45rem;
}

.level-card {
  display: grid;
  grid-template-columns: 200px minmax(0, 1fr);
  gap: 1rem;
  align-items: center;
  padding: 0.85rem 1rem;
}

.level-badge {
  text-align: center;
  color: var(--color-accent-primary);
}

.level-label {
  display: block;
  font-size: 0.95rem;
  margin-bottom: 0.1rem;
}

.trophy-wrap {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.trophy-image {
  width: 88px;
  height: auto;
}

.level-number {
  position: absolute;
  top: 16px;
  font-size: 2.45rem;
  font-weight: 700;
  line-height: 1;
}

.xp-section {
  text-align: center;
  color: var(--color-accent-primary);
}

.xp-total {
  margin: 0 0 0.6rem;
  font-size: clamp(1.8rem, 2.6vw, 2.4rem);
  font-weight: 700;
}

.xp-bar {
  width: min(100%, 300px);
  height: 20px;
  margin: 0 auto;
  overflow: hidden;
}

.xp-fill {
  height: 100%;
}

.xp-next {
  margin: 0.6rem 0 0;
  font-size: clamp(1.05rem, 1.7vw, 1.45rem);
}

@media (max-width: 1080px) {
  .profile-grid {
    grid-template-columns: 280px minmax(0, 1fr);
  }

  .progress-list {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .stop-image-wrap {
    min-height: 118px;
  }
}

@media (max-width: 860px) {
  .profile-content {
    padding: 4.4rem 0.9rem calc(112px + 0.9rem);
  }

  .profile-grid {
    grid-template-columns: 1fr;
  }

  .wardrobe-card {
    align-self: flex-start;
  }

  .level-card {
    grid-template-columns: 1fr;
    text-align: center;
  }
}

@media (max-width: 620px) {
  .profile-content {
    padding: 4.1rem 0.75rem calc(124px + 1rem);
  }

  .portrait-card {
    padding-inline: 0.9rem;
  }

  .tape {
    width: 72px;
    height: 15px;
  }

  .stats-row,
  .progress-list {
    grid-template-columns: 1fr;
  }

  .stat-card {
    min-height: unset;
  }

  .wardrobe-card {
    width: 100%;
    align-self: stretch;
  }

  .xp-bar {
    width: 100%;
  }
}
</style>