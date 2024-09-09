<template>
  <div class="p-2 text-center border m-2 flex flex-col" @dblclick="selectItem">
    <div class="flex-1">
      <XImage v-if="item.type === '0'" :height="120" :src="item.uri"></XImage>
      <video
        v-else-if="item.type === '1'"
        :key="item.uri"
        controls
        style="height: 120px"
        :src="item.uri"
        controlslist="nodownload"
        :poster="item.cover"
      ></video>
    </div>
    <div class="filename text-center">{{ item.name }}</div>
  </div>
</template>

<script setup lang="ts">
import type { Library } from '@/api/modules/data/library';

const props = defineProps<{
  item: Library;
}>();

const emit = defineEmits(['onSelect']);
const selectItem = () => {
  emit('onSelect', props.item);
};
</script>

<style lang="scss" scoped>
.filename {
  white-space: nowrap;
  text-overflow: ellipsis;
  overflow: hidden;
}
.border {
  border-radius: var(--radius);
}
</style>
