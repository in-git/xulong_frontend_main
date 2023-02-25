<template>
  <div class="h-100 image-container">
    <div class="flex-1 flex gr-1 flex-col h-100 px-2">
      <div class="w-100 py-2">
        <div class="flex justify-between">
          <div class="text-14">模板名</div>
          <div class="flex gc-4 text-999">
            <div class="text-12">尺寸信息</div>
            <div class="text-12">颜色信息</div>
          </div>
        </div>
      </div>
      <div class="image flex-1"></div>
      <div class="preview-actions flex align-center mb-2 justify-right">
        <x-button dark>
          下发
        </x-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts"></script>

<style lang="scss" scoped>
.image-container {
  background-color: #f8f8f8;
  color: black;
  .image {
    width: 100%;
    min-height: 300px;
    border: 1px solid #eee;
    background-color: #eee;
  }
  .preview-actions {
    height: 32px;
  }
}
</style>
