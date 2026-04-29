<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()
</script>
<template>
  <div class="wrapper">
    <div class="content">
      <img id="note" src="../../assets/images/postit.svg" />
      <img id="pin" src="../../assets/images/pin.svg" />
      <p id="txt">
        Ditt oppdrag, detektiv<br /><br />
        Oppdraget ditt er å beskytte internett ved å bekjempe datatyven som prøver å lure deg<br />
        gjennom falske nyheter og bilder, stjeler passord og sender usanne ting på epost.<br />
        Du skal løse oppgaver, se etter spor og bruke hodet for å<br />
        løse saken og bekjempe datatyven!<br /><br />
        Lykke til, detektiv
      </p>
    </div>

    <button id="btn" @click="router.push('/pupil/menu')">Sett igang!</button>
  </div>
</template>
<style scoped>
@media (max-height: 500px) {
  .wrapper {
    display: grid !important;
    grid-template-columns: 1fr 1fr !important;
  }
  .content {
    grid-column: 1 !important;
    transform: scale(0.8) !important;
  }
  #btn {
    grid-column: 2 !important;
  }
}

.wrapper {
  width: 100%;
  height: 100vh;

  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;

  background-image: url('../../assets/images/cork_board_side.svg');
  background-repeat: no-repeat;
  background-position: center;
  background-size: auto;
}
#btn {
  display: flex;
  align-items: flex-end;
}
.content {
  position: relative;
  display: inline-block;
}
#pin {
  position: absolute;
  top: 0;
  right: 0;

  width: 70px;
  transform: translate(30%, -30%);
  z-index: 3;
}
#note {
  width: auto;
  height: auto;
  min-width: 200px;
  min-height: 200px;
}
#txt {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);

  width: 80%;
  height: 100%;

  text-align: center;
  line-height: 1.4;
  z-index: 2;
}
</style>
