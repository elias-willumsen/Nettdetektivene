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
            <div class="phone-notch"></div>
            <div class="phone-screen">
              <div class="email-app">
                <div class="email-header">
                  <p><span>Fra:</span> {{ emailContent.sender }}</p>
                  <p><span>Emne:</span> {{ emailContent.title }}</p>
                </div>
                <div class="email-content">
                  <p>{{ emailContent.text }}</p>
                  <p class="email-link" v-if="emailContent.link">{{ emailContent.link }}</p>
                </div>
              </div>
            </div>
            <div class="phone-home-indicator"></div>
          </div>
        </section>

        <section class="action-section">
          <h2>Hva vil du gjøre?</h2>
          <div class="options-list">
            <button
                v-for="(option, index) in emailOptions"
                :key="index"
                class="option-card"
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
              class="check-btn"
              :disabled="selectedOptionIndex === null || hasSubmitted || levelStore.isLoading"
              @click="submitAnswer"
          >
            {{ levelStore.isLoading ? 'Laster...' : 'Sjekk e-post' }}
          </button>
        </section>
      </section>

      <div v-if="showIntroPopup && levelStore.introNote" class="intro-overlay">
        <div class="intro-card">
          <h2>{{ levelStore.introNote.title }}</h2>
          <p>{{ levelStore.introNote.text }}</p>
          <button class="start-btn" @click="closeIntroPopup">Start oppdrag</button>
        </div>
      </div>

      <TaskResultPopup
          :visible="showPopup"
          :is-correct="isCorrect ?? false"
          :title="popupTitle"
          :subtitle="popupSubtitle"
          :tip-text="!isCorrect ? levelStore.currentLevel?.explanation : ''"
          :primary-button-text="isCorrect ? (currentLevelNumber < TOTAL_LEVELS ? 'Neste' : 'Ferdig') : 'Prøv igjen'"
          :secondary-button-text="'Til kartet'"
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
.profile-page.postoffice-view {
  min-height: 100vh;
  background-color: #fff9f2;
  padding: 20px;
}

.post-office-view {
  max-width: 1000px;
  margin: 0 auto;
  padding: 4px 0 8px;
  display: grid;
  gap: 12px;
  box-sizing: border-box;
}

:deep(.content) {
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

.phone-speaker.left {
  left: 20px;
}

.phone-speaker.right {
  right: 20px;
}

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
  background: white;
  border-radius: 30px;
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

.email-meta span {
  font-weight: 700;
}

.email-body {
  padding: 16px 18px 18px;
  display: flex;
  flex-direction: column;
}

.email-app {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.email-header {
  padding: 20px;
  background: #f1f1f1;
  border-bottom: 1px solid #ddd;
  font-size: 0.9rem;
}

.email-header span { font-weight: bold; }

.email-content {
  padding: 20px;
  font-size: 1rem;
  line-height: 1.5;
}

.email-link {
  color: #007aff;
  text-decoration: underline;
  margin-top: 15px;
  font-size: 0.9rem;
}

.action-section h2 { margin-bottom: 20px; }

.options-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.check-btn {
  width: 100%;
  margin-top: 20px;
  padding: 16px;
  background: #FFB74D;
  color: white;
  border: none;
  border-radius: 50px;
  font-weight: bold;
  cursor: pointer;
}

.check-btn:disabled { background: #ccc; }

/* Popups */
.intro-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.7);
  display: flex;
  justify-content: center;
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

.intro-card {
  background: white;
  padding: 40px;
  border-radius: 24px;
  max-width: 500px;
  text-align: center;
  border: 4px solid #FFB74D;
}

.start-btn {
  margin-top: 20px;
  padding: 12px 30px;
  background: #FFB74D;
  color: white;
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

.error-text {
  max-width: 840px;
  margin: 0 auto;
  padding: 10px 14px;
  border-radius: var(--radius-md);
  background: var(--color-background-error);
  color: var(--color-text-danger);
  font-weight: 600;
}

.phone-notch,
.phone-home-indicator {
  display: none;
}

@media (max-width: 1100px) and (min-width: 881px) {
  .content-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }

  .phone-frame {
    width: min(620px, 95%);
    aspect-ratio: 16 / 9;
    padding: 20px 40px;
    border-radius: 40px;
  }

  .phone-screen {
    height: 100%;
    min-height: 0;
    font-size: clamp(1rem, 1.2vw, 1.1rem);
  }

  .question-section {
    max-width: 700px;
    margin: 0 auto;
  }
}

@media (max-width: 880px) {
  .content-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }

  .phone-wrapper {
    justify-content: center;
  }

  .phone-frame {
    width: min(340px, 100%);
    aspect-ratio: 9 / 18.5;
    padding: 16px 12px 18px;
    border-radius: 38px;
    background: linear-gradient(
      180deg,
      var(--color-phone-body-mobile-start) 0%,
      var(--color-phone-body-mobile-end) 100%
    );
    box-shadow: var(--shadow-phone-mobile);
    display: flex;
    align-items: stretch;
  }

  .phone-screen {
    width: 100%;
    height: 100%;
    min-height: 0;
    border-radius: 30px;
    overflow: hidden;
    font-size: clamp(1.05rem, 1.8vh, 1.25rem);
  }

  .phone-speaker,
  .phone-camera {
    display: none;
  }

  .phone-notch {
    display: block;
    position: absolute;
    top: 8px;
    left: 50%;
    transform: translateX(-50%);
    width: 110px;
    height: 18px;
    background: var(--color-phone-notch);
    border-bottom-left-radius: 14px;
    border-bottom-right-radius: 14px;
    z-index: 2;
  }

  .phone-home-indicator {
    display: block;
    position: absolute;
    bottom: 8px;
    left: 50%;
    transform: translateX(-50%);
    width: 110px;
    height: 5px;
    border-radius: var(--radius-pill);
    background: var(--color-phone-home-indicator);
  }

  .email-meta {
    padding: 12px 16px;
  }

  .email-meta p {
    margin-top: 14px;
    font-size: 0.95em;
  }

  .email-body {
    padding: clamp(14px, 2vh, 22px);
    gap: clamp(8px, 1.2vh, 14px);
  }

  .email-body p {
    font-size: 1.05em;
    line-height: 1.5;
  }

  .question-section {
    max-width: 520px;
    margin: 0 auto;
  }
}

@media (max-width: 600px) {
  .phone-frame {
    width: min(300px, 100%);
    aspect-ratio: 9 / 18.5;
    padding: 14px 10px 16px;
    border-radius: 30px;
  }

  .phone-screen {
    height: 100%;
    min-height: 0;
    border-radius: 24px;
  }

  .question-section {
    padding: 14px;
  }

  .option-button {
    padding: 14px 14px;
    font-size: 0.95rem;
  }
}
</style>