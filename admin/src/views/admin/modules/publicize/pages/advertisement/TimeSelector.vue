<template>
  <a-card>
    <div class="flex flex-col w-full">
      <h1 class="text-[1.5rem] font-bold mb-4">配置时间段</h1>
      <div class="flex justify-between">
        <a-radio-group v-model:value="form.type" :options="planOptions" option-type="button" />
        <a-button type="primary" @click="create">
          创建
          <template #icon>
            <plus-outlined />
          </template>
        </a-button>
      </div>
      <a-card class="mt-4">
        <ul class="flex gap-4 flex-col">
          <li class="mb-4">
            <span class="text-gray-500 font-bold">时间段</span>
          </li>
          <template v-if="form.publishTime.length > 0">
            <li class="flex justify-between" v-for="item in form.publishTime" :key="item.id">
              <a-time-range-picker />
              <WeekSelector v-model:model-value="item.work"></WeekSelector>
              <a-button danger @click="remove(item.id)">删除</a-button>
            </li>
          </template>
          <a-empty v-else />
        </ul>
      </a-card>
    </div>
  </a-card>
</template>

<script setup lang="ts">
import { planOptions } from '@/data/system.options';
import { form } from '../../data/form';
import { nanoid } from 'nanoid';

const create = () => {
  form.value.publishTime.push({
    start: '',
    end: '',
    work: [],
    id: nanoid(),
  });
  console.log(form.value.publishTime);
};

const remove = (id: string) => {
  form.value.publishTime = form.value.publishTime.filter(e => e.id !== id);
  console.log(form.value.publishTime);
};
</script>

<style lang="scss" scoped></style>
