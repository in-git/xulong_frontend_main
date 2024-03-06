<template>
  <div class="layer">
    <a-empty v-if="currentStage.components && currentStage.components.length === 0"></a-empty>
    <ul v-else ref="layerRef">
      <li v-for="item in currentStage.components">
        {{ item.type }}
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { useSortable } from '@vueuse/integrations/useSortable';
import { currentStage } from '../../data/components';

const layerRef = ref();

onMounted(() => {
  nextTick(() => {
    if (currentStage.value.components) {
      useSortable(layerRef, currentStage.value.components, { animation: 200 });
    }
  });
});
</script>

<style lang="scss" scoped>
.layer {
  li {
    line-height: 28px;
    padding: 0 12px;
    cursor: pointer;
    &:hover {
      background: #f5f2f3;
    }
  }
}
</style>
