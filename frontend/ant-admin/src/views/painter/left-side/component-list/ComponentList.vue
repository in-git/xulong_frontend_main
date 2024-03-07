<template>
  <div>
    <!-- static -->
    <a-card :bordered="false" title="Base Component">
      <ul class="component-list">
        <li v-for="item in componentList" :key="item.type" @click="createShape(item.type)">
          <img :src="item.image" width="24" alt="" />
          <div class="text-999 text-12">{{ item.label }}</div>
        </li>
      </ul>
    </a-card>
    <!--  -->
    <a-card class="mt-8" title="Dynamic list">
      <ul class="component-list">
        <li v-for="item in dynamicComponentList" :key="item.type" @click="createShape(item.type)">
          <img :src="item.image" width="24" alt="" />
          <div class="text-999 text-12">{{ item.label }}</div>
        </li>
      </ul>
    </a-card>
    <!--  -->
    <a-card
      class="mt-8"
      title="Dynamic text"
      :body-style="{ maxHeight: '516px', overflow: 'auto' }"
    >
      <ul class="component-list dynamic-list">
        <li
          v-for="item in fieldList"
          :key="item.fieldId"
          @click="createDynamicText(item.fieldName)"
        >
          <img :src="textPng" width="24" />
          <div class="text-10 text-999 text-nowrap">
            {{ item.fieldName }}
          </div>
        </li>
      </ul>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { expandFields } from '@/api/modules/data/field/field';
import type { ExpandField } from '@/api/modules/data/field/types';
import textPng from '../../assets/text.png';
import { componentList, createDynamicText, createShape, dynamicComponentList } from '../data';

const fieldList = ref<ExpandField[]>([]);
onMounted(async () => {
  const { data } = await expandFields(true);
  fieldList.value = data.data || [];
});
</script>

<style lang="scss" scoped>
.component-list {
  display: grid;
  gap: 8px;
  grid-template-columns: repeat(auto-fit, minmax(48px, 0.33fr));
  li {
    width: 100%;
    text-align: center;
    background: #f7f7f7;
    min-height: 36px;
    padding: 4px 0;
    border-radius: var(--radius);
    cursor: pointer;
    &:hover {
      background: #e5e5e5;
      div {
        color: #333;
      }
    }
  }
}
.dynamic-list {
  grid-template-columns: repeat(auto-fit, minmax(64px, 0.5fr)) !important;
}
</style>
