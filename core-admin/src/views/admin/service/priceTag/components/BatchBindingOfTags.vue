<template>
  <div>
    <a-popover position="bl" trigger="click">
      <a-button> {{ t["批量绑定"] }} </a-button>
      <template #content>
        <BulkOperation url="/priceTag/priceTag/xlsx" class="w-[300px]">
          <h3>{{ t["上传文件，批量绑定"] }}</h3>
        </BulkOperation>
      </template>
    </a-popover>
  </div>
</template>

<script setup lang="ts">
const t = translate("公共模块");
</script>

<style lang="scss" scoped></style>
