<template>
  <div class="icons-selector">
    <a-card title="Icon Selector">
      <ul>
        <li v-for="(item, key) in Icons" :key="key" class="flex flex-s">
          <component :is="item"></component>
        </li>
      </ul>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import * as Icons from '@ant-design/icons-vue';
</script>

<style lang="scss" scoped>
.icons-selector {
  width: 600px;
  background: white;
  height: fit-content;

  max-height: 400px;
  overflow-y: auto;
  ul {
    display: grid;
    gap: 8px;
    width: 100%;
    justify-content: space-between;
    grid-template-columns: repeat(auto-fill, minmax(48px, 0.15fr));
    li {
      width: 48px;
      height: 48px;
      cursor: pointer;
      background: #f5f2f3;
    }
  }
}
</style>
