<script setup lang="ts">
import { ref, onMounted, computed, onUnmounted } from "vue";
import { useRouter } from "vue-router";
import { useLevelStore } from "@/stores/levelStore.ts";
import GameHeader from "@/components/game/GameHeader.vue";
import TaskResultPopup from "@/components/game/TaskResultPopup.vue";
import IntroPopup from "@/components/game/IntroNotePopup.vue";

// Vi tar imot data som props fra forelderen (DataCenterView)
const props = defineProps<{
  levelData: any;
  currentLevelNumber: number;
}>();

const emit = defineEmits(["completed"]);
const levelStore = useLevelStore();
const router = useRouter();

const showPopup = ref(false);
const showIntroPopup = ref(false);
const isCorrect = ref(false);
const currentItemIndex = ref(0);
const totalLevels = 4;
const locationId = 3;
const currentExplanation = ref("");

const getImageUrl = (name: string) => {
  return new URL(`../../assets/images/${name}`, import.meta.url).href;
};

// --- Swipe Logikk ---
const cardX = ref(0);
const isDragging = ref(false);
const startX = ref(0);
const cardRotation = ref(0);

// --- E-post spill Logikk ---
const fallingEmails = ref<any[]>([]);
const catcherX = ref(50);
const gameActive = ref(false);
const catchCount = ref(0);
let gameLoop: number;
let spawnTimer: any;

// --- Bilde Detektor Logikk ---
const foundErrors = ref<string[]>([]);
const magnifierPos = ref({ x: 0, y: 0 });

// Bruker props istedenfor store direkte for innholdet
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
  // Intro popup kan fortsatt styres herfra
  await levelStore.fetchIntroNote(locationId);
  if (levelStore.introNote) {
    showIntroPopup.value = true;
  }

  // Starter e-post spillet hvis det er riktig type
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
          if (catchCount.value >= 3) triggerWin();
        } else {
          triggerLoss("Oops! Du kastet en viktig e-post!");
        }
      }
      if (email.y > 105) {
        if (!email.isCorrect) triggerLoss("En farlig e-post slapp forbi deg!");
        else removeEmail(email.id);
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
    if (foundErrors.value.length === data.errors.length) triggerWin();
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
    // Vi nullstiller lokale verdier og gir beskjed til forelderen
    currentItemIndex.value = 0;
    foundErrors.value = [];
    emit("completed");
  } else {
    // Reset spillet hvis de svarte feil
    currentItemIndex.value = 0;
    foundErrors.value = [];
    if (props.levelData?.taskType === "EMAIL_SORTING") startEmailGame();
  }
};

const goToMap = () => {
  router.push("/pupil/temp-game-map");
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
            <span>EKTE</span>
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
            <span>FALSK</span>
          </div>
        </template>

        <template v-else-if="props.levelData?.taskType === 'EMAIL_SORTING'">
          <div class="email-stage">
            <div v-for="email in fallingEmails" :key="email.id" class="falling-item" :style="{ left: email.x + '%', top: email.y + '%' }">
              <div class="email-bubble">📧 {{ email.title }}</div>
            </div>
            <div class="catcher-container" :style="{ left: catcherX + '%' }">
              <div class="catcher-visual">
                <img :src="getImageUrl('trash.svg')" class="catcher-img" />
                <div class="catcher-label">SØPPEL</div>
              </div>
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
            <div class="progress-counter" v-if="getDetectorData">BEVIS FUNNET: {{ foundErrors.length }} / {{ getDetectorData.errors.length }}</div>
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
        :primary-button-text="isCorrect ? (currentLevelNumber < 4 ? 'Neste nivå' : 'Fullfør') : 'Prøv på nytt'"
        @primary="handlePrimaryAction"
        @secondary="goToMap"
    />

    <IntroPopup
        :visible="showIntroPopup"
        :title="levelStore.introNote?.title || ''"
        :text="levelStore.introNote?.text || ''"
        :img="levelStore.introNote?.img || ''"
        buttonColor="#000000"
        backgroundColor="red"
        textColor="#ffffff"
        @start="showIntroPopup = false"
    />
  </section>
</template>

<style scoped>
/* Beholder din eksisterende CSS her */
.datacenter-page { width: 100%; height: 100vh; background: #dcd9ea; overflow: hidden; touch-action: none; display: flex; justify-content: center; }
.page-container { width: 100%; max-width: 1200px; height: 100%; display: flex; flex-direction: column; }
.game-field { flex: 1; display: flex; align-items: center; justify-content: space-between; padding: 0 40px; position: relative; margin-top: 20px; margin-bottom: 120px; }
.news-card { width: 380px; background: white; color: #333; padding: 40px; border-radius: 15px; box-shadow: 0 20px 40px rgba(0,0,0,0.5); cursor: grab; text-align: center; }
.drop-zone { width: 160px; height: 160px; border: 3px dashed rgba(255,255,255,0.2); border-radius: 20px; display: flex; flex-direction: column; justify-content: center; align-items: center; color: white; font-weight: bold; }
.zone-img { width: 70px; margin-bottom: 10px; }
.email-stage { position: relative; width: 100%; height: 100%; overflow: hidden; background: rgba(0,0,0,0.3); border-radius: 30px; }
.falling-item { position: absolute; width: 300px; transform: translateX(-50%); z-index: 5; pointer-events: none; }
.email-bubble { background: white; color: #301f53; padding: 20px 25px; border-radius: 15px; font-size: 1.4rem; font-weight: 800; border: 3px solid #8166E0; }
.catcher-container { position: absolute; bottom: 100px; width: 120px; transform: translateX(-50%); z-index: 10; }
.catcher-img { width: 110px; }
.slider-track { position: absolute; bottom: 40px; left: 10%; width: 80%; height: 60px; display: flex; align-items: center; }
.game-slider { width: 100%; -webkit-appearance: none; background: rgba(255,255,255,0.2); height: 15px; border-radius: 10px; }
.game-slider::-webkit-slider-thumb { -webkit-appearance: none; width: 45px; height: 45px; background: #8166E0; border-radius: 50%; border: 4px solid white; cursor: pointer; }
.detector-stage { width: 100%; height: 100%; display: flex; flex-direction: column; align-items: center; cursor: none; }
.image-box { position: relative; width: 95%; max-width: 950px; aspect-ratio: 16 / 9; border: 5px solid #8166E0; border-radius: 20px; overflow: hidden; background: #000; }
.detective-img { width: 100%; height: 100%; object-fit: contain; opacity: 0.35; filter: brightness(0.6); }
.flashlight { position: fixed; width: 220px; height: 220px; border-radius: 50%; pointer-events: none; transform: translate(-50%, -50%); box-shadow: 0 0 0 9999px rgba(0, 0, 0, 0.88); border: 2px solid rgba(255, 255, 255, 0.4); z-index: 100; backdrop-filter: brightness(2.8); }
.success-marker { position: absolute; transform: translate(-50%, -50%); font-size: 3rem; z-index: 5; animation: pulse 1s infinite; }
.progress-counter { margin-top: 20px; background: #8166E0; color: white; padding: 10px 40px; border-radius: 30px; font-weight: 900; font-size: 1.6rem; }
@keyframes pulse { 0% { transform: scale(1); } 50% { transform: scale(1.15); } 100% { transform: scale(1); } }
</style>