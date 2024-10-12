<template>
  <div class="templates">
    <a-card :title="t['模板列表']" class="head">
      <template #extra>
        <a-input-search
          v-model="query.themeName"
          allow-clear
          @search="getList"
          @keydown.enter="getList"
        />
      </template>
      <div class="flex justify-between mb-12">
        <a-pagination
          :current="query.pageNum"
          :total="query.total!"
          size="mini"
          :page-size="query.pageSize"
          @change="onPageChange"
          @page-size-change="pageSizeChange"
        />
        <a-button @click="getList">
          <IconRefresh />
        </a-button>
      </div>
      <div class="flex text-nowrap gc-8 align-center my-12">
        <div>{{ tc["分类"] }}</div>
        <a-select
          v-model="query.category"
          allow-clear
          :options="themeCategoryList"
          @change="getList"
        >
        </a-select>
      </div>
      <a-spin :loading="loading" class="w-100">
        <div class="grid grid-cols-2 gap-4">
          <a-card
            v-for="item in templateList"
            :key="item.groupId"
            hoverable
            class="image-card w-100"
            :body-style="{ padding: '0 8px' }"
            :class="{ active: currentGroup?.groupId === item.groupId }"
            @click="selectItem(item)"
          >
            <template #cover>
              <div class="text-center image">
                <a-image
                  :preview="false"
                  class="w-100"
                  alt="dessert"
                  height="100px"
                  :src="item.items[0].imgSrc"
                />
              </div>
            </template>
            <a-card-meta :title="item.name"> </a-card-meta>
          </a-card>
        </div>
      </a-spin>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { listTheme } from "@/api/service/theme/theme";
import { LcdGroup } from "@/api/service/theme/types";
import translate from "@/hook/useTranslate";
import { ref, watch, onMounted } from "vue";
import { useQuery } from "@/hook/useTableConfig";
import { Message } from "@arco-design/web-vue";
import { dispatchModal, form } from "../../data/form";
import { currentGroup, previewToggle, selectedProductIds, themeList } from "../data/data";
import { getCategoryList } from "../../../theme/data/curd";

const themeCategoryList = ref();
const t = translate("LCD设备");
const tc = translate("公共模块");
const templateList = ref<LcdGroup[]>();
const loading = ref(false);

const query = useQuery({
  queryType: "0",
  themeName: "",
  pageSize: 10
});

const getList = async () => {
  try {
    loading.value = true;
    const data = await listTheme(query.value);
    templateList.value = data.rows;
    query.value.total = data.total;
    loading.value = false;
  } catch (error) {
    loading.value = false;
  }
};

watch(dispatchModal, () => {
  if (!dispatchModal.value) return;
  query.value.resolutionId = form.value.resolutionId;
  if (currentGroup.value.groupId) {
    themeList.value = currentGroup.value.items;
  }
  getList();
});

const selectItem = async (item: LcdGroup) => {
  const target = item.items.find((e) => {
    if (e.groupsIndex === selectedProductIds.value.length) {
      return e;
    }
    return null;
  });
  if (!target) {
    Message.warning(tc.value["不能匹配"]);
    return;
  }
  themeList.value = item.items;
  currentGroup.value = item;
  // eslint-disable-next-line no-plusplus
  previewToggle.value++;
};

const onPageChange = (num: number) => {
  query.value.pageNum = num;
  getList();
};
const pageSizeChange = (size: number) => {
  query.value.pageSize = size;
  getList();
};
onMounted(async () => {
  themeCategoryList.value = await getCategoryList();
});
</script>

<style lang="scss" scoped>
.templates {
  width: 400px;
  height: 100%;
  overflow-y: auto;
  overflow-x: hidden;
}

.head {
  position: sticky;
  top: 0;
  z-index: 10;
  margin-bottom: 12px;
}

.image-card {
  margin-bottom: 8px;

  .image {
    background-color: #f8f5f6;
  }
}

.active {
  outline: 1px solid var(--primary);
}
</style>
