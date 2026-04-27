<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import TaskResultPopup from '@/components/game/TaskResultPopup.vue'
import GameHeader from '@/components/game/GameHeader.vue'
import { useLevelStore, type EmailContent, type AnswerOption } from "@/stores/levelStore.ts"

const router = useRouter()
const levelStore = useLevelStore()

const LOCATION_ID = 1;
const TOTAL_LEVELS = 3;

const showPopup = ref(false)
const showIntroPopup = ref(false)
const isCorrect = ref<boolean | null>(null)
const selectedOptionIndex = ref<number | null>(null)
const hasSubmitted = ref(false)
const currentLevelNumber = ref(1)

const emailContent = computed(() => {
  if (levelStore.currentLevel?.taskType === 'EMAIL_DETECTOR') {
    return levelStore.currentLevel.content as EmailContent;
  }
  return null;
});

const emailOptions = computed(() => {
  return (levelStore.currentLevel?.options as AnswerOption[]) || [];
});

onMounted(async () => {
  await levelStore.fetchIntroNote(LOCATION_ID);
  if (levelStore.introNote) {
    showIntroPopup.value = true;
  }
  await loadCurrentLevel();
});

async function loadCurrentLevel() {
  await levelStore.fetchLevel(LOCATION_ID, currentLevelNumber.value);
}

function selectOption(index: number) {
  if (hasSubmitted.value || levelStore.isLoading) return;
  selectedOptionIndex.value = index;
}

function submitAnswer() {
  if (selectedOptionIndex.value === null || !emailOptions.value.length) return;

  const selected = emailOptions.value[selectedOptionIndex.value];
  if (selected) {
    isCorrect.value = selected.isCorrect;
    hasSubmitted.value = true;
    showPopup.value = true;
  }
}

const closeIntroPopup = () => {
  showIntroPopup.value = false;
};

async function handlePrimaryAction() {
  if (isCorrect.value) {
    if (currentLevelNumber.value < TOTAL_LEVELS) {
      currentLevelNumber.value++;
      resetState();
      await loadCurrentLevel();
    } else {
      router.push('/pupil/temp-game-map');
    }
  } else {
    hasSubmitted.value = false;
    selectedOptionIndex.value = null;
    isCorrect.value = null;
    showPopup.value = false;
  }
}

function resetState() {
  selectedOptionIndex.value = null;
  hasSubmitted.value = false;
  isCorrect.value = null;
  showPopup.value = false;
}

function goToMap() {
  router.push('/pupil/temp-game-map');
}

const popupTitle = computed(() => isCorrect.value ? 'Bra jobbet!' : 'Vær forsiktig...');
const popupSubtitle = computed(() => {
  if (isCorrect.value) {
    return currentLevelNumber.value === TOTAL_LEVELS
        ? 'Du har sjekket all posten og avslørt svindlerne!'
        : `Du fullførte nivå ${currentLevelNumber.value} av ${TOTAL_LEVELS}.`;
  }
  return 'Dette ser ut som en mistenkelig e-post.';
});
</script>

<template>
  <section class="profile-page postoffice-view">
    <div class="post-office-view" v-if="levelStore.currentLevel && emailContent">
      <GameHeader
          title="Postkontoret"
          :level="currentLevelNumber"
          :total-levels="TOTAL_LEVELS"
          :desc="levelStore.currentLevel.description || 'Vurder e-posten i telefonen.'"
          color="#FFB74D"
      />

      <p v-if="levelStore.error" class="error-text">
        {{ levelStore.error }}
      </p>

      <section class="content-grid">
        <section class="phone-wrapper">
          <div class="phone-frame">
            <div class="phone-speaker left"></div>
            <div class="phone-speaker right"></div>
            <div class="phone-camera"></div>
            <div class="phone-notch"></div>

            <div class="phone-screen">
              <div class="email-card">
                <div class="email-meta">
                  <p><span>Fra:</span> {{ emailContent.sender }}</p>
                  <p><span>Emne:</span> {{ emailContent.title }}</p>
                </div>
                <div class="email-body">
                  <p>{{ emailContent.text }}</p>
                  <p class="link-line" v-if="emailContent.link">{{ emailContent.link }}</p>
                </div>
              </div>
            </div>
            <div class="phone-home-indicator"></div>
          </div>
        </section>

        <section class="question-section">
          <h2>Hva vil du gjøre?</h2>
          <div class="options">
            <button
                v-for="(option, index) in emailOptions"
                :key="index"
                class="option-button"
                :class="{
                  selected: selectedOptionIndex === index,
                  disabled: hasSubmitted || levelStore.isLoading
                }"
                :disabled="hasSubmitted || levelStore.isLoading"
                @click="selectOption(index)"
            >
              {{ option.text }}
            </button>
          </div>

          <button
              class="submit-button"
              :disabled="selectedOptionIndex === null || hasSubmitted || levelStore.isLoading"
              @click="submitAnswer"
          >
            {{ levelStore.isLoading ? 'Laster...' : 'Sjekk e-post' }}
          </button>
        </section>
      </section>

      <div v-if="showIntroPopup && levelStore.introNote" class="intro-popup-overlay">
        <div class="intro-popup-card">
          <h2 class="intro-popup-title">{{ levelStore.introNote.title }}</h2>
          <p class="intro-popup-text">
            {{ levelStore.introNote.text }}
          </p>
          <button class="intro-popup-button" @click="closeIntroPopup">Start oppdrag</button>
        </div>
      </div>

      <TaskResultPopup
          :visible="showPopup"
          :is-correct="isCorrect ?? false"
          :title="popupTitle"
          :subtitle="popupSubtitle"
          :tip-text="!isCorrect ? levelStore.currentLevel?.explanation : ''"
          :primary-button-text="isCorrect ? (currentLevelNumber < TOTAL_LEVELS ? 'Neste' : 'Ferdig') : 'Prøv igjen'"
          secondary-button-text="Til kartet"
          @primary="handlePrimaryAction"
          @secondary="goToMap"
      />
    </div>

    <div v-else-if="levelStore.isLoading" class="loading-container">
      <div class="spinner"></div>
      <p>Henter posten...</p>
    </div>
  </section>
</template>

<style scoped>
.post-office-view {
  max-width: 100vw;
  margin: 0 auto;
  padding: 4px 0 8px;
  display: grid;
  gap: 12px;
  box-sizing: border-box;
  font-family: var(--font-family);
}

.profile-page.postoffice-view {
  min-height: 100vh;
  background: var(--color-page-bg);
}

.content-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.5fr) minmax(300px, 0.85fr);
  gap: var(--space-lg, 1rem);
  align-items: center;
}

.phone-wrapper {
  display: flex;
  justify-content: center;
}

.phone-frame {
  position: relative;
  width: min(680px, 100%);
  background: linear-gradient(
      180deg,
      var(--color-phone-body-start) 0%,
      var(--color-phone-body-end) 100%
  );
  box-shadow: var(--shadow-phone);
  border-radius: 48px;
  padding: clamp(18px, 2.2vh, 24px) 46px;
}

.phone-speaker {
  position: absolute;
  top: 50%;
  width: 10px;
  height: clamp(90px, 10vh, 120px);
  transform: translateY(-50%);
  background: var(--color-phone-detail);
  border-radius: var(--radius-pill);
  box-shadow: inset 0 0 0 3px var(--color-phone-detail-dark);
}

.phone-speaker.left { left: 20px; }
.phone-speaker.right { right: 20px; }

.phone-camera {
  position: absolute;
  right: 20px;
  bottom: clamp(78px, 9vh, 104px);
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: var(--color-phone-camera);
  box-shadow: inset 0 0 0 2px var(--color-phone-detail-dark);
}

.phone-screen {
  background: var(--color-background-page);
  border-radius: 24px;
  overflow: hidden;
  min-height: clamp(300px, 36vh, 420px);
}

.email-card {
  background: var(--color-background-surface);
  min-height: 100%;
}

.email-meta {
  background: var(--color-background-surface-muted);
  padding: 12px 18px;
  border-bottom: var(--border-width-thin) solid var(--color-panel-border);
}

.email-meta p {
  margin: 2px 0;
  font-size: 0.9rem;
  color: var(--color-text);
  word-break: break-word;
}

.email-meta span { font-weight: 700; }

.email-body {
  padding: 16px 18px 18px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.email-body p {
  margin: 0;
  font-size: 0.94rem;
  line-height: 1.35;
  color: var(--color-text);
  word-break: break-word;
}

.link-line {
  color: var(--color-link);
  text-decoration: underline;
}

.question-section {
  width: 100%;
  background: var(--color-background-panel);
  border: var(--border-width-normal) solid var(--color-panel-border);
  border-radius: var(--radius-lg);
  padding: 16px 16px 18px;
  box-sizing: border-box;
}

.question-section h2 {
  margin: 0 0 14px;
  font-size: 1.2rem;
  color: var(--color-text-heading);
}

.options {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.option-button {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 16px;
  background: var(--color-background-option);
  border: var(--border-width-normal) solid var(--color-option-border);
  color: var(--color-text-heading);
  transition: var(--transition-fast);
  border-radius: var(--radius-md);
  text-align: left;
  font-size: 0.95rem;
  cursor: pointer;
}

.option-button:hover:not(:disabled) {
  background: var(--color-background-option-hover);
  border-color: var(--color-option-border-hover);
}

.option-button.selected {
  border-color: var(--color-option-border-selected);
  background: var(--color-background-option-selected);
}

.submit-button {
  width: 100%;
  margin-top: 14px;
  padding: 11px 20px;
  border: none;
  font-size: 0.95rem;
  font-weight: 700;
  cursor: pointer;
  background: var(--color-submit);
  color: var(--color-white);
  border-radius: var(--radius-pill);
  transition: var(--transition-fast);
}

.submit-button:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

.intro-popup-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9998;
  padding: 20px;
}

.intro-popup-card {
  background: white;
  border: 4px solid #FFB74D;
  border-radius: 24px;
  padding: 28px 24px;
  width: min(700px, 100%);
  text-align: center;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
}

.intro-popup-title { margin: 0 0 16px; font-size: 2rem; }
.intro-popup-text { margin: 0 0 24px; font-size: 1.1rem; line-height: 1.6; }
.intro-popup-button {
  background: var(--color-submit, #FFB74D);
  border: none;
  color: white;
  border-radius: var(--radius-pill, 50px);
  padding: 12px 32px;
  font-weight: 600;
  cursor: pointer;
}

@media (max-width: 1100px) and (min-width: 881px) {
  .content-grid { grid-template-columns: 1fr; gap: 20px; }
  .phone-frame { width: min(620px, 95%); aspect-ratio: 16 / 9; padding: 20px 40px; }
  .phone-screen { height: 100%; min-height: 0; }
  .question-section { max-width: 700px; margin: 0 auto; }
}

@media (max-width: 880px) {
  .content-grid { grid-template-columns: 1fr; gap: 16px; }
  .phone-frame {
    width: min(340px, 100%);
    aspect-ratio: 9 / 18.5;
    padding: 16px 12px 18px;
    display: flex;
    flex-direction: column;
  }
  .phone-screen { width: 100%; height: 100%; min-height: 0; border-radius: 30px; }
  .phone-speaker, .phone-camera { display: none; }
  .phone-notch {
    display: block; position: absolute; top: 8px; left: 50%;
    transform: translateX(-50%); width: 110px; height: 18px;
    background: #333; border-bottom-left-radius: 14px; border-bottom-right-radius: 14px;
  }
  .phone-home-indicator {
    display: block; position: absolute; bottom: 8px; left: 50%;
    transform: translateX(-50%); width: 110px; height: 5px;
    background: #ccc; border-radius: 10px;
  }
  .question-section { max-width: 520px; margin: 0 auto; }
}
</style>