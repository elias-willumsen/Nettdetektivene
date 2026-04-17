<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()
</script>
<template>
    <div class="wrapper">
        <div class="header">
        </div>
        <div class="content">
            <button @click="router.push('/pupilProfile')">Min Profil</button>
            <button @click="router.push('/pupilMedal')">Medaljer</button>
            <button @click="router.push('/pupilInstruction')">Ditt oppdarg</button>
            <button @click="router.push('/pupilHelp')">Hjelp</button>
            <button @click="router.push('/pupilNote')">Mine notater</button>
            <button @click="router.push('/pupilMystery')">Ukens mysterium</button>
            <button @click="router.push('/pupilLeaderboard')">Ledertavle</button>
            <button @click="router.push('/pupilGameMap')">Spillmeny</button>
        </div>
    </div>
</template>
<style scoped></style>