<template>
  <div>
    <x-collapse expand title="基本配置"  class="px-4">
      <x-list-item>
        <x-complex-input
          title="宽"
          v-model:value="stageConfig.w"
          disabled
        ></x-complex-input>
        <x-complex-input
          title="高"
          v-model:value="stageConfig.h"
          disabled
        ></x-complex-input>
      </x-list-item>
    </x-collapse>
  </div>
</template>

<script lang="ts" setup>
import { stageConfig } from "@/store/stage";
import { ref } from "vue";
</script>

<style lang="scss" scoped></style>
