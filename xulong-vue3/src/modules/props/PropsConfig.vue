<template>
  <div class="px-4">
    <x-collapse title="基本配置" expand>
      <PositionInfo />
    </x-collapse>
  </div>
</template>

<script setup lang="ts">
import PositionInfo from "./sub-components/PositionInfo.vue";
</script>

<style lang="scss" scoped></style>
