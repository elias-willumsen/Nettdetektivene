<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()
</script>
<template>
    <div class="wrapper">
        <div class="header">
        </div>
        <div class="content">
            <button @click="router.push('/pupil/profile')">Min Profil</button>
            <button @click="router.push('/pupil/medal')">Medaljer</button>
            <button @click="router.push('/pupil/instruction')">Ditt oppdarg</button>
            <button @click="router.push('/pupil/help')">Hjelp</button>
            <button @click="router.push('/pupil/note')">Mine notater</button>
            <button @click="router.push('/pupil/mystery')">Ukens mysterium</button>
            <button @click="router.push('/pupil/leaderboard')">Ledertavle</button>
            <button @click="router.push('/pupil/game-map')">Spillmeny</button>
        </div>
    </div>
</template>
<style scoped></style>