<script setup lang="ts">
import { testApi, testApi2,  testApi3 } from './api/services';

testApi.test();
testApi2.test()
testApi3.test()
</script>

<template>
  <router-view />

</template>

<style scoped>
</style>
