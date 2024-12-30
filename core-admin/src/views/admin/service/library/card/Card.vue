<template>
  <div class="card mt-2 flex gc-4" :bordered="false" :loading="libraryTable.loading">
    <Category />
    <div v-if="libraryTable.data.length > 0" class="grid grid-cols-6 w-full gap-2">
      <div v-for="(item, key) in libraryTable.data" :key="key">
        <a-card :loading="libraryTable.loading" class="image-card">
          <div class="actions absolute bottom-0 right-0 flex justify-center flex-col gap-2">
            <div class="icon" @click="editLibrary(item.resId)"><IconEdit /></div>

            <a-popover-confirm>
              <div class="icon">
                <IconDelete />
              </div>
            </a-popover-confirm>
            <InDelete shape="circle" @ok="delLibrary(item.resId)"> </InDelete>
          </div>

          <template #cover>
            <!-- 封面图片 -->
            <div v-if="item.status === '0'" class="media">
              <a-image v-if="item.type === '0'" height="120" fit="contain" :src="item.uri" />
              <video
                v-else-if="item.type === '1'"
                :key="item.uri"
                controls
                :src="item.uri"
                height="120"
                controlslist="nodownload"
              ></video>
            </div>
            <div v-else-if="item.status === '1'" class="media audit">{{ t["正在审核"] }}</div>
            <div v-else-if="item.status === '2'" class="media reject">
              {{ item.reason }}
            </div>
          </template>
          <a-card-meta>
            <template #title>
              <a-badge
                :color="reviewStatusList[item.status].color"
                :count="1"
                dot
                :offset="[6, -2]"
              >
                <span class="text-999 text-12">{{ t[reviewStatusList[item.status].title] }}</span>
              </a-badge>
            </template>

            <template #avatar>
              <a-tooltip :content="item.name">
                <div class="text-nowrap material-title">
                  {{ item.name }}
                </div>
              </a-tooltip>
            </template>
          </a-card-meta>
        </a-card>
      </div>
    </div>
    <a-empty v-else></a-empty>
  </div>
</template>

<script setup lang="ts">
import { userStore } from "@/store/modules/user/user";
import InDelete from "@/views/admin/components/InDelete.vue";

import { reviewStatusList } from "../../review/data/options";
import { delLibrary, editLibrary, listLibrary, listLibrarySize, resetQuery } from "../data/curd";
import { libraryTable } from "../data/table";
import Category from "./Category.vue";

const t = translate("素材库");
const store = userStore();
onMounted(async () => {
  await listLibrary();
  await listLibrarySize();
});

onUnmounted(() => {
  resetQuery();
});
</script>

<style lang="scss" scoped>
::v-deep(.arco-card-meta-footer) {
  margin-top: 8px;
}
.media {
  height: 120px;
  overflow: hidden;
  padding: 8px;
  display: flex;
  place-items: center;
  place-content: center;
  overflow: hidden;
  width: 100%;
  img,
  video {
    width: 100%;
    object-fit: contain;
  }
}
.reject {
  background: #f8f5f2;
  color: red;
}
.audit {
  background: #f8f5f2;
  color: orange;
}
.material-title {
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
}

.image-card {
  .actions {
    opacity: 0;
    .icon {
      width: 24px;
      height: 24px;
      display: flex;
      place-items: center;
      place-content: center;
      border-radius: 50%;
      background-color: rgb(60, 161, 255);
      color: white;
    }
  }
  &:hover {
    .actions {
      opacity: 1;
    }
  }
}
</style>
