<template>
  <div v-if="selectionConfig.show" ref="dom" class="selection" :style="style">
    <!-- 
     使用：
     在父元素添加 data-selection-area 属性
     在子元素添加 data-selection =${id}
  -->
    <!--  -->
  </div>
</template>

<script setup lang="ts">
import { intersect } from '@/utils/data/math';
import { computed, nextTick, onMounted, onUnmounted, ref, type CSSProperties } from 'vue';
import { selectedKey, selectionConfig } from './bus';

const dom = ref();
const clear = () => {
  selectionConfig.value.show = false;
  document.onmouseup = null;
  document.onmousemove = null;
  selectionConfig.value.width = 0;
  selectionConfig.value.height = 0;
};
onMounted(() => {
  document.onmousedown = event => {
    const startX = event.pageX;
    const startY = event.pageY;
    const targetDom = event.target as HTMLElement;

    if (!targetDom.hasAttribute('data-selection')) {
      selectedKey.value.clear();
    }
    if (!targetDom.hasAttribute('data-selection-area')) {
      return;
    }
    const onmousemove = (e: MouseEvent) => {
      const width = e.pageX - startX;
      const height = e.pageY - startY;
      const targets = document.querySelectorAll('[data-selection]');
      if (targets.length === 0) return;
      nextTick(() => {
        const domEl = dom.value as HTMLDivElement;

        if (!domEl) return;
        const r2 = domEl.getBoundingClientRect();
        Array.from(targets).forEach(element => {
          const r1 = element.getBoundingClientRect();
          const targetId = element.getAttribute('data-selection') || '';
          if (intersect(r1, r2)) {
            selectedKey.value.add(targetId);
          } else {
            selectedKey.value.delete(targetId);
          }
        });
      });
      selectionConfig.value.left = width < 0 ? startX + width : startX;
      selectionConfig.value.top = height < 0 ? startY + height : startY;
      selectionConfig.value.width = Math.abs(width);
      selectionConfig.value.height = Math.abs(height);
      selectionConfig.value.show = true;
    };

    const onmouseup = () => {
      document.removeEventListener('mousemove', onmousemove);
      document.removeEventListener('mouseup', onmouseup);
      selectionConfig.value.show = false;
    };
    document.addEventListener('mousemove', onmousemove);
    document.addEventListener('mouseup', onmouseup);
  };
});

onUnmounted(() => {
  clear();
});
const style = computed((): CSSProperties => {
  return {
    left: `${selectionConfig.value.left}px`,
    top: `${selectionConfig.value.top}px`,
    width: `${selectionConfig.value.width}px`,
    height: `${selectionConfig.value.height}px`,
  };
});
</script>

<style lang="scss" scoped>
.selection {
  position: fixed;
  z-index: 100;
  background-color: #81b3f565;
  border: 1px solid var(--blue);
}
</style>
