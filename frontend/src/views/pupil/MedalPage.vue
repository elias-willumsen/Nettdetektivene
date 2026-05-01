<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useHelpStore } from '@/stores/helpStore'

import boss from '../../assets/images/boss_laugh.svg'
import news from '../../assets/images/newspaper.svg'
import photo from '../../assets/images/photo.svg'
import mail from '../../assets/images/mail.svg'

const helpStore = useHelpStore()

interface medal {
  title : string
  context : string
  type: string
  picture : string
}

const data = ref<medal[]>([{
    title: "Nyhetskvartalet",
    context: "Avsløre falsk nyhet",
    type: "gold",
    picture: news
  },
  {
    title: "Fotografen",
    context: "Avslørye falske bilder",
    type: "lightgray",
    picture: photo
  },
  {
    title: "Postkontoret",
    context: "Avslørte flaske poster",
    type: "lightgray",
    picture: mail
  },
  {
    title: "Datasenteret",
    context: "Avslørte datatyven",
    type: "lightgray",
    picture: boss
  }
])
const numberOfMedals = ref(1)
const totalNumberOfMedals = data.value.length

onMounted(() => {
  helpStore.setHelpContent({
    title: 'Medaljer',
    text: 'Her vil du kunne se medaljer og merker du har samlet. Medaljene kan brukes til å vise hva du har fullført og mestret i spillet.',
    buttonColor: '#f4a62a',
    backgroundColor: '#fff8cf',
  })
})
</script>

<template>
  <div class="wrapper">
    <div class="leftSide">

    </div>
    <div class="middle" >
      <div class="cube" v-for="value in data" :key="value.title" :style="{ backgroundColor: value.type }">
        <p :style="{ fontWeight: 'bold'}">{{ value.title }}</p>
        <p>{{ value.context }}</p>
        <img :src="value.picture" />
      </div>
    </div>
    <div class="rightSide">
      <div class="rightSideContent">
        <p :style="{fontWeight: 'bold'}">{{ numberOfMedals }} av {{ totalNumberOfMedals }} <br> Medaljer</p>
        <img src="../../assets/images/medalje.svg"/>
      </div>
    </div>
  </div>

</template>

<style scoped>
@media (max-width: 800px) {
  .middle{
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

    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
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

  grid-template-columns: repeat(3,1fr);
  grid-template-rows: repeat(3,1fr);
  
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
  width: 100%;
  height: auto;
}
.rightSideContent p {
  position: absolute;
  z-index: 2;
}

.cube {
  background-color: lightgray;

  width: 80%;
  height: 80%;
  aspect-ratio: 1 / 1;
  border-radius: 20%;

  display: flex;
  justify-content: center;
  align-items: center;
  flex-direction: column;

  border-style: inset;
  border-color: goldenrod;
}
.cube img {
  width: 20%;
  aspect-ratio: 1/1;
}
.cube p {
  font-size: 100%;
}
</style>