<template>
  <div class="command flex flex-col" v-if="commandConfig.show" v-draggable="true">
    <div class="cmd-header flex justify-between px-2 align-center" data-drag>
      <div><x-icon name="command"></x-icon> <span>管理员</span></div>
      <x-icon name="x-lg" pointer bg></x-icon>
    </div>
    <div class="cmd-content flex-1">
      {{ commandConfig.content }}
    </div>
  </div>
</template>

<script setup lang="ts">
import { commandConfig } from ".";
</script>

<style lang="scss" scoped>
.command {
  position: fixed;
  width: 600px;
  height: 300px;
  left: 0;
  bottom: 0;
  .cmd-header {
    background-color: white;
    border: 1px solid #000;
    border-bottom: none;
    height: 32px;
  }
  .cmd-content {
    background-color: black;
    color: white;
    white-space: pre-wrap;
  }
}
</style>
