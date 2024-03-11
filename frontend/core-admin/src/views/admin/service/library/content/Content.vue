<template>
  <div class="flex-1 library-content">
    <a-card class="mb-8" :bordered="false">
      <h3 class="mb-24">File manager</h3>
      <div class="flex align-center gc-4">
        <a-button type="primary" @click="showLibraryForm = false">Create</a-button>
        <a-divider direction="vertical"></a-divider>
        <template v-if="libraryForm.resId">
          <a-button type="text" @click="editItem">
            <IconEdit />
          </a-button>
          <a-button type="text" status="danger">
            <IconDelete />
          </a-button>
        </template>
      </div>
    </a-card>
    <a-card v-if="showLibraryForm" :bordered="false">
      <div class="flex gc-4 flex-wrap">
        <div v-for="(item, key) in list" :key="key" class="flex-item" @click="select(item)">
          <a-card hoverable :class="{ active: item.resId === libraryForm.resId }">
            <template #cover>
              <img height="120" :src="item.uri" style="object-fit: contain" class="p-12" />
            </template>
            <div class="text-center">
              {{ item.name }}
              <div>
                {{ item.sizeId }}
              </div>
            </div>
          </a-card>
        </div>
      </div>
    </a-card>
    <FormVue v-else></FormVue>
  </div>
</template>

<script setup lang="ts">
import { libraryList } from "@/api/service/library/library";
import { Library } from "@/api/service/library/types";
import { onMounted, ref } from "vue";
import FormVue from "./form/Form.vue";
import { libraryForm, showLibraryForm } from "./form/data";

const list = ref<Library[]>([]);
const getList = async () => {
  const { rows } = await libraryList();
  list.value = rows;
};
onMounted(() => {
  getList();
});
const editItem = () => {
  showLibraryForm.value = !showLibraryForm.value;
};
const select = (item: Library) => {
  libraryForm.value = item;
};
</script>

<style lang="scss" scoped>
.library-content {
  min-width: 800px;
}
.active {
  border: 1px solid var(--primary) !important;
}
.flex-item {
  flex-basis: 100px;
  cursor: pointer;
}
</style>
