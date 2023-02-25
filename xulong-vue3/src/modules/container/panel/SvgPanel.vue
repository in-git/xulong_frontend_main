

<template>
  <div class="svg-panel" v-draggable="true">
    <x-drag title="SVG 图形" @onClose="onClose">
        Lorem ipsum dolor sit amet consectetur adipisicing elit. Eligendi perfere
        ndis eum illum ducimus provident fugiat,\
        quo praesentium voluptates laborum cupidita
        te rem odit fuga optio laboriosam necessitat
        ibus, architecto veniam quibusdam sed!
      </x-drag>
  </div>
</template>

<script setup lang="ts">
import { closeComponent } from "./bus";
function onClose(){
    closeComponent()
}
</script>

<style lang="scss" scoped>
.svg-panel {
  position: absolute;
  width: 400px;
  height: 240px;
  background-color: white;
  top: -252px;
  left: 50%;
  transform: translateX(-50%);
  border-radius: $radius-small;
  z-index: 50;
}
</style>