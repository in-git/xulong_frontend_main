<template>
  <div class="flex-1 library-content">
    <a-card>
      <h3>File manager</h3>
      <div v-if="showLibraryForm" class="flex align-center gc-4 mt-24 justify-between">
        <div class="flex gc-4 align-center">
          <a-button type="primary" @click="create">Create</a-button>
          <a-divider direction="vertical"></a-divider>
          <a-button @click="getList">
            <IconRefresh />
          </a-button>
          <template v-if="libraryForm.resId">
            <a-button type="text" @click="editItem">
              <IconEdit />
            </a-button>
            <InDelete @ok="deleteItem">
              <IconDelete />
            </InDelete>
          </template>
          <a-divider direction="vertical"></a-divider>
          <a-select
            v-model="query.type"
            :options="typeOptions"
            style="width: 120px"
            @change="getList"
          >
          </a-select>

          <a-select
            v-model="query.scope"
            :options="scopeOptions"
            style="width: 120px"
            @change="getList"
          >
          </a-select>
        </div>
        <a-pagination
          show-total
          :current="query.pageNum"
          :total="query.total"
          :page-size="query.pageSize"
          @update:current="updateCurrent"
        />
      </div>
    </a-card>
    <div class="mt-8">
      <a-card v-if="showLibraryForm" :bordered="false" :loading="loading">
        <div v-if="list.length > 0" class="flex gc-4 flex-wrap">
          <div v-for="(item, key) in list" :key="key" class="flex-item" @click="select(item)">
            <a-card hoverable :class="{ active: item.resId === libraryForm.resId }">
              <template #cover>
                <img height="120" :src="item.uri" style="object-fit: contain" class="p-12" />
              </template>
              <div class="text-center">
                {{ item.name }}
              </div>
            </a-card>
          </div>
        </div>
        <a-empty v-else />
      </a-card>
      <FormVue v-else></FormVue>
    </div>
  </div>
</template>

<script setup lang="ts">
import { deleteLibrary, libraryList } from "@/api/service/library/library";
import { Library } from "@/api/service/library/types";
import { scopeOptions } from "@/data/system/selection";
import { IQueryParams } from "@/interface/http/IAxios";
import InDelete from "@/views/admin/components/InDelete.vue";
import { Message } from "@arco-design/web-vue";
import { useCloned, useEventBus } from "@vueuse/core";
import { onMounted, ref, watch } from "vue";
import { currentLibrarySize } from "../sidebar/data";
import { typeOptions } from "./data";
import FormVue from "./form/Form.vue";
import { libraryForm, resetLibraryForm, showLibraryForm } from "./form/data";

const bus = useEventBus("library");
const query = ref<IQueryParams>({
  pageNum: 1,
  pageSize: 20,
  total: 0,
  sizeId: "",
  type: "",
  status: "",
  scope: "3"
});
const loading = ref(true);
const list = ref<Library[]>([]);

const getList = async () => {
  loading.value = true;
  const { rows, total } = await libraryList(query.value);
  list.value = rows;
  loading.value = false;
  query.value.total = total;
};
onMounted(() => {
  getList();
});
bus.on(() => {
  getList();
});
/*  */
const updateCurrent = (index: number) => {
  query.value.pageNum = index;
  getList();
};
const create = () => {
  resetLibraryForm();
  showLibraryForm.value = false;
};
const editItem = () => {
  showLibraryForm.value = !showLibraryForm.value;
};
const select = (item: Library) => {
  libraryForm.value = useCloned(item).cloned.value;
};

const deleteItem = async () => {
  if (!libraryForm.value.resId) return;
  const { msg } = await deleteLibrary([libraryForm.value.resId]);
  Message.success(msg);
  getList();
};

watch(currentLibrarySize, () => {
  query.value.sizeId = currentLibrarySize.value?.sizeId;
  getList();
});
</script>

<style lang="scss" scoped>
.library-content {
  min-width: 800px;
}
.active {
  border: 1px solid var(--primary) !important;
}
.flex-item {
  flex-basis: 160px;
  cursor: pointer;
}
</style>
