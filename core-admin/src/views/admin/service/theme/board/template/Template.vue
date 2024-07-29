<template>
  <div class="template">
    <a-card class="container">
      <a-tabs>
        <a-tab-pane title="选择模板">
          <a-grid :cols="2" :col-gap="4" :row-gap="4" class="grid-demo-grid">
            <a-grid-item class="demo-item">
              <a-card> ABC </a-card>
            </a-grid-item>
            <a-grid-item class="demo-item">
              <a-card> ABC </a-card>
            </a-grid-item>
            <a-grid-item class="demo-item">
              <a-card> ABC </a-card>
            </a-grid-item>
            <a-grid-item class="demo-item">
              <a-card> ABC </a-card>
            </a-grid-item>
          </a-grid>
        </a-tab-pane>
      </a-tabs>
    </a-card>
  </div>
</template>

<script setup lang="ts"></script>

<style lang="scss" scoped>
.template {
  width: 400px;
}
:deep(.arco-card) {
  height: 100%;
}
.container {
  & > :deep(.arco-card-body) {
    padding: 4px;
  }
}
</style>
