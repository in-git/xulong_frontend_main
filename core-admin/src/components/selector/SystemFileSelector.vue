<template>
  <XModal v-model="visible" size="large">
    <div class="h-full flex flex-col">
      <div class="file-header">
        <div>文件选择器</div>
        <div class="close">
          <IconClose @click="visible = false" />
        </div>
      </div>
      <div class="flex-1 overflow-auto px-4">
        <div class="sticky-head">
          <a-form :model="{}" layout="inline">
            <a-form-item :label="t['素材名称']">
              <div class="w-[120px]">
                <a-input v-model="query.name" allow-clear @change="search" />
              </div>
            </a-form-item>
            <a-form-item :label="t['素材尺寸']">
              <DeviceResolution
                :idKey="'resolutionId'"
                class="w-[120px]"
                @change="search"
                v-model="query.sizeId"
              />
            </a-form-item>

            <a-form-item :label="t['素材类型']">
              <div class="w-[120px]">
                <a-select
                  v-model="query.type"
                  allow-clear
                  :options="mediaTypeOptions"
                  @change="search"
                />
              </div>
            </a-form-item>
          </a-form>
          <a-pagination
            v-model="query.pageNum"
            :pageSize="query.pageSize"
            :total="query.total"
            @change="turnPageAction"
          ></a-pagination>
        </div>
        <div class="content">
          <ul class="grid grid-cols-6 gap-2">
            <li v-for="item in table.data" @click="selectFile(item)">
              <FileItem v-bind:item="item" :active="selected?.resId === item.resId" />
            </li>
          </ul>
        </div>
      </div>
      <div class="file-footer">
        <a-button :type="selected ? 'primary' : 'secondary'" @click="confirm" :disabled="!selected">
          {{ tc["确定"] }}
        </a-button>
      </div>
    </div>
  </XModal>
</template>

<script setup lang="ts">
import { libraryList } from "@/api/service/library/library";
import { Library, LibraryType } from "@/api/service/library/types";
import { useQuery } from "@/hook/useTableConfig";
import FileItem from "../service/FileItem.vue";
import { getDictList } from "@/api/service/dict/utils";
import { DICT_ENUM } from "@/enum/dict.enum";
import { mediaTypeOptions } from "@/data/system/options";

const props = withDefaults(
  defineProps<{
    /* 限制选项 */
    limit?: number;
    // "0" | "1"，图片或视频
    type?: LibraryType;
    sizeId?: string;
  }>(),
  {
    limit: 1
  }
);
const typeOptions = ref();
const visible = defineModel<boolean>("visible");
const t = translate("素材库");
const tc = translate("公共模块");

const emit = defineEmits(["confirm"]);
const query = useQuery<Library>({
  sizeId: "",
  pageSize: 6 * 4
});
const table = useTable<Library>();
const selected = defineModel<Library>();
const search = () => {
  query.value.pageNum = 1;
  list();
};

const getMaterialCategory = async () => {
  const data = await getDictList(DICT_ENUM.MATERIAL_CATEGORY);
  typeOptions.value = data;
};

const list = async () => {
  query.value.loading = true;
  const data = await libraryList(query.value);
  table.value.data = data.rows;
  table.value.loading = false;
  query.value.total = data.total;
};
const selectFile = (item: Library) => {
  selected.value = item;
};

onMounted(() => {
  if (props.type) {
    query.value.type = props.type;
  }
  if (props.sizeId) {
    query.value.sizeId = props.sizeId;
  }

  list();
  getMaterialCategory();
});

const turnPageAction = (page: number) => {
  query.value.pageNum = page;
  list();
};

const confirm = () => {
  visible.value = false;
  emit("confirm", {
    ...selected.value
  });
};
</script>

<style lang="scss" scoped>
.file-header {
  @apply flex justify-between items-center line-height-[42px] px-4 bg-slate-50;
}
.sticky-head {
  @apply sticky top-0 z-10 bg-white flex justify-between py-3;
}
.file-footer {
  @apply flex justify-end items-center  px-4 line-height-[42px] py-2 bg-slate-50;
}
.close {
  @apply w-[24px] center h-[24px] text-[20px] cursor-pointer hover:bg-slate-200;
}

.active {
  border: 1px solid var(--primary);
  background-color: red;
}
</style>
