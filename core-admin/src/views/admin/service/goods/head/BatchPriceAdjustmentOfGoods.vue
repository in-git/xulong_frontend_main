<template>
  <div>
    <a-popover position="bottom" trigger="click">
      <a-button> {{ t["商品批量改价"] }} </a-button>
      <template #content>
        <BulkOperation url="/goods/goods/xlsx" class="w-[300px]">
          <h4>{{ t["上传文件，批量改价"] }}</h4>
        </BulkOperation>
      </template>
    </a-popover>
  </div>
</template>

<script setup lang="ts">
const t = translate("公共模块");
</script>

<style lang="scss" scoped></style>
