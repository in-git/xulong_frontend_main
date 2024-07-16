<template>
  <div class="h-100">
    <ul class="grid">
      <li
        v-for="(item, key) in libraryTable.data"
        :key="key"
        class="card-item"
        @click="selectItem(item)"
      >
        <a-card
          :class="[{ active: selectedLibrary.includes(item) }, { disabled: item.status === '1' }]"
          :body-style="{ padding: '8px', height: 'fit-content' }"
        >
          <template #cover>
            <div class="text-center p-8 media">
              <a-image
                v-if="item.type.includes('0')"
                height="80"
                width="120"
                fit="contain"
                :src="item.uri"
              >
              </a-image>
              <video
                v-else-if="item.type.includes('1')"
                controls
                :src="item.uri"
                height="120"
              ></video>
            </div>
          </template>
          <a-card-meta>
            <template #title>
              <div class="flex align-center">
                <span class="mr-14"> {{ item.name }} </span>
              </div>
            </template>
            <template #description>
              <a-badge :color="reviewStatusList[item.status].color" dot>
                <span>{{ t[reviewStatusList[item.status].title] }} </span>
              </a-badge>
            </template>
          </a-card-meta>
        </a-card>
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { Library } from "@/api/service/library/types";
import translate from "@/hook/useTranslate";
import { reviewStatusList } from "@/views/admin/service/review/data/options";
import { Message } from "@arco-design/web-vue";
import { onMounted } from "vue";
import { listLibrary, listLibrarySize } from "../data/curd";
import { libraryQuery, libraryTable } from "../data/table";
import { selectedLibrary } from "./data";

const t = translate("素材库");
const tc = translate("公共模块");
const props = defineProps<{
  limit: number;
  type?: "0" | "1";
}>();
const selectItem = (item: Library) => {
  if (item.status !== "0") {
    Message.warning(t.value["正在审核"]);
    return;
  }
  if (props.limit <= selectedLibrary.value.length) {
    selectedLibrary.value.shift();
  }
  selectedLibrary.value.push(item);
};

onMounted(async () => {
  libraryQuery.value.type = props.type;
  await listLibrary();
  await listLibrarySize();
});
</script>

<style lang="scss" scoped>
.grid {
  background-color: var(--color-neutral-1);
  display: grid;
  gap: 8px;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  padding: 12px;
  height: 100%;
  place-content: start;
  .card-item {
    height: 200px;
    width: 180px;
  }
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
