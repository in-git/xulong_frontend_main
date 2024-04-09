<template>
  <div class="flex-1 library-content">
    <a-card :bordered="false" :body-style="{ padding: '12px', paddingBottom: '0' }">
      <template v-if="showLibraryForm">
        <div class="flex align-center gc-4 justify-between">
          <div class="flex gc-4">
            <a-button type="text" @click="create">Create</a-button>
            <a-divider direction="vertical"></a-divider>
            <a-button @click="getList">
              <IconRefresh />
            </a-button>
            <template v-if="selectedImages.length > 0">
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
            />
            <a-select
              v-model="query.scoped"
              :options="scopeOptions"
              style="width: 120px"
              @change="getList"
            >
            </a-select>
          </div>
          <div>
            <a-button type="primary" :disabled="selectedImages.length === 0" @click="confirm">
              Use
            </a-button>
          </div>
        </div>
        <div class="pt-12">
          <a-pagination
            show-total
            :current="query.pageNum"
            :total="query.total"
            :page-size="query.pageSize"
            @update:current="updateCurrent"
          />
        </div>
      </template>
    </a-card>
    <div class="mt-8">
      <a-card v-if="showLibraryForm" :bordered="false" :loading="loading">
        <div v-if="list.length > 0" class="flex gc-4 flex-wrap">
          <div v-for="(item, key) in list" :key="key" class="flex-item" @click="select(item)">
            <a-card
              hoverable
              :class="{ active: item.resId === libraryForm.resId }"
              :body-style="{ padding: '8px 0' }"
            >
              <template #cover>
                <div v-if="item.type === '0'" class="text-center">
                  <a-image fit="contain" :src="item.uri" width="120" height="120"> </a-image>
                </div>
                <video
                  v-else-if="item.type === '1'"
                  :src="item.uri"
                  height="120"
                  width="120"
                  muted
                  autoplay
                  controls
                ></video>
                <div v-else>
                  <IconFile />
                </div>
              </template>
              <div class="text-center pt-8" style="border-top: 1px solid #ddd">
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
import { libraryForm, resetLibraryForm, selectedImages, showLibraryForm } from "./form/data";

const bus = useEventBus("library");

const emit = defineEmits(["update:selectedList", "update:visible", "change"]);

const props = defineProps<{
  max?: number;
}>();
const query = ref<IQueryParams>({
  pageNum: 1,
  pageSize: 20,
  total: 0,
  sizeId: "",
  type: "",
  scoped: "3",
  status: "0"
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
const confirm = () => {
  const values = useCloned(selectedImages.value).cloned.value;
  emit("update:selectedList", values);
  emit("update:visible");
  emit("change", values);
  selectedImages.value = [];
};
const select = (item: Library) => {
  libraryForm.value = useCloned(item).cloned.value;

  if (!props.max) return;
  if (props.max >= selectedImages.value.length) {
    selectedImages.value.pop();
  }
  if (selectedImages.value.includes(item)) {
    selectedImages.value = selectedImages.value.filter((e) => {
      return e.resId !== item.resId;
    });
  } else {
    selectedImages.value.push(item);
  }
};

const deleteItem = async () => {
  if (libraryForm.value.resId) {
    const { msg } = await deleteLibrary([libraryForm.value.resId]);
    Message.success(msg);
    getList();
  }
};

watch(currentLibrarySize, () => {
  query.value.sizeId = currentLibrarySize.value?.sizeId;
  getList();
});
</script>

<style lang="scss" scoped>
.active {
  border: 1px solid var(--primary) !important;
}
.flex-item {
  flex-basis: 160px;
  border: 1px solid transparent;
  cursor: pointer;
}
</style>
