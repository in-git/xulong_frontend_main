<template>
  <div class="flex align-center core-head">
    <div>文件选择</div>
    <div class="icon flex flex-s" @click="emit('update:visible', false)">
      <IconClose />
    </div>
  </div>

  <div class="flex justify-between py-8 px-14">
    <div class="flex">
      <a-select
        v-model="libraryQuery.sizeId"
        style="width: 180px"
        :options="librarySizeData"
        @change="listLibrary"
      >
      </a-select>
      <a-pagination
        :total="libraryQuery.total"
        :current="libraryQuery.pageNum"
        :page-size="libraryQuery.pageSize"
        @change="change"
      ></a-pagination>
    </div>
    <a-button type="primary" :disabled="selectedLibrary.length === 0" @click="emit('change')">
      确定
    </a-button>
  </div>
</template>

<script setup lang="ts">
import { selectedLibrary } from "../card/data";
import { listLibrary } from "../data/curd";
import { libraryQuery, librarySizeData } from "../data/table";

const emit = defineEmits(["update:visible", "change"]);

const change = (current: number) => {
  libraryQuery.value.pageNum = current;
  listLibrary();
};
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
