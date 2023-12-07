<template>
  <div class="split">
    <ul class="flex gc-4">
      <li
        v-for="(item, key) in stageConfig.subs"
        :key="key"
        class="flex-s flex"
        :class="{ active: item.alias === currentStage.alias }"
        @click="selectItem(item)"
      >
        {{ item.alias }}
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
  import { currentStage, stageConfig, updateStage } from '@/data/bus/stage';
  import { IStage } from '@/interface/shape/IStage';

  const selectItem = (item: IStage) => {
    currentStage.value.subs = [];
    currentStage.value = item;
    updateStage.value += 1;
  };
</script>

<style lang="scss" scoped>
  .split {
    position: absolute;
    left: 0;
    top: 0;
    z-index: 100;

    ul {
      padding: 8px;

      li {
        width: 64px;
        height: 64px;
        border-radius: 4px;
        background-color: #eee;
        cursor: pointer;
      }

      .active {
        border: 1px solid var(--primary);
      }
    }
  }
</style>
