<template>
  <div class="flex align-center core-head">
    <div>文件选择</div>
    <div class="icon flex flex-s" @click="emit('update:visible', false)">
      <IconClose />
    </div>
  </div>

  <div class="px-12">
    <a-form :model="{}" label-align="left" auto-label-width layout="horizontal">
      <a-row :gutter="12">
        <a-col :span="6">
          <a-form-item label="选择尺寸">
            <a-select
              v-model="libraryQuery.sizeId"
              :options="librarySizeData"
              allow-clear
              @change="listLibrary"
            >
            </a-select>
          </a-form-item>
        </a-col>
        <a-col :span="6">
          <a-form-item label="素材名称">
            <a-input v-model="libraryQuery.name" allow-clear> </a-input>
          </a-form-item>
        </a-col>
        <a-col :span="8">
          <a-button @click="listLibrary"> 搜索 </a-button>
          <a-button
            type="primary"
            :disabled="selectedLibrary.length === 0"
            @change="listLibrary"
            @click="emit('change')"
          >
            确定
          </a-button>
        </a-col>
      </a-row>
    </a-form>
  </div>

  <div class="mb-12">
    <a-pagination
      :total="libraryQuery.total!"
      :current="libraryQuery.pageNum"
      :page-size="libraryQuery.pageSize"
      @change="change"
    ></a-pagination>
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
