<template>
  <div class="flex gap-4">
    <a-button-group>
      <a-button @click="batchDisplay('1')">批量显示</a-button>
      <a-button @click="batchDisplay('0')">批量隐藏</a-button>
    </a-button-group>
    <a-button @click="group">自动分组</a-button>
  </div>
</template>

<script setup lang="ts">
import { deviceConfig, automaticGrouping } from '@/api/modules/lcd/lcd-device';
import { table } from '../data/data';
import { list } from '../data/curd';
import { notify } from '@/utils/common/common';

const batchDisplay = async (display: '1' | '0') => {
  const { data } = await deviceConfig({
    display,
    mediaIds: table.value.keys,
  });
  notify(data);
  list();
};

const group = async () => {
  const { data } = await automaticGrouping();
  notify(data);
  list();
};
</script>

<style lang="scss" scoped></style>
