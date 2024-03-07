<template>
  <div>
    <!-- static -->
    <a-card :bordered="false" title="Base Component">
      <ul class="component-list">
        <li v-for="item in componentList" :key="item.type" @click="createShape(item)">
          <img :src="item.image" width="24" alt="" />
          <div class="text-999 text-12">{{ item.label }}</div>
        </li>
      </ul>
    </a-card>
    <!--  -->
    <a-card class="mt-8" title="Dynamic list">
      <ul class="component-list">
        <li v-for="item in dynamicComponentList" :key="item.type" @click="createShape(item)">
          <img :src="item.image" width="24" alt="" />
          <div class="text-999 text-12">{{ item.label }}</div>
        </li>
      </ul>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { componentList, createShape, dynamicComponentList } from '../data';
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
</style>
