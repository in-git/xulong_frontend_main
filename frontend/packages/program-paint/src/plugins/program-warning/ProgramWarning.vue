<template>
  <x-drag  class="program-warning" v-if="programWarning.show">

  </x-drag>
</template>

<script setup lang="ts">
import { programWarning } from ".";
</script>

<style lang="scss" scoped>
.program-warning{
    background-color: gray;
    width: 400px;
    height: 200px;
}
</style>
