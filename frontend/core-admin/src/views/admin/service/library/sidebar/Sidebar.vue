<template>
  <div class="material-sidebar">
    <div>
      <a-card title="分类" :bordered="false">
        <a-menu :selected-keys="currentLibrarySize">
          <a-menu-item v-for="item in list" :key="item.sizeId">{{ item.sizeDesc }}</a-menu-item>
        </a-menu>
      </a-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { librarySizeList } from "@/api/service/library/size";
import { LibrarySize } from "@/api/service/library/types";
import { onMounted, ref } from "vue";
import { currentLibrarySize } from "./data";

const list = ref<LibrarySize[]>([]);

const getList = () => {
  librarySizeList().then((res) => {
    list.value = res.rows;
    currentLibrarySize.value = [list.value[0]?.sizeId || ""];
  });
};

onMounted(() => {
  getList();
});
</script>

<style lang="scss" scoped>
.material-sidebar {
  flex-basis: 320px;
  background: var(--color-neutral-2);
  border-radius: 4px;
  border: 1px solid #eee;
  .folder-head {
    line-height: 32px;
    border-bottom: 1px solid #eee;
    background-color: var(--color-neutral-1);
  }
}
</style>
