<template>
  <div style="width: 140px" class="flex gc-4">
    <div v-for="(item, key) in colorList" :key="key" @click="selectItem(item)">
      <div :class="['color-' + item.value]" class="color-item flex flex-s">
        <IconCheck v-if="currentValue === item.value" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { colorList } from '@/data/system/selection';
  import { ref, watch } from 'vue';

  const emits = defineEmits(['update:modelValue', 'change']);
  const props = defineProps<{
    modelValue: string;
  }>();
  const currentValue = ref();
  watch(
    props,
    () => {
      currentValue.value = props.modelValue;
    },
    {
      deep: true,
      immediate: true,
    }
  );
  const selectItem = (item: any) => {
    currentValue.value = item.value;
    emits('change', item.value);
    emits('update:modelValue', item.value);
  };
</script>

<style lang="scss" scoped>
  .color-item {
    width: 20px;
    height: 20px;
    cursor: pointer;
    border-radius: 4px;
  }
  .color-red {
    background-color: red;
    color: white;
  }
  .color-black {
    background-color: black;
    color: white;
  }
  .color-transparent {
    background-color: transparent;
    border: 1px solid black;
    background-position: 0px 0px, 10px 10px;
    // 控制马赛克格子大小
    background-size: 4px 4px;
    background-image: linear-gradient(
        45deg,
        #eee 25%,
        transparent 25%,
        transparent 75%,
        #eee 75%,
        #333 100%
      ),
      linear-gradient(
        45deg,
        #eee 25%,
        white 25%,
        white 75%,
        #eee 75%,
        #333 100%
      );
  }
  .color-white {
    background-color: white;
    border: 1px solid black;
  }
</style>
