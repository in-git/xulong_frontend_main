<template>
  <div>
    <a-card
      class="card"
      :bordered="false"
      :loading="libraryTable.loading"
      :body-style="{ paddingTop: '0' }"
    >
      <a-grid
        v-if="libraryTable.data.length > 0"
        :cols="{ xs: 4, sm: 3, md: 4, lg: 4, xl: 5, xxl: 6 }"
        :col-gap="12"
        :row-gap="12"
        class="grid"
      >
        <a-grid-item
          v-for="(item, key) in libraryTable.data"
          :key="key"
          class="card-item"
          @click="selectItem(item)"
        >
          <a-card
            :class="[{ active: selectedLibrary.includes(item) }, { disabled: item.status === '1' }]"
            :body-style="{ padding: '8px' }"
          >
            <template #cover>
              <div class="text-center p-8 media">
                <a-image
                  v-if="item.type === '0'"
                  height="80"
                  width="120"
                  fit="contain"
                  :src="item.uri"
                >
                </a-image>
                <video v-else-if="1" controls :src="item.uri" height="120"></video>
              </div>
            </template>
            <a-card-meta>
              <template #title>
                <div class="flex align-center">
                  <span class="mr-14"> {{ item.name }} </span>
                  <a-badge :color="reviewStatusList[item.status].color" dot>
                    <span class="text-12 text-10 text-999"
                      >{{ reviewStatusList[item.status].title }}
                    </span>
                  </a-badge>
                </div>
              </template>
              <template #description>
                大小: <a-tag>{{ item.bytes }}kb</a-tag>
              </template>
            </a-card-meta>
          </a-card>
        </a-grid-item>
      </a-grid>
      <a-empty v-else></a-empty>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { Library } from "@/api/service/library/types";
import { reviewStatusList } from "@/views/admin/service/review/data/options";
import { Message } from "@arco-design/web-vue";
import { onMounted } from "vue";
import { listLibrary, listLibrarySize } from "../data/curd";
import { libraryQuery, libraryTable } from "../data/table";
import { selectedLibrary } from "./data";

const props = defineProps<{
  limit: number;
  type: "0" | "1" | string;
}>();
const selectItem = (item: Library) => {
  if (item.status !== "0") {
    Message.warning("审核中");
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
  padding: 12px;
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
.disabled {
}
</style>
