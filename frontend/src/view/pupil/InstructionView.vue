<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()
</script>
<template>
    <div class="wrapper">
        <div class="header">
            <button @click="router.push('/pupilMenu')">Sett igang!</button>
        </div>
    </div>
</template>
<style scoped></style>