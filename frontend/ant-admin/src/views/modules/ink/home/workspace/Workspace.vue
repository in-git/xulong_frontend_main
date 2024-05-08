<template>
  <div class="workspace">
    <a-card>
      <h1 class="text-bold text-20">批量绑定</h1>
      <a-tabs>
        <a-tab-pane :tab="item.title" v-for="item in tabs" :key="item.key">
          <a-upload-dragger name="file" :multiple="true">
            <p class="ant-upload-drag-icon">
              <inbox-outlined></inbox-outlined>
            </p>
            <p class="ant-upload-text">Click or drag file to this area to upload</p>
            <p class="ant-upload-hint">
              {{ item.desc }}
            </p>
            <a-divider class="my-12"></a-divider>
            <a-button type="link">
              Download template
              <DownloadOutlined />
            </a-button>
          </a-upload-dragger>
        </a-tab-pane>
      </a-tabs>
    </a-card>

    <a-card class="mt-24">
      <h1 class="text-bold text-20 mb-12">More</h1>
      <div class="menu-list">
        <ul class="functions">
          <li v-for="(item, key) in menus" :key="key">
            <img :src="item.img" width="32" />
            <div>{{ item.title }}</div>
          </li>
        </ul>
      </div>
    </a-card>
    <a-card class="mt-24">
      <h1 class="text-bold text-20 mb-12">超级管理员</h1>
      <ul class="functions">
        <li v-for="(item, key) in adminFunctions" :key="key">
          <img :src="item.img" width="32" />
          <div>{{ item.title }}</div>
        </li>
      </ul>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { type DownloadOutlined } from '@ant-design/icons-vue';
import { adminFunctions, menus, tabs } from './data';
</script>

<style lang="scss" scoped>
.workspace {
  background: #001529;
  height: calc(100% - 32px);
  border-radius: var(--radius);
  padding: 12px;
  color: white;
  min-width: 300px;
  .menu-list {
    border-radius: var(--radius);
  }
  .functions {
    display: flex;
    li {
      width: 84px;
      display: flex;
      padding: 8px 0;
      align-items: center;
      flex-direction: column;
      justify-content: center;
      cursor: pointer;
      img {
        margin-bottom: 4px;
      }
      &:hover {
        background-color: #e7f0f8;
        border-radius: var(--radius);
      }
    }
  }
}
</style>
