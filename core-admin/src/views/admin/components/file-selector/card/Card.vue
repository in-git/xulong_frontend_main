<template>
  <div class="h-full">
    <ul class="grid grid-cols-6 gap-2 p-2" v-if="libraryTable.data.length > 0">
      <li
        v-for="(item, key) in libraryTable.data"
        :key="key"
        class="card-item"
        @click="selectItem(item)"
      >
        <a-card
          :class="[{ active: selectedLibrary!.includes(item) }, { disabled: item.status === '1' }]"
          :body-style="{ padding: '8px', height: 'fit-content' }"
        >
          <template #cover>
            <Resource :file="item" />
            <!-- <div class="text-center p-2 media">
              <a-image
                v-if="item.type.includes('0')"
                height="80"
                width="120"
                fit="contain"
                :src="item.uri"
                :preview="false"
              >
              </a-image>
              <video
                v-else-if="item.type.includes('1')"
                controls
                :src="item.uri"
                height="120"
              ></video>
            </div> -->
          </template>
          <a-card-meta>
            <template #title>
              <div class="flex items-center">
                <span class="mr-3"> {{ item.name }} </span>
              </div>
            </template>
            <template #description>
              <a-badge :color="reviewStatusList[item.status].color" dot>
                <span>{{ t[reviewStatusList[item.status].title] }} </span>
              </a-badge>
            </template>
          </a-card-meta>
          <div class="absolute right-4 top-4" v-if="selectedLibrary!.includes(item)">
            <a-badge :count="selectedLibrary?.indexOf(item)! + 1"></a-badge>
          </div>
        </a-card>
      </li>
    </ul>
    <a-empty v-else />
  </div>
</template>

<script setup lang="ts">
import { Library } from "@/api/service/library/types";

import { reviewStatusList } from "@/views/admin/service/review/data/options";
import { Message } from "@arco-design/web-vue";
import { listLibrary, listLibrarySize } from "../data/curd";
import { libraryQuery, libraryTable } from "../data/table";

const selectedLibrary = defineModel<Library[]>("selected");

const t = translate("素材库");
const props = defineProps<{
  limit?: number;
  /* 图片|视频 */
  type?: "0" | "1" | string;
  sizeId?: string;
  multiple?: boolean;
}>();
const selectItem = (item: Library) => {
  if (item.status !== "0" || !selectedLibrary.value) {
    Message.warning(t.value?.["正在审核"]);
    return;
  }
  /* 处理多选 */
  if (props.multiple) {
    const index = selectedLibrary.value?.findIndex((v) => {
      return v.resId === item.resId;
    });
    if (index !== -1) {
      selectedLibrary.value!.splice(index, 1);
      return;
    }
    selectedLibrary.value!.push(item);
  } else {
    selectedLibrary.value = [item];
  }
  /* 旧逻辑 */
  if (props.limit && (props.limit || 0) < selectedLibrary.value.length) {
    console.log("弹出", props.limit, selectedLibrary.value.length);

    selectedLibrary.value!.shift();
  }
};

onMounted(async () => {
  libraryQuery.value.type = props.type;
  libraryQuery.value.sizeId = props.sizeId;
  await listLibrary();
  await listLibrarySize();
});
</script>

<style lang="scss" scoped>
.grid {
  background-color: var(--color-neutral-1);
}

::v-deep(.arco-card-meta-footer) {
  margin-top: 8px;
}

.media {
  height: 120px;
  overflow: hidden;
  border-bottom: 1px solid #ddd;

  &:hover {
    background: #f8f8f8;
  }

  img,
  video {
    height: 100%;
    object-fit: contain;
    width: 100%;
  }
}

.active {
  border: 1px solid var(--primary);
}
</style>
