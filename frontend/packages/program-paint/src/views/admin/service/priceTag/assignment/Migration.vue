<template>
  <div class="migration h-100 flex-s flex">
    <div class="file w-90 h-90 flex flex-s flex-col text-center gr-12">
      <icon-drive-file size="48" />
      <div>
        <a-button size="mini" type="primary">
          上传文件 <IconUpload />
        </a-button>
      </div>
      <div>
        <a-link>
          <span class="text-12 text-blue">下载excel模板</span>
        </a-link>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts"></script>

<style lang="scss" scoped>
  .migration {
    background-color: #eee;
    height: calc(100% - 18px);
    .file {
      border: 2px dashed #aaa;
      background-color: white;
    }
  }
</style>
