<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import BasicIntro from '../common/BasicIntro.vue'
import AvatarFigure from '@/components/avatar/AvatarFigure.vue'
import { avatarApi, type AvatarResponse } from '@/api/avatarService'
import { defaultColors } from '@/components/avatar/avatarFigureConfig'
import { useHelpStore } from '@/stores/helpStore'

const router = useRouter()
const helpStore = useHelpStore()

const showIntro = ref(false)
const menuAvatar = ref<AvatarResponse | null>(null)

const steps = [
  { compId: '#contentBodyId', characterPos: '', txt: 'Dette er hovedkartet :) Trykk på skjermen for å fortsette' },
  { compId: '#divProfile', characterPos: 'right', txt: 'Trykk her for å åpne din profil' },
  { compId: '#picMap', characterPos: 'down', txt: 'Dette er hovedkartet, hvor spillene befinner seg' },
  { compId: '#divMedal', characterPos: 'right', txt: 'Dette er medaljene dine' },
  { compId: '#divTask', characterPos: 'right', txt: 'Dette er målet ditt' },
  { compId: '#divHelp', characterPos: 'right', txt: 'Trykk på denne for å se meg igjen' },
  { compId: '#divNote', characterPos: 'right', txt: 'Dette er dine notater' },
  { compId: '#divMystery', characterPos: 'right', txt: 'Her finner du ukens mysterium' },
  { compId: '#divLeader', characterPos: 'right', txt: 'Her ser du hvilket klasserom som leder' },
]

const menuGender = computed(() => menuAvatar.value?.gender || 'Jente')
const menuAccessory = computed(() => menuAvatar.value?.equippedObjectKey || null)

const menuColors = computed(() => ({
  Hudfarge: menuAvatar.value?.skinColor || defaultColors.Hudfarge,
  Hår: menuAvatar.value?.hairColor || defaultColors.Hår,
  Øyne: menuAvatar.value?.eyeColor || defaultColors.Øyne,
  Klær: menuAvatar.value?.clothingColor || defaultColors.Klær,
}))

onMounted(() => {
  helpStore.clearHelpContent()
  void loadMenuAvatar()
})

async function loadMenuAvatar() {
  try {
    const response = await avatarApi.getMine()
    menuAvatar.value = response.data
  } catch {
    menuAvatar.value = null
  }
}
</script>
<template>
  <teleport to="body">
    <BasicIntro
    v-if="showIntro"
    :steps="steps"
    @close="showIntro = false"
    />
  </teleport>
  
  <div class="wrapper">
    <div class="content">
      <div class="contentHead">
        <div class="divMenu" id="divProfile">
          <div id="polaroid" @click="router.push('/pupil/profile')">
            <div class="menu-avatar-viewport">
              <div class="menu-avatar-shell">
                <AvatarFigure
                  :gender="menuGender"
                  :colors="menuColors"
                  :equipped-accessory-key="menuAccessory"
                />
              </div>
            </div>
            <img src="../../assets/images/polaroid.svg" />
            <span class="divTxt">Min Profil</span>
          </div>
        </div>

        <div class="divMenu" id="divMedal" >
          <img class="divPic" src="../../assets/images/medalje.svg" @click="router.push('/pupil/medal')"/>
          <span class="divTxt">Medaljer</span>
        </div>

        <div class="divMenu" id="divTask" >
          <img class="divPic" src="../../assets/images/postit.svg" @click="router.push('/pupil/instruction')"/>
          <span class="divTxt">Ditt oppdrag</span>
        </div>
      </div>

      <div class="contentBody" id="contentBodyId">
        <div class="divMenu" id="divMap" >
          <img class="divPic" id="picMap" src="../../assets/images/map.svg" @click="router.push('/pupil/game-map')"/>
          <span class="divTxt">Spillmeny</span>
        </div>

        <div class="divMenu" id="divHelp" >
          <img class="divPic" src="../../assets/images/help_me.svg" @click="showIntro = true"/>
          <span class="divTxt">Hjelp</span>
        </div>
      </div>

      <div class="contentFooter">
        <div class="divMenu" id="divLeader" >
          <img class="divPic" src="../../assets/images/star.svg" @click="router.push('/pupil/leaderboard')"/>
          <span class="divTxt">Ledertavle</span>
        </div>

        <div class="divMenu" id="divMystery">
          <img class="divPic" src="../../assets/images/mystery.svg" @click="router.push('/pupil/mystery')"/>
          <span class="divTxt">Ukens mysterium</span>
        </div>

        <div class="divMenu" id="divNote" >
          <img class="divPic" src="../../assets/images/notebook.svg" @click="router.push('/pupil/note')"/>
          <span class="divTxt">Mine notater</span>
        </div>
      </div>
    </div>
  </div>
</template>
<style scoped>
/* |---PHONE (UP)---| */

@media (max-width: 700px) {
  .wrapper {
    width: 100% !important;
    height: 100dvh !important;
    overflow-y: auto;

    background-color: transparent !important;
    background-image: url('../../assets/images/cork_board_phone.svg') !important;
    background-repeat: repeat-y !important;
    background-size: contain !important;

    padding-top: 10vh;
  }
  .content {
    display: flex !important;
    flex-direction: column !important;
  }

  .contentHead,
  .contentFooter,
  .contentBody {
    height: 100dvh !important;
    min-height: 100dvh !important;

    display: flex !important;
    flex-direction: column !important;
    justify-content: center;
    align-items: center;
  }
  
  .divPic {
    max-width: 200px !important;
    max-height: 200px !important;
  }
}

/* |---PHONE (UP)---| */

@media (max-height: 500px) {
  .wrapper {
    width: 100% !important;
    height: 100dvh !important;
    overflow-y: auto;

    background-color: transparent !important;
    background-image: url('../../assets/images/cork_board_phone.svg') !important;
    background-repeat: repeat-y !important;
    background-size: cover !important;
  }

  .content {
    .content {
    display: flex !important;
    flex-direction: column !important;
  }

  .contentHead,
  .contentFooter,
  .contentBody {
    height: 100dvh !important;
    min-height: 100dvh !important;

    display: flex !important;
    flex-direction: row !important;
    justify-content: center;
    align-items: center;
  }
  
  .divPic {
    max-width: 200px !important;
    max-height: 200px !important;
  }
  }

}

/* |---DESKTOP---| */

.wrapper {
  width: 100vw;
  height: 100dvh;

  background-image: url(../../assets/images/cork_board_desk.svg);
  background-size:cover;
}

.content {
  width: 100%;
  height: 100%;

  display: grid;
  grid-template-areas:
    "head"
    "body"
    "footer";
  grid-template-rows: 1fr 2fr 1fr;
}

.contentHead {
  grid-area: head;

  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  align-items: center; 
  justify-items: center;
}

.contentBody {
  grid-area: body;

  display: grid;
  grid-template-columns: 2fr 1fr;
  align-items: center; 
  justify-items: center;
}

.contentFooter {
  grid-area: footer;

  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  align-items: center; 
  justify-items: center;
}

.divMenu {
  position: relative;
  width: 100%;
  height: 100%;
}
.divMenu img {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);

  width: auto;
  height: 80%;
  max-width: 100%;
  max-height: 100%;

  object-fit: contain;
  z-index: 1;
  cursor: pointer;
}
.divMenu span {
  position: absolute;
  transform: none;
  top: 70%;
  left: 50%;
  transform: translateX(-50%);

  pointer-events: none;
  background-color: whitesmoke;
  border-radius: 20%;
  font-weight: bold;
  z-index: 2;
}

.divPic{
  transition: transform 0.2s ease;
}
.divPic:hover{
  transform: translate(-50%, -50%) scale(1.1);
}

#polaroid {
  position: relative;
  width: 80%;
  height: 80%;
  margin: auto;
  transition: transform 0.2s ease;
  cursor: pointer;
}
#polaroid:hover {
  transform: scale(1.1);
}
#polaroid img {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  z-index: 1;
}

.menu-avatar-viewport {
  position: absolute;
  top: 12%;
  left: 50%;
  width: 53%;
  height: 61%;
  overflow: hidden;
  transform: translateX(-50%);
  z-index: 0;
  pointer-events: none;
  display: flex;
  align-items: flex-start;
  justify-content: center;
}

.menu-avatar-shell {
  height: 168%;
  aspect-ratio: 501 / 800;
  flex-shrink: 0;
  transform: translateY(-4%);
}
</style>
