<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()
</script>
<template>
    <div class="wrapper">
        <div class="header">
           <button @click="router.go(-1)">Tilbake</button> 
        </div>
        <div class="content">
            <button @click="router.push('/pupilAvatar')">Garderoben</button>
        </div>
    </div>
</template>
<style scoped></style>