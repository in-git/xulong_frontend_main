<template>
  <div class="split">
    <ul class="flex gc-4" :class="[`style-${stageConfig.split}`]">
      <li
        v-for="(item, key) in stageConfig.subs"
        :key="key"
        class="flex-s flex"
        :class="[{ active: item.alias === currentStage.alias }]"
        @click="selectItem(item)"
      >
        {{ t[aliasOptions[item.alias || 'a']] }}
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
  import { currentStage, stageConfig, updateStage } from '@/data/bus/stage';
  import { aliasOptions } from '@/data/system/selection';
  import translate from '@/hook/useTranslate';
  import { IStage } from '@/interface/shape/IStage';

  const t = translate('价签管理');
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
    $hh: 64px;

    ul {
      padding: 8px;
      display: grid;

      li {
        width: $hh;
        height: $hh;
        border-radius: 4px;
        background-color: #f8f8f8;
        cursor: pointer;
      }

      .active {
        border: 1px solid var(--primary);
      }
    }
    .style-1 {
      grid-template-columns: 1fr 1fr;
    }
  }
</style>
