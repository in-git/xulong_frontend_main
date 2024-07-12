<template>
  <div>
    <div class="flex-1 card-head">
      <a-card :bordered="false" :body-style="{ paddingTop: '0' }">
        <template #title> {{ t["素材库"] }} </template>
        <a-form
          :model="libraryQuery"
          :wrapper-col-props="{ span: 4 }"
          :label-col-props="{ span: 2 }"
          label-align="left"
          auto-label-width
        >
          <a-row :gutter="12">
            <a-col :span="6">
              <a-form-item :label="t['素材名称']">
                <a-input
                  v-model="libraryQuery.name"
                  allow-clear
                  @change="listLibrary"
                /> </a-form-item
            ></a-col>
            <a-col :span="6">
              <a-form-item :label="t['素材类型']">
                <a-select
                  v-model="libraryQuery.type"
                  allow-clear
                  :options="translateOptions(typeOptions, '素材库')"
                  @change="listLibrary"
                />
              </a-form-item>
            </a-col>
            <a-col :span="6">
              <a-form-item :label="t['素材尺寸']">
                <a-select
                  v-model="libraryQuery.sizeId"
                  allow-clear
                  :options="sizeOptions"
                  @change="listLibrary"
                >
                </a-select>
              </a-form-item>
            </a-col>
            <a-col :span="4">
              <a-button type="primary" @click="listLibrary"> {{ tc["查询"] }}</a-button>
            </a-col>
          </a-row>
          <a-row>
            <a-col :span="12">
              <div class="flex gc-12">
                <a-button type="primary" @click="createLibrary">
                  <template #icon>
                    <IconPlus />
                  </template>
                  {{ tc["新建"] }}
                </a-button>

                <a-button @click="listLibrary">
                  {{ tc["刷新"] }}
                </a-button>
                <a-radio-group
                  v-model="libraryQuery.scope"
                  :type="'button'"
                  :options="translateOptions(shareOptions, '素材库')"
                  @change="listLibrary"
                ></a-radio-group>
              </div>
            </a-col>
            <a-col :span="12">
              <div class="flex justify-right">
                <a-pagination
                  show-total
                  :total="libraryQuery.total!"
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
import translate from "@/hook/useTranslate";
import { translateOptions } from "@/utils/form";
import { DICT_ENUM } from "@/enum/dict.enum";
import { ref, onMounted } from "vue";
import { getDictList } from "@/api/service/dict/utils";
import { createLibrary, listLibrary } from "../data/curd";
import { shareOptions, sizeOptions } from "../data/options";
import { libraryQuery } from "../data/table";

const t = translate("素材库");
const tc = translate("公共模块");
const typeOptions = ref([]);

const getOptions = async () => {
  typeOptions.value = await getDictList(DICT_ENUM.MATERIAL_TYPE);
};

onMounted(() => {
  getOptions();
});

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
