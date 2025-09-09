<template>
  <div class="migration">
    <!-- <BulkOperation url="/priceTag/priceTag/shift/xlsx" class="w-full" @success="onSuccess">
      <h3>上传文件，批量迁移</h3>
    </BulkOperation> -->
    <BulkUploadWithResult url="/priceTag/priceTag/shift/xlsx" class="w-full">
      <h3>{{ t["上传文件，批量迁移"] }}</h3>
    </BulkUploadWithResult>
  </div>
</template>

<script setup lang="ts">
const t = translate("公共模块");
</script>

<style lang="scss" scoped>
.migration {
  background: var(--color-bg-3);
  @apply h-full justify-center items-center flex;
  .file {
    border: 2px dashed #aaa;
    background: var(--color-bg-3);
  }
}
</style>
