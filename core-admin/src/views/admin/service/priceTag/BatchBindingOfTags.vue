<template>
  <div>
    <a-popover position="bl" trigger="click">
      <a-button> 标签批量绑定 </a-button>
      <template #content>
        <BulkUploadWithResult url="/priceTag/priceTag/xlsx" class="w-[300px]">
          <h3>上传文件，批量新增</h3>
        </BulkUploadWithResult>
      </template>
    </a-popover>
  </div>
</template>

<script setup lang="ts"></script>

<style lang="scss" scoped></style>
