<template>
  <div class="flex align-center core-head">
    <div>文件选择</div>
    <div class="icon flex flex-s" @click="emit('update:visible', false)">
      <IconClose />
    </div>
  </div>

  <div class="flex justify-between">
    <a-pagination :total="libraryQuery.total"></a-pagination>
    <a-card :bordered="false">
      <a-button type="primary" :disabled="selectedLibrary.length === 0" @click="emit('change')">
        确定
      </a-button>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { selectedLibrary } from "../card/data";
import { libraryQuery } from "../data/table";

const emit = defineEmits(["update:visible", "change"]);
</script>

<style lang="scss" scoped>
.core-head {
  line-height: 42px;
  justify-content: space-between;
  padding: 0 12px;
  .icon {
    width: 28px;
    cursor: pointer;
    height: 28px;
  }
}
</style>
