<script setup lang="ts"></script>
<template>
    <div class="wrapper" >
        <div class="content">
            <img src="../../assets/images/help_me.svg"/>
            <p class="txt">Mystisk</p>
        </div>
    </div>
</template>
<style scoped>
.wrapper {
    width: 100vw;
    height: 100dvh;
    background-color: rgb(19, 18, 18);

    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
}
.content {
    width: 100vw;
    height: 100dvh;
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;

    background: radial-gradient(
        ellipse at top,
        rgba(236, 236, 19, 0.932) 0%,
        rgba(221, 221, 6, 0.3) 40%,
        rgba(255,255,200,0) 70%
    );
    clip-path: polygon(50% 0%, 0% 100%, 100% 100%);
}
.content img {
    max-width: 50%;
    max-height: 50%;
}
.txt {font-weight: bold; font-size: 3rem;}
</style>
