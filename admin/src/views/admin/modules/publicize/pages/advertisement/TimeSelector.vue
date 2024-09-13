<template>
  <a-card>
    <div class="flex flex-col w-full">
      <h1 class="text-[1.5rem] font-bold mb-4">配置时间段</h1>
      <div class="flex justify-between">
        <a-radio-group v-model:value="form.type" :options="planOptions" option-type="button" />
        <a-button type="primary">
          创建
          <template #icon>
            <plus-outlined />
          </template>
        </a-button>
      </div>
      <a-card class="mt-4">
        <ul>
          <li class="mb-4">
            <span class="text-gray-500 font-bold">时间段</span>
          </li>
          <li class="flex justify-between">
            <a-time-range-picker />
            <a-button danger>删除</a-button>
          </li>
        </ul>
      </a-card>
    </div>
  </a-card>
</template>

<script setup lang="ts">
import { planOptions } from '@/data/system.options';
import { form } from '../../data/form';
</script>

<style lang="scss" scoped></style>
