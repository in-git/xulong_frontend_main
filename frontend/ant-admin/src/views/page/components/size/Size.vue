<template>
  <div>
    <a-card>
      <div>
        <a-flex :gap="12" align="center">
          <div>{{ title }}</div>
          <div class="text-999 text-12">
            <InfoCircleFilled />
            Please click text to change value
          </div>
        </a-flex>
        <div class="px-24 mt-24">
          <a-slider
            tooltipPlacement="bottom"
            v-model:value="size"
            :min="0"
            :max="2"
            :marks="sizeOptions"
            dots
            :tipFormatter="tipFormatter"
            @afterChange="change"
          />
        </div>
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
const props = defineProps<{
  title: string;
  modelValue: 'small' | 'middle' | 'large' | undefined;
}>();
const size = ref(0);
const emit = defineEmits(['change']);
const sizeOptions = ['small', 'middle', 'large'];
const tipFormatter = (value?: number) => {
  return sizeOptions[value || 0];
};

const change = (value: [number, number] | number) => {
  if (typeof value === 'number') {
    emit('change', sizeOptions[value]);
  }
};

watch(
  props,
  () => {
    size.value = sizeOptions.indexOf(props.modelValue || 'small');
  },
  {
    deep: true,
    immediate: true,
  },
);
</script>

<style lang="scss" scoped></style>
