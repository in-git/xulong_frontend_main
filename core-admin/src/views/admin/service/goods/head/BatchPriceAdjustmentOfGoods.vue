<template>
  <div>
    <a-popover position="bottom" trigger="click">
      <a-button> 商品批量改价 </a-button>
      <template #content>
        <BulkOperation url="/goods/goods/xlsx" class="w-[300px]">
          <h4>上传文件，批量改价</h4>
        </BulkOperation>
      </template>
    </a-popover>
  </div>
</template>

<script setup lang="ts"></script>

<style lang="scss" scoped></style>
