<template>
  <a-card class="w-[300px]" :body-style="{ padding: '1rem' }">
    <a-form :model="currentTheme" layout="vertical" class="flex flex-col gap-4" @finish="submit">
      <CanvasConfig />
      <Layer />
      <a-button type="primary" html-type="submit">保存</a-button>
    </a-form>
  </a-card>
</template>

<script setup lang="ts">
import Layer from './Layer.vue';
import CanvasConfig from './CanvasConfig.vue';
import { currentTheme } from '../data/data';
import { createTheme, updateTheme } from '@/api/modules/lcd/theme';
import { notify } from '@/utils/common/common';
import type { IResponse } from '@/api/config/types';

const emit = defineEmits(['update']);
const submit = async () => {
  let result: IResponse | undefined;
  if (!currentTheme.value.themeId) {
    const { data } = await createTheme(currentTheme.value);
    result = data;
  } else {
    const { data } = await updateTheme(currentTheme.value);
    result = data;
  }
  notify(result);
  emit('update', result);
};
</script>

<style lang="scss" scoped></style>
