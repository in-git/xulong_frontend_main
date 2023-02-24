<template>
  <div class="login-page" v-draggable="true">
    <div class="w-100 h-100 flex flex-col">
      <h2 data-drag class="flex justify-between px-4 align-center">
        <div>登陆</div>
        <x-icon name="x-lg" class="cursor-pointer"></x-icon>
      </h2>
      <div class="login-content"></div>
    </div>
  </div>
</template>

<script setup lang="ts"></script>

<style lang="scss" scoped>
.login-page {
  position: fixed;
  width: 300px;
  height: 500px;
  border: 1px solid #eee;
  overflow: hidden;
  border-radius: $radius-small;
  line-height: 42px;
  left: 50%;
  top: 50%;
  z-index: 52;
  transform: translate(-50%, -50%);
  h2 {
    background-color: $dark;
    color: white;
    border-bottom: 1px solid #000;
  }
  .login-content {
    flex: 1;
    background-color: white;
  }
}
</style>
