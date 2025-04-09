<template>
  <div>
    <a-popover position="bottom">
      <a-button> 商品批量添加 </a-button>
      <template #content>
        <BulkOperation url="/priceTag/priceTag/warehouse/xlsx" class="w-[300px]">
          <h4>上传文件，批量新增</h4>
        </BulkOperation>
      </template>
    </a-popover>
  </div>
</template>

<script setup lang="ts"></script>

<style lang="scss" scoped></style>
