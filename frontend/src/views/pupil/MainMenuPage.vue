<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import BasicIntro from '../common/BasicIntro.vue';

const router = useRouter()
const showIntro = ref(false)

const steps = [
  {compId: "#contentBodyId", characterPos: "", txt:"Dette er hovedkartet :) Trykk på skjermen for å fortsette"},
  { compId: "#btnProfile", characterPos: "down", txt: "Trykk her for å åpne din profil"},{ compId: "#btnMap", characterPos: "down", txt: "Dette er hovedkartet, hvor spillene befinner seg"},
  { compId: "#btnMedal", characterPos: "right", txt: "Dette er medaljene dine"},{ compId: "#btnTask", characterPos: "right", txt: "Dette er målet ditt"},
  { compId: "#btnHelp", characterPos: "right", txt: "Trykk på denne for å se meg igjen"},{ compId: "#btnNote", characterPos: "right", txt: "Dette er dine notater"},
  { compId: "#btnMystery", characterPos: "right", txt: "Denne funker ikke:("}, { compId: "#btnLeader", characterPos: "right", txt: "Her ser du hvilket klasserom som leder"},
]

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
        <button class="btnMenu" id="btnProfile" @click="router.push('/pupil/profile')">
          <div id="polaroid">
            <img class="btnPic" id="avatar" src="../../assets/images/avatar_icon.png" />
            <img class="btnPic" src="../../assets/images/polaroid.svg" />
            <span class="btnTxt">Min Profil</span>
          </div>
        </button>

        <button class="btnMenu" id="btnMedal" @click="router.push('/pupil/medal')">
          <img class="btnPic" src="../../assets/images/medalje.svg" />
          <span class="btnTxt">Medaljer</span>
        </button>

        <button class="btnMenu" id="btnTask" @click="router.push('/pupil/instruction')">
          <img class="btnPic" src="../../assets/images/postit.svg" />
          <span class="btnTxt">Ditt oppdarg</span>
        </button>
      </div>

      <div class="contentBody" id="contentBodyId">
        <button class="btnMenu" id="btnMap" @click="router.push('/pupil/game-map')">
          <img class="btnPic" id="picMap" src="../../assets/images/map.svg" />
          <span class="btnTxt">Spillmeny</span>
        </button>

        <button class="btnMenu" id="btnHelp" @click="showIntro = true">
          <img class="btnPic" src="../../assets/images/help_me.svg" />
          <span class="btnTxt">Hjelp</span>
        </button>
      </div>

      <div class="contentFooter">
        <button class="btnMenu" id="btnLeader" @click="router.push('/pupil/leaderboard')">
          <img class="btnPic" src="../../assets/images/star.svg" />
          <span class="btnTxt">Ledertavle</span>
        </button>

        <button class="btnMenu" id="btnMystery" @click="router.push('/pupil/mystery')">
          <img class="btnPic" src="../../assets/images/mystery.svg" />
          <span class="btnTxt">Ukens mysterium</span>
        </button>

        <button class="btnMenu" id="btnNote" @click="router.push('/pupil/note')">
          <img class="btnPic" src="../../assets/images/notebook.svg" />
          <span class="btnTxt">Mine notater</span>
        </button>
      </div>
    </div>
  </div>
</template>
<style scoped>
/* |---PHONE (SIDE)---| */

@media (max-height: 500px) {
  .wrapper {
    height: 100vh;
    background-image: url('../../assets/images/cork_board_desk.svg') !important;
    background-repeat: repeat-y;
    background-size: contain;
    background-position: center;
  }
  .content {
    height: 100vh;
    row-gap: 0px !important;
  }
  .btnMenu {
    width: 50px !important;
    height: 50px !important;
    font-size: 10px;
    transform: scale(1.5);
  }
  .btnTxt {
    background-color: transparent !important;
  }
  #picMap {
    transform: scale(0.5) !important;
  }
  #polaroid .btnTxt {
    position: absolute;
    z-index: 3;
    left: 50%;
    bottom: 10px;
    transform: translateX(0%) !important;
    transform: translateY(-70%) !important;
  }
  #polaroid {
    margin-top: 150px;
  }
  #btnMystery {
    grid-column: 4 !important;
    margin-left: 50px !important;
  }
  #btnHelp {
    grid-column: 4 !important;
    margin-left: 50px !important;
  }
  .contentFooter {
    margin-bottom: 100px !important;
  }
  .contentBody {
    margin-top: 50px !important;
  }
  #btnMystery,
  #btnNote {
    margin-left: 80px !important;
  }
}

/* |---PHONE (UP)---| */

@media (max-width: 700px) {
  .wrapper {
    width: 100%;
    height: 100vh;
    overflow-y: auto;
    background-color: transparent !important;
    background-image: url('../../assets/images/cork_board_phone.svg') !important;
    background-repeat: repeat-y !important;
    background-size: contain !important;
    background-position-y: center top !important;
  }

  .content {
    margin-top: 50px;
    margin-right: 100px !important;
    display: flex !important;
    flex-direction: column;
    row-gap: 400px !important;
    padding: 20px 0;
    height: auto;
  }

  .contentHead,
  .contentBody,
  .contentFooter {
    display: flex !important;
    flex-direction: column;
    align-items: center;
    gap: 400px;
  }
  #btnMap {
    transform: scale(5) !important;
  }
  #btnMap:hover img {
    transform: scale(1) !important;
  }
  .btnMenu {
    width: 80px !important;
    height: 80px !important;
    font-size: 10px;
    transform: scale(4);
  }

  .btnPic {
    width: 100%;
    height: auto;
  }

  .btnTxt {
    background-color: transparent !important;
    font-size: 12px;
  }

  #picMap {
    width: 100% !important;
    height: auto !important;
    transform: none !important;
  }
  #polaroid .btnTxt {
    position: absolute;
    z-index: 3;
    left: 50%;
    bottom: 10px;
    transform: translateX(0%) !important;
    transform: translateY(-50%) !important;
  }
  #polaroid {
    margin-top: 150px;
  }
}

/* |---DESKTOP---| */

.wrapper {
  min-height: 100vh;
  background-image: url('../../assets/images/cork_board_desk.svg');
  background-repeat: no-repeat;
  background-size: cover;
  background-position: center;
}

.content {
  display: grid;
  grid-template-areas:
    'contentHead'
    'contentBody'
    'contentFooter';
  row-gap: 160px;
  margin-left: 100px;
}

.contentHead {
  grid-area: contentHead;
  display: grid;
  grid-template-columns: 1fr auto 1fr 1fr 1fr;
  margin-top: 50px;
}
#avatar {
  z-index: 1;
}
#polaroid {
  position: relative;
  width: 200px;
  height: 200px;
}
#polaroid img {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: auto;
}
#polaroid img:nth-child(2) {
  z-index: 2;
  transform: scale(1.5);
}
#polaroid .btnTxt {
  position: absolute;
  z-index: 3;
  left: 50%;
  bottom: 10px;
  transform: translateX(-50%);
  transform: translateY(85%);
}
#btnProfile {
  grid-column: 1;
  margin-top: 50px;
}
#btnMedal {
  grid-column: 4;
}
#btnTask {
  grid-column: 5;
}

.contentBody {
  grid-area: contentBody;
  display: grid;
  grid-template-columns: 1fr auto 1fr 1fr;
}
#btnHelp {
  grid-column: 4;
}
#btnMap {
  grid-column: 2;
  transform: scale(1.5);
}
#btnMap:hover img {
  transform: scale(1.01);
}
#btnMap img {
  width: 500px;
}

.contentFooter {
  grid-area: contentFooter;
  display: grid;
  grid-template-columns: 1fr auto 1fr 1fr 1fr;
}
#btnLeader {
  grid-column: 1;
}
#btnMystery {
  grid-column: 3;
}
#btnNote {
  grid-column: 5;
}

.btnMenu {
  display: flex;
  align-items: center;
  position: relative;
  background: transparent;
  width: 200px;
  height: 150px;
  justify-content: center;
  overflow: visible;
}
.btnMenu img {
  position: relative;
  width: 100%;
  height: auto;
  z-index: 2;
}

.btnTxt {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background-color: whitesmoke;
  border-radius: 10%;
  z-index: 3;
}
</style>
