<template>
  <div class="flex-1">
    <div class="content-head">在线文件夹</div>
    <div class="folder-list p-8">
      <a-grid :cols="8" :col-gap="8">
        <a-grid-item v-for="item in currentTree.children" :key="item.id">
          <div
            class="folder flex flex-s flex-col py-8"
            :class="[{ active: currentItem?.id === item.id }]"
            @click="selectItem(item)"
          >
            <IconFolder :size="48" style="color: rgb(255, 208, 0)" />
            <div>
              {{ item.title }}
            </div>
          </div>
        </a-grid-item>
      </a-grid>
    </div>
  </div>
</template>

<script setup lang="ts">
import { inject, Ref, ref } from "vue";
import { ITree } from "../types";

const currentTree = inject<Ref<ITree>>("tree")!;

const currentItem = ref<ITree>();

const selectItem = (item: ITree) => {
  currentItem.value = item;
};
</script>

<style lang="scss" scoped>
.content-head {
  line-height: 32px;
  background: var(--color-neutral-2);
  padding: 0 8px;
  border: 1px solid #eee;
}

.folder {
  cursor: pointer;
  border-radius: 4px;
  border: 1px solid #eee;
  &:hover {
    background: var(--color-neutral-1);
  }
}

.active {
  background: rgb(var(--arcoblue-1));
}
</style>
