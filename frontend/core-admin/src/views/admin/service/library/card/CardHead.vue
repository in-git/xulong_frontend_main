<template>
  <div>
    <a-breadcrumb class="mb-12">
      <a-breadcrumb-item>
        <IconApps />
      </a-breadcrumb-item>
      <a-breadcrumb-item> <IconHome /></a-breadcrumb-item>
      <a-breadcrumb-item>Library</a-breadcrumb-item>
    </a-breadcrumb>
    <div class="flex-1 card-head">
      <a-card :bordered="false">
        <template #title> 素材列表 </template>

        <a-form
          :model="libraryQuery"
          :wrapper-col-props="{ span: 4 }"
          :label-col-props="{ span: 2 }"
          label-align="left"
        >
          <a-row :gutter="12" class="border-bottom">
            <a-col :span="6">
              <a-form-item field="value2" label="图片名字" label-col-flex="80px">
                <a-input
                  v-model="libraryQuery.name"
                  allow-clear
                  @change="listLibrary"
                /> </a-form-item
            ></a-col>
            <a-col :span="6">
              <a-form-item field="value2" label="选择类型" label-col-flex="80px">
                <a-select
                  v-model="libraryQuery.type"
                  allow-clear
                  :options="typeOptions"
                  @change="listLibrary"
                />
              </a-form-item>
            </a-col>
            <a-col :span="6">
              <a-form-item field="value2" label="选择尺寸" label-col-flex="80px">
                <a-select
                  v-model="libraryQuery.sizeId"
                  allow-clear
                  :options="librarySizeData"
                  @change="listLibrary"
                >
                </a-select>
              </a-form-item>
            </a-col>

            <a-col :span="6">
              <a-form-item field="value1" label="共享范围" label-col-flex="80px">
                <div class="flex justify-between w-100">
                  <a-radio-group
                    v-model="libraryQuery.share"
                    :type="'button'"
                    :options="shareOptions"
                    @change="listLibrary"
                  ></a-radio-group>
                  <a-button type="primary" @click="listLibrary">查询</a-button>
                </div>
              </a-form-item>
            </a-col>
            <a-col>
              <div class="flex justify-between align-center mb-12">
                <div>
                  <a-button type="primary" @click="createLibrary">
                    <template #icon>
                      <IconPlus />
                    </template>
                    创建
                  </a-button>
                </div>
                <a-pagination
                  show-total
                  :total="libraryQuery.total"
                  :page-size="libraryQuery.pageSize"
                  :current="libraryQuery.pageNum"
                  @change="onChange"
                ></a-pagination>
              </div>
            </a-col>
          </a-row>
        </a-form>
      </a-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { createLibrary, listLibrary } from "../data/curd";
import { shareOptions, typeOptions } from "../data/options";
import { libraryQuery, librarySizeData } from "../data/table";

const onChange = (page: number) => {
  libraryQuery.value.pageNum = page;
  listLibrary();
};
</script>

<style lang="scss" scoped>
.card-head {
  white-space: nowrap;
}
</style>
