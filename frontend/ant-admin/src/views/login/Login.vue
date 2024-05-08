<template>
  <div>
    <div class="background"></div>

    <div class="wrap">
      <div class="login-container flex justify-center">
        <Welcome></Welcome>
        <LoginForm></LoginForm>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import LoginForm from './form/LoginForm.vue';
import Welcome from './welcome/Welcome.vue';
</script>

<style lang="scss" scoped>
.background {
  width: 100%;
  height: 100vh;
  background-image: url('../../assets/background.webp');
  background-repeat: no-repeat;
  background-size: cover;
  filter: brightness(60%);
  position: absolute;
  z-index: 0;
}
.login-container {
  position: absolute;
  column-gap: 20px;
  position: relative;
  width: 80vw;
}
.wrap {
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  height: 100vh;
  padding: 0 10vw;
}
</style>
