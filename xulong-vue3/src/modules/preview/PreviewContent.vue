<template>
  <div class="h-100 image-container relative">
    <div class="flex-1 flex flex-col h-100 px-2 gr-2">
      <div class="w-100">
        <div class="flex justify-between container-header py-2 px-4">
          <div class="text-14">模板名</div>
          <div class="flex gc-4 text-999">
            <div class="text-12">尺寸信息</div>
            <div class="text-12">颜色信息</div>
          </div>
        </div>
      </div>
      <div class="image flex-1 px-4 mb-2">
        <div class="preview-actions flex align-center justify-right gc-2">
          <div class="dispatch cursor-pointer flex-1">保存</div>
          <div>
            <x-icon name="save" pointer bg></x-icon>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts"></script>

<style lang="scss" scoped>
.image-container {
  background-color: #f8f8f8;
  color: black;
  .container-header {
    background-color: white;
    line-height: 24px;
  }
  .dispatch {
    background-color: $primary;
    border-radius: 4px;
    text-align: center;
    color: white;
    height: 24px;
    line-height: 24px;
  }
  .image {
    width: 100%;
    border: 1px solid #eee;
    background-color: #eee;
  }
  .preview-actions {
    height: 36px;
    line-height: 36px;
    background-color: white;
    width: 200px;
    position: absolute;
    bottom: 20px;
    left: 50%;
    padding: 0 20px;
    transform: translateX(-50%);
    border-radius: 20px;
  }
}
</style>
