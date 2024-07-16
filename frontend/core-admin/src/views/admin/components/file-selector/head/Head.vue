<template>
  <div class="px-12">
    <a-form :model="{}" label-align="left" auto-label-width layout="horizontal">
      <a-row :gutter="12" class="py-12">
        <a-col :span="4">
          <a-form-item :label="t['素材尺寸']">
            <a-select
              v-model="libraryQuery.sizeId"
              :options="librarySizeData"
              allow-clear
              @change="listLibrary"
            >
            </a-select>
          </a-form-item>
        </a-col>
        <a-col :span="4">
          <a-form-item :label="t['素材类型']">
            <a-select
              v-model="libraryQuery.type"
              allow-clear
              :disabled="disableSelected"
              :options="translateOptions(typeOptions, '素材库')"
              @change="listLibrary"
            />
          </a-form-item>
        </a-col>
        <a-col :span="4">
          <a-form-item :label="t['素材名称']">
            <a-input-search v-model="libraryQuery.name" allow-clear @search="listLibrary">
            </a-input-search>
          </a-form-item>
        </a-col>
        <a-col :span="12" class="flex justify-right">
          <a-button
            type="primary"
            :disabled="selectedLibrary.length === 0"
            @change="listLibrary"
            @click="emit('change')"
          >
            {{ tc["确定"] }}
          </a-button>
          <a-button status="danger" @click="emit('update:visible', false)">
            <IconClose />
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
import translate from "@/hook/useTranslate";
import { translateOptions } from "@/utils/form";
import { getDictList } from "@/api/service/dict/utils";
import { DICT_ENUM } from "@/enum/dict.enum";
import { ref, onMounted } from "vue";
import { libraryQuery, librarySizeData } from "../data/table";
import { listLibrary } from "../data/curd";
import { selectedLibrary } from "../card/data";

const typeOptions = ref([]);

const t = translate("素材库");
const tc = translate("公共模块");
const emit = defineEmits(["update:visible", "change"]);
defineProps<{
  disableSelected?: boolean;
}>();
const getOptions = async () => {
  typeOptions.value = await getDictList(DICT_ENUM.MATERIAL_TYPE);
};
const change = (current: number) => {
  libraryQuery.value.pageNum = current;
  listLibrary();
};

onMounted(() => {
  getOptions();
});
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
:deep(.arco-form-item) {
  margin: 0;
}
</style>
