<template>
  <div class="w-[400px] h-[100%] overflow-y-auto">
    <div class="p-2">
      <a-tabs>
        <a-tab-pane key="theme" tab="选择主题">
          <ThemeSelector @select="selectTheme" />
        </a-tab-pane>
        <a-tab-pane key="product" tab="选择商品">
          <ProductSelector @select="selectProduct" />
        </a-tab-pane>
      </a-tabs>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { LcdTheme } from '@/api/modules/lcd/theme';
import { currentTheme } from '../data/data';
import type { Goods } from '@/api/modules/data/goods';

const current = ref();

const selectTheme = (item: LcdTheme) => {
  currentTheme.value = item;
};
const selectProduct = (item: Goods) => {};
</script>

<style lang="scss" scoped></style>
