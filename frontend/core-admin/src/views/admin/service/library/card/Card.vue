<template>
  <div class="card mt-12" :bordered="false" :loading="libraryTable.loading">
    <a-grid
      v-if="libraryTable.data.length > 0"
      :cols="{ xs: 4, sm: 3, md: 4, lg: 4, xl: 5, xxl: 6 }"
      :col-gap="12"
      :row-gap="12"
    >
      <a-grid-item v-for="(item, key) in libraryTable.data" :key="key">
        <a-card>
          <template v-if="deptId === item.deptId" #actions>
            <span @click="editLibrary(item.resId)"> <IconEdit /> </span>
            <a-popconfirm content="确定删除吗" position="bottom" @ok="delLibrary(item.resId)">
              <span> <IconDelete /> </span>
            </a-popconfirm>
          </template>
          <template #cover>
            <!-- 封面图片 -->
            <div v-if="item.status === '0'" class="media">
              <a-image v-if="item.type === '0'" height="120" fit="contain" :src="item.uri" />
              <video v-else-if="1" controls :src="item.uri" height="120"></video>
            </div>
            <div v-else-if="item.status === '1'" class="media audit">
              {{ item.reason }}
            </div>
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
                <span class="text-999 text-12">{{ reviewStatusList[item.status].title }}</span>
              </a-badge>
            </template>
            <template #description>
              大小: <a-tag>{{ bytesToMegabytes(item.bytes) }}Kb</a-tag>
            </template>
            <template #avatar>
              <div class="text-nowrap">
                {{ item.name }}
              </div>
            </template>
          </a-card-meta>
        </a-card>
      </a-grid-item>
    </a-grid>
    <a-empty v-else></a-empty>
  </div>
</template>

<script setup lang="ts">
import { userStore } from "@/store/modules/user/user";
import { onMounted } from "vue";
import { reviewStatusList } from "../../review/data/options";
import { delLibrary, editLibrary, listLibrary, listLibrarySize } from "../data/curd";
import { libraryTable } from "../data/table";

const store = userStore();
const { deptId } = store.$state.userInfo;
onMounted(async () => {
  await listLibrary();
  await listLibrarySize();
});
function bytesToMegabytes(bytes: number): string {
  return (bytes / 1024).toFixed(2);
}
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
</style>
