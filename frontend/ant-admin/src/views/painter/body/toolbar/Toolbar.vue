<template>
  <a-card :body-style="{ padding: 0 }" :bordered="false">
    <div class="toolbar flex justify-between px-12 align-center">
      <div>
        <h3 class="text-bold">Template Center</h3>
      </div>
      <div class="flex align-center">
        <a-divider type="vertical"></a-divider>
        <!--  -->
        <a-dropdown>
          <div class="scale">
            <span>{{ (scale * 100).toFixed(2) }}%</span>
            <DownOutlined></DownOutlined>
          </div>
          <template #overlay>
            <a-menu>
              <a-menu-item>10%</a-menu-item>
            </a-menu>
          </template>
        </a-dropdown>
      </div>
    </div>
  </a-card>
</template>

<script setup lang="ts">
import { DownOutlined } from '@ant-design/icons-vue';
import { scale } from '../data';
</script>

<style lang="scss" scoped>
.toolbar {
  height: 48px;
  position: sticky;
  top: 0;
  .scale {
    font-size: 12px;
    padding: 6px 12px;
    cursor: pointer;
    border-radius: var(--radius);
    &:hover {
      background: #e4e4e4d2;
    }
  }
}
::v-deep(.ant-card) {
  box-shadow: none;
}
</style>
