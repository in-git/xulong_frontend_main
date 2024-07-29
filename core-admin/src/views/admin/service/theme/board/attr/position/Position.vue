<template>
  <div class="position">
    <a-card title="基本属性">
      <div v-if="currentComponent">
        <div class="flex g-4">
          <a-input-number v-model="currentComponent.x">
            <template #prepend> X</template>
          </a-input-number>
          <a-input-number v-model="currentComponent.y">
            <template #prepend> Y</template>
          </a-input-number>
        </div>
        <div class="flex g-4 mt-4">
          <a-input-number v-model="currentComponent.w">
            <template #prepend>W</template>
          </a-input-number>
          <a-input-number v-model="currentComponent.h">
            <template #prepend> H</template>
          </a-input-number>
        </div>
      </div>
      <div v-else>
        <a-empty />
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { currentComponent } from "../../data/data";
</script>

<style lang="scss" scoped></style>
