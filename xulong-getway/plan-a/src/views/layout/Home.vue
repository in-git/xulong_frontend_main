<template>
  <div class="home flex flex-s">
    <div class="inner flex flex-s w-100">
      <div class="w-60">
        <PageHeader />
        <LoginVue v-if="page === 'login'" />
        <Manager v-if="page === 'manager'" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import PageHeader from "./PageHeader.vue";
import LoginVue from "./Login.vue";
import Manager from "./Manager.vue";

import { page } from "./bus";
</script>

<style lang="scss" scoped>
.home {
  width: 100vw;
  height: 100vh;
  background: linear-gradient(
    107.34deg,
    rgba(235, 0, 255, 0.03) 0.31%,
    rgba(0, 240, 255, 0.12) 100%
  );
  .inner {
    background: #ffffff;
    border: 5px solid #c2ebff;
    border-radius: 20px;
    width: 800px;
    height: 600px;
  }
}
</style>
