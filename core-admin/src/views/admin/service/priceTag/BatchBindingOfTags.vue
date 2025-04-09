<template>
  <div>
    <a-popover position="bottom">
      <a-button> 标签批量绑定 </a-button>
      <template #content>
        <BulkOperation url="/priceTag/priceTag/xlsx" class="w-[300px]">
          <h4>上传文件，批量绑定</h4>
        </BulkOperation>
      </template>
    </a-popover>
  </div>
</template>

<script setup lang="ts"></script>

<style lang="scss" scoped></style>
