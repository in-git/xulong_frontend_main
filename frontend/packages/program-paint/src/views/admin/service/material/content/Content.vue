<template>
  <div class="flex-1">
    <div class="folder-list p-8">
      <div class="flex justify-between">
        <a-breadcrumb separator="/">
          <a-breadcrumb-item>Home</a-breadcrumb-item>
          <a-breadcrumb-item>Channel</a-breadcrumb-item>
          <a-breadcrumb-item>News</a-breadcrumb-item>
        </a-breadcrumb>
      </div>
      <a-divider margin="12px"></a-divider>
      <div class="content-head flex justify-between align-center">
        <div class="flex gc-4">
          <div>文件操作</div>
          <div v-if="currentItem" class="align-center flex">
            <a-button class="px-8" type="text" @click="edit">
              <IconEdit />
            </a-button>
            <a-button class="px-8" type="text">
              <IconRefresh />
            </a-button>
          </div>
        </div>
        <div class="flex align-center">
          <a-button type="text" size="small" class="px-12">
            上传
            <template #icon>
              <IconUpload />
            </template>
          </a-button>
        </div>
      </div>
      <div class="mt-8">
        <a-grid :cols="8" :col-gap="4">
          <a-grid-item v-for="item in currentTree.children" :key="item.id">
            <div class="w-100 flex flex-s">
              <div
                class="folder flex flex-s flex-col py-8"
                :class="[{ active: currentItem?.id === item.id }]"
                @click="selectItem(item)"
                @dblclick="open(item)"
              >
                <template v-if="item.data.type === 'folder'">
                  <IconFolder :size="48" style="color: rgb(255, 208, 0)" />
                </template>
                <template v-else-if="item.data.type === 'image'">
                  <IconImage :size="48" style="color: rgb(255, 208, 0)" />
                </template>
                <template v-else-if="item.data.type === 'video'">
                  <icon-play-circle-fill :size="48" style="color: rgb(36, 148, 223)" />
                </template>

                <div class="mt-4 text-12 title-edit text-center">
                  <template v-if="!item.fileEdit"> {{ item.title }}</template>
                  <input v-else :id="`input-${item.id}`" v-model="fileName" @blur="confirmName" />
                </div>
              </div>
            </div>
          </a-grid-item>
        </a-grid>
      </div>
    </div>

    <template v-if="currentItem">
      <FileContent
        v-model:show="showFileComponent"
        :src="currentItem.data.url"
        :type="currentItem.data.type"
      ></FileContent>
    </template>
  </div>
</template>

<script setup lang="ts">
import { Ref, inject, nextTick, ref } from "vue";
import { ITree } from "../types";
import FileContent from "./FileContent.vue";

const currentTree = inject<Ref<ITree>>("tree")!;

const showFileComponent = ref(false);

const currentItem = ref<ITree>();

const fileName = ref();
const edit = () => {
  if (currentItem.value) {
    currentItem.value.fileEdit = !currentItem.value.fileEdit;
    fileName.value = currentItem.value.title;
    nextTick(() => {
      const targetInput = document.getElementById(
        `input-${currentItem.value?.id}`
      ) as HTMLInputElement;

      targetInput.select();
    });
  }
};
const selectItem = (item: ITree) => {
  currentItem.value = item;
};

const open = (item: ITree) => {
  selectItem(item);
  if (item.data.type !== "folder") {
    showFileComponent.value = true;
  } else {
    item.expand = true;
    currentTree.value.expand = true;
    currentTree.value = item;
  }
};
const confirmName = () => {
  if (currentItem.value && fileName.value) {
    currentItem.value.title = fileName.value;
    currentItem.value.fileEdit = false;
  }
};
</script>

<style lang="scss" scoped>
.content-head {
  line-height: 36px;
  background: var(--color-neutral-2);
  padding: 0 8px;
  border: 1px solid #eee;
}

.folder {
  cursor: pointer;
  border-radius: 4px;
  width: 100px;
  min-width: 100px;
  border: 1px solid #eee;
  color: #999;
  &:hover {
    background: var(--color-neutral-2);
  }
}

.active {
  background: rgb(var(--orange-1)) !important;
  color: black;
}
.title-edit {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  width: 80%;
  input {
    width: 100%;
    border: 1px solid #999;
    font-size: 12px;
    padding: 0;
    text-align: center;
    width: 80px;
  }
}
</style>
