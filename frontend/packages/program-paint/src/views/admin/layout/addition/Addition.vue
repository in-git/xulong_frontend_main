<template>
  <div v-draggable="true" class="fixed addition flex flex-col gr-2  py-12">
    <AdditionHome />
  </div>
</template>

<script setup lang="ts">
import AdditionHome from "./AdditionHome.vue";
</script>

<style lang="scss" scoped>
.addition {
  background-color: #f7f7fa;
  z-index: 100;
  left: calc(50% - 400px);
  top: calc(50% - 250px);
  width: 800px;
  height: 500px;
  border-radius: 8px;
  border-radius: 4px;
  box-shadow: 0 0 25px #808080;
  padding:0 16px;
}
</style>
