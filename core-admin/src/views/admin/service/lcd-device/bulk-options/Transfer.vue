<template>
  <a-popover trigger="click" position="bottom">
    <a-button> {{ t["分配"] }}</a-button>
    <template #content>
      <div class="w-[300px]">
        <BulkOperation url="/media/device/shift/xlsx">
          <h3>上传文件，批量分配</h3>
        </BulkOperation>
      </div>
    </template>
  </a-popover>
</template>

<script setup lang="ts">
const t = translate("LCD设备");
</script>

<style lang="scss" scoped></style>
