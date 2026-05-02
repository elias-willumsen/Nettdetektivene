<script setup lang="ts">
import { ref, onMounted, computed, onUnmounted } from "vue";
import { useRouter } from "vue-router";
import { useLevelStore } from "@/stores/levelStore.ts";
import GameHeader from "@/components/game/GameHeader.vue";
import TaskResultPopup from "@/components/game/TaskResultPopup.vue";

const props = defineProps<{
  levelData: any;
  currentLevelNumber: number;
}>();

const emit = defineEmits(["completed"]);
const levelStore = useLevelStore();
const router = useRouter();

const showPopup = ref(false);
const isCorrect = ref(false);
const currentItemIndex = ref(0);
const totalLevels = 4;
const locationId = 3;
const currentExplanation = ref("");

const getImageUrl = (name: string) => {
  return new URL(`../../assets/images/${name}`, import.meta.url).href;
};

const cardX = ref(0);
const isDragging = ref(false);
const startX = ref(0);
const cardRotation = ref(0);

const fallingEmails = ref<any[]>([]);
const catcherX = ref(50);
const gameActive = ref(false);
const catchCount = ref(0);
const missCount = ref(0);
let gameLoop: number;
let spawnTimer: any;

const foundErrors = ref<string[]>([]);
const magnifierPos = ref({ x: 0, y: 0 });

const currentTitles = computed(
    () => (props.levelData?.content as any[]) || []
);

const currentTitleItem = computed(
    () => currentTitles.value[currentItemIndex.value]
);

const getDetectorData = computed(() => {
  if (!props.levelData || props.levelData.taskType !== "IMAGE_DETECTOR") {
    return null;
  }
  const content = props.levelData.content as any;
  return Array.isArray(content) ? content[0] : content;
});

onMounted(async () => {
  await levelStore.fetchIntroNote(locationId);
  if (props.levelData?.taskType === "EMAIL_SORTING") {
    startEmailGame();
  }
});

onUnmounted(() => {
  stopEmailGame();
});

const startDrag = (e: MouseEvent | TouchEvent) => {
  isDragging.value = true;

  if ("touches" in e) {
    startX.value = e.touches[0]?.clientX || 0;
  } else {
    startX.value = e.clientX;
  }
};

const onDrag = (e: MouseEvent | TouchEvent) => {
  if (!isDragging.value) return;

  const currentX =
      "touches" in e
          ? e.touches[0]?.clientX ?? startX.value
          : e.clientX;

  const deltaX = currentX - startX.value;

  cardX.value = deltaX;
  cardRotation.value = deltaX * 0.1;
};

const endDrag = () => {
  if (!isDragging.value) return;

  isDragging.value = false;

  if (cardX.value > 150) {
    handleSwipe(false);
  } else if (cardX.value < -150) {
    handleSwipe(true);
  } else {
    cardX.value = 0;
    cardRotation.value = 0;
  }
};

const handleSwipe = (guessedTrue: boolean) => {
  if (!currentTitleItem.value) return;
  const actual = currentTitleItem.value.isCorrect;
  if (guessedTrue === actual) {
    if (currentItemIndex.value < currentTitles.value.length - 1) {
      currentItemIndex.value++;
      cardX.value = 0;
      cardRotation.value = 0;
    } else {
      triggerWin();
    }
  } else {
    triggerLoss(currentTitleItem.value.explanation);
  }
};

const startEmailGame = () => {
  stopEmailGame();
  gameActive.value = true;
  catchCount.value = 0;
  missCount.value = 0;
  fallingEmails.value = [];
  spawnTimer = setInterval(() => {
    if (!gameActive.value) return;
    const items = currentTitles.value;
    const template = items[Math.floor(Math.random() * items.length)];
    fallingEmails.value.push({
      ...template,
      id: Math.random(),
      x: Math.random() * 60 + 20,
      y: -20,
      speed: 0.3 + Math.random() * 0.4,
    });
  }, 1800);

  const update = () => {
    if (!gameActive.value) return;
    fallingEmails.value.forEach((email) => {
      email.y += email.speed;

      if (email.y > 70 && email.y < 85 && Math.abs(email.x - catcherX.value) < 15) {
        if (!email.isCorrect) {
          catchCount.value++;
          removeEmail(email.id);
          if (catchCount.value >= 10) triggerWin();
        } else {
          missCount.value++;
          removeEmail(email.id);
          if (missCount.value >= 3) {
            triggerLoss("Du kastet for mange viktige e-poster!");
          }
        }
      }
      if (email.y > 105) {
        if (!email.isCorrect) {
          missCount.value++;
          removeEmail(email.id);
          if (missCount.value >= 3) {
            triggerLoss("En farlig e-post snek seg inn i systemet!");
          }
        } else {
          removeEmail(email.id);
        }
      }
    });
    gameLoop = requestAnimationFrame(update);
  };
  update();
};

const stopEmailGame = () => {
  gameActive.value = false;
  clearInterval(spawnTimer);
  cancelAnimationFrame(gameLoop);
};

const removeEmail = (id: number) => {
  fallingEmails.value = fallingEmails.value.filter((e) => e.id !== id);
};

const handleDetectorClick = (e: PointerEvent) => {
  const data = getDetectorData.value;
  if (!data?.errors) return;
  const target = e.currentTarget as HTMLElement;
  const rect = target.getBoundingClientRect();
  const pointerX = e.clientX - rect.left;
  const pointerY = e.clientY - rect.top;
  const imageRatio = 16 / 9;
  const boxRatio = rect.width / rect.height;
  let renderWidth = rect.width, renderHeight = rect.height, offsetX = 0, offsetY = 0;

  if (boxRatio > imageRatio) {
    renderWidth = rect.height * imageRatio;
    offsetX = (rect.width - renderWidth) / 2;
  } else {
    renderHeight = rect.width / imageRatio;
    offsetY = (rect.height - renderHeight) / 2;
  }

  const x = ((pointerX - offsetX) / renderWidth) * 100;
  const y = ((pointerY - offsetY) / renderHeight) * 100;
  const found = data.errors.find((err: any) => Math.abs(err.x - x) < 8 && Math.abs(err.y - y) < 8);

  if (found && !foundErrors.value.includes(found.id)) {
    foundErrors.value.push(found.id);
    if (foundErrors.value.length === (data.errors.length-2)) triggerWin();
  }
};

const handleMouseMove = (e: PointerEvent) => {
  magnifierPos.value = { x: e.clientX, y: e.clientY };
};

const triggerWin = () => {
  stopEmailGame();
  isCorrect.value = true;
  showPopup.value = true;
};

const triggerLoss = (text: string) => {
  stopEmailGame();
  currentExplanation.value = text;
  isCorrect.value = false;
  showPopup.value = true;
};

const handlePrimaryAction = async () => {
  showPopup.value = false;
  if (isCorrect.value) {
    currentItemIndex.value = 0;
    foundErrors.value = [];
    emit("completed");
  } else {
    currentItemIndex.value = 0;
    foundErrors.value = [];
    if (props.levelData?.taskType === "EMAIL_SORTING") startEmailGame();
  }
};
const goToMap = () => {
  router.replace("/pupil/game-map");
};
</script>

<template>
  <section
      class="datacenter-page"
      @mousemove="onDrag"
      @mouseup="endDrag"
      @touchmove="onDrag"
      @touchend="endDrag"
  >
    <div class="page-container">
      <GameHeader
          title="Datasenteret"
          :level="currentLevelNumber"
          :totalLevels="totalLevels"
          color="#8166E0"
          :desc="props.levelData?.description || ''"
      />

      <div class="game-field">
        <template v-if="props.levelData?.taskType === 'NEWS_SORTING'">
          <div class="drop-zone archive" :class="{ highlight: cardX < -100 }">
            <img :src="getImageUrl('folder.svg')" class="zone-img" />
            <span>BEHOLD</span>
          </div>
          <div class="card-area">
            <div
                v-if="currentTitleItem && !showPopup"
                class="news-card"
                :style="{ transform: `translateX(${cardX}px) rotate(${cardRotation}deg)` }"
                :class="{ 'no-transition': isDragging }"
                @mousedown="startDrag"
                @touchstart="startDrag"
            >
              <div class="card-header">NYHET</div>
              <p class="news-title">{{ currentTitleItem.title }}</p>
              <div class="drag-hint">← Dra for å vurdere →</div>
            </div>
          </div>
          <div class="drop-zone shredder" :class="{ highlight: cardX > 100 }">
            <img :src="getImageUrl('trash.svg')" class="zone-img" />
            <span>KAST</span>
          </div>
        </template>

        <template v-else-if="props.levelData?.taskType === 'EMAIL_SORTING'">
          <div class="email-stage">

            <div class="game-ui">
              <div class="catch-counter">Fanget: {{ catchCount }}</div>
              <div class="miss-lives">
                <span v-for="n in 3" :key="n" :class="{ 'active-x': n <= missCount }">
                  {{ n <= missCount ? 'X' : 'O' }}
                </span>
              </div>
            </div>

            <div v-for="email in fallingEmails" :key="email.id" class="falling-item" :style="{ left: email.x + '%', top: email.y + '%' }">
              <div class="email-bubble">📧 {{ email.title }}</div>
            </div>
            <div class="slider-track">
              <input type="range" v-model="catcherX" min="10" max="90" class="game-slider" />
            </div>
          </div>
        </template>

        <template v-else-if="props.levelData?.taskType === 'IMAGE_DETECTOR'">
          <div class="detector-stage">
            <div class="image-box" @pointerdown="handleDetectorClick" @pointermove="handleMouseMove">
              <img v-if="getDetectorData" :src="getImageUrl(getDetectorData.mainImage)" class="detective-img" />
              <div v-for="errId in foundErrors" :key="errId" class="success-marker" :style="{ left: getDetectorData.errors.find((i:any)=>i.id===errId).x + '%', top: getDetectorData.errors.find((i:any)=>i.id===errId).y + '%' }">🔍</div>
              <div class="flashlight" :style="{ left: magnifierPos.x + 'px', top: magnifierPos.y + 'px' }"></div>
            </div>
            <div class="progress-counter" v-if="getDetectorData">Bevis funnet: {{ foundErrors.length }} / {{ getDetectorData.errors.length }}</div>
          </div>
        </template>
      </div>
    </div>

    <TaskResultPopup
        :visible="showPopup"
        :is-correct="isCorrect"
        :title="isCorrect ? 'Du stoppet Datatyven!' : 'Sikkerhetsbrudd!'"
        :subtitle="isCorrect ? 'Du har stålkontroll på informasjonen.' : 'Datatyven lurte deg denne gangen.'"
        :tip-text="!isCorrect ? currentExplanation : ''"
        :primary-button-text="isCorrect ? (currentLevelNumber < totalLevels ? 'Neste nivå' : 'Fullfør') : 'Prøv på nytt'"
        @primary="handlePrimaryAction"
        @secondary="goToMap"
    />
  </section>
</template>

<style scoped>
.datacenter-page {
  width: 100%;
  height: calc(100vh - 120px);
  overflow: hidden;
  touch-action: none;
  display: flex;
  justify-content: center;
}
.page-container {
   width: 100%;
   max-width: 1200px;
   height: 100%;
   display: flex;
   flex-direction: column;
 }

.game-field {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px 40px;
  position: relative;
  overflow: hidden;
}

.news-card {
  width: 25vw;
  background: white;
  color: #333;
  padding: 40px;
  border-radius: 5px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.5);
  cursor: grab;
  text-align: center;
  font-family: 'Georgia', serif;
  font-weight: bold;
}

.drop-zone {
  width: 200px;
  height: 200px;
  border: 3px dashed rgba(255, 255, 255, 0.3);
  border-radius: 20px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: white;
  font-weight: bold;
}

.zone-img {
  width: 100px;
  margin-bottom: 10px;
}
.drop-zone.highlight {
  border-style: solid;
  transition: all 0.2s ease;
  transform: scale(1.05);
}

.drop-zone.archive.highlight {
  background-color: rgba(74, 222, 128, 0.8);
  border-color: #22c55e;
  color: #052e16;
}

.drop-zone.shredder.highlight {
  background-color: rgba(255, 77, 77, 0.8);
  border-color: #ef4444;
  color: #450a0a;
}

.email-stage {
  position: relative;
  width: 100%;
  height: 100%;
  overflow: hidden;
  background: rgb(143, 134, 175);
  border-radius: 30px;
  margin-bottom: 10px;
}
.game-ui {
  position: absolute;
  top: 20px;
  left: 20px;
  right: 20px;
  display: flex;
  justify-content: space-between;
  z-index: 20;
  pointer-events: none;
}

.catch-counter {
  background: #8166E0;
  color: white;
  padding: 5px 15px;
  border-radius: 10px;
  font-weight: bold;
}

.miss-lives {
  display: flex;
  gap: 10px;
  font-size: 1.5rem;
  font-weight: 900;
  color: rgba(255, 255, 255, 0.3);
}

.active-x {
  color: #ff4d4d;
  text-shadow: 0 0 10px rgba(255, 77, 77, 0.8);
  animation: shake 0.2s ease-in-out;
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-5px); }
  75% { transform: translateX(5px); }
}
.falling-item {
  position: absolute;
  width: 250px;
  transform: translateX(-50%);
  z-index: 5;
  pointer-events: none;
}

.email-bubble {
  background: white;
  color: #301f53;
  padding: 20px 25px;
  font-size: 1.2rem;
  font-weight: 600;
  border: 3px solid #8166E0;
}

.slider-track {
  position: absolute;
  bottom: 30px;
  left: 10%;
  width: 80%;
  height: 50px;
  display: flex;
  align-items: center;
}

.game-slider {
  width: 100%;
  -webkit-appearance: none;
  background: rgba(255, 255, 255, 0.2);
  height: 12px;
  border-radius: 8px;
}

.game-slider::-webkit-slider-thumb {
  -webkit-appearance: none;
  width: 80px;
  height: 80px;
  background: url('@/assets/images/trash.svg') no-repeat center;
  background-size: contain;
  cursor: grab;
  border: none;
}

.game-slider::-moz-range-thumb {
  width: 80px;
  height: 80px;
  background: url('@/assets/images/trash.svg') no-repeat center;
  background-size: contain;
  cursor: grab;
  border: none;
}

.detector-stage {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: none;
}

.image-box {
  position: relative;
  height: 80vh;
  width: auto;
  aspect-ratio: 16 / 9;
  border: 5px solid #8166E0;
  overflow: hidden;
  background: #000;
  margin: 0 auto;
}

.detective-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  opacity: 0.35;
  filter: brightness(0.6);
  display: block;
}

.flashlight {
  position: fixed;
  width: 9vw;
  height: 9vw;
  border-radius: 50%;
  pointer-events: none;
  transform: translate(-50%, -50%);
  box-shadow: 0 0 0 9999px rgba(37, 35, 35, 0.88);
  border: 2px solid rgba(255, 255, 255, 0.4);
  z-index: 100;
  backdrop-filter: brightness(2.8);
}

.success-marker {
  position: absolute;
  transform: translate(-50%, -50%);
  font-size: 3rem;
  z-index: 5;
  animation: pulse 1s infinite;
}

.progress-counter {
  margin-top: 10px;
  background: #8166E0;
  color: white;
  padding: 10px 30px;
  margin-bottom: 30px;
  border-radius: 20px;
  font-weight: 800;
  font-size: 1.2rem;
}

@keyframes pulse {
  0% { transform: scale(1); }
  50% { transform: scale(1.15); }
  100% { transform: scale(1); }
}
</style>