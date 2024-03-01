<template>
  <div class="icons-selector">
    <a-card title="Icon Selector" :body-style="{ height: '360px', overflow: 'auto' }">
      <ul>
        <li
          v-for="(item, key) in Object.values(Icons).slice(0, 120)"
          :key="key"
          class="flex flex-s"
          @click="selectIcon(item.name)"
          :class="{ active: currentIcon === item.name }"
          @dblclick="close(item.name)"
        >
          <component :is="item"></component>
        </li>
      </ul>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import * as Icons from '@ant-design/icons-vue';

const currentIcon = ref<string>('');
const emit = defineEmits(['update:modelValue', 'close']);
const props = defineProps<{
  modelValue: string;
}>();
const selectIcon = (icon: string) => {
  currentIcon.value = icon;
  emit('update:modelValue', currentIcon);
};
const close = (icon: string) => {
  currentIcon.value = icon;
  emit('update:modelValue', currentIcon);
  emit('close');
};

watch(
  props,
  () => {
    currentIcon.value = props.modelValue;
  },
  {
    deep: true,
  },
);
</script>

<style lang="scss" scoped>
.icons-selector {
  width: 500px;
  background: white;
  height: fit-content;
  overflow-y: auto;
  ul {
    display: grid;
    gap: 8px;
    justify-content: space-between;
    grid-template-columns: repeat(auto-fill, minmax(48px, 0.15fr));
    li {
      width: 48px;
      height: 48px;
      cursor: pointer;
      border-radius: var(--radius);
      background: #f5f2f3;
    }
    li.active {
      background: var(--primary);
      color: white;
    }
  }
}
</style>
