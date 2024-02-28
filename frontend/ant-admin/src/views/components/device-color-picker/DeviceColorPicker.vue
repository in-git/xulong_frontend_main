<template>
  <div class="color-picker">
    <a-flex :gap="12">
      <template v-for="(item, key) in colorList" :key="key">
        <input
          type="radio"
          @change="change(item.key)"
          hidden
          :name="item.key"
          v-model="current"
          :id="item.key"
        />
        <label class="color-item" :for="item.key" :class="{ active: item.key === current }">
          <div>
            <img :src="item.image" class="w-100 h-100" />
          </div>
          <div class="text-12 text-nowrap desc">
            {{ item.desc }}
          </div>
        </label>
      </template>
    </a-flex>
  </div>
</template>

<script setup lang="ts">
import bw from '../assets/bw.png';
import bwr from '../assets/bwr.png';
import bwy from '../assets/bwy.png';

const current = ref('0');

const emit = defineEmits(['update:modelValue']);
const props = defineProps<{
  modelValue: 'bwr' | 'bw' | 'bwy' | string;
}>();
const change = (item: string) => {
  current.value = item;
  emit('update:modelValue', item);
};
const colorList = [
  {
    value: 'bw',
    image: bw,
    desc: 'Black white ',
    key: '0',
  },
  {
    value: 'bwr',
    image: bwr,
    desc: 'Black white red',
    key: '1',
  },

  {
    value: 'bwy',
    image: bwy,
    desc: 'Black white yellow',
    key: '2',
  },
];

watch(
  props,
  () => {
    current.value = props.modelValue;
  },
  {
    deep: true,
    immediate: true,
  },
);
</script>

<style lang="scss" scoped>
@import './style';
</style>
