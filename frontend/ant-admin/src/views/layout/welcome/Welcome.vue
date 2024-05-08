<template>
  <div class="welcome text-center">
    <div>
      <img :src="logoPng" width="420" />
    </div>
    <h1 class="text-32">Welcome to ESL System</h1>
    <div class="text-999 mt-32">Some description from our System</div>
  </div>
</template>

<script setup lang="ts">
import logoPng from '@/assets/logo.png';
</script>

<style lang="scss" scoped>
.welcome {
  display: flex;
  flex-direction: column;
  justify-content: center;
  text-align: center;
  height: 80%;
}
</style>
