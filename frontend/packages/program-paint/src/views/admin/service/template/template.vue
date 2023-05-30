<template>
  <div class="p-16">
    <div class="flex justify-between">
      <div class="flex gc-4">
        <a-button size="mini" @click="addNew" type="primary">
          {{ t["新增"] }}
        </a-button>
      </div>
      <div class="flex gc-4">
        <a-popover trigger="click" position="bl">
          <a-button size="mini">
            <IconFilter></IconFilter>
          </a-button>
          <template #content>
            <a-space fill direction="vertical">
              <div class="flex align-center gc-4">
                <div class="text-nowrap">{{ t["价签尺寸"] }}</div>
                <a-select
                  style="width: 120px"
                  :options="ratioList"
                  size="mini"
                  v-model="query.templateResolution"
                  @change="getList"
                ></a-select>
              </div>
            </a-space>
          </template>
        </a-popover>

        <a-input-search
          size="mini"
          v-model="query.templateName"
          search-button
          @search="getList"
        ></a-input-search>
        <a-button size="mini" status="danger" @click="resetQuery">
          <IconRefresh />
        </a-button>
      </div>

      <InDelete @ok="delSelectItems" :disabled="selectedKeys.length <= 0" />
    </div>
    <a-divider />
    <a-table
      size="small"
      page-position="bottom"
      :bordered="{ cell: true }"
      :columns="watchColumn"
      :data="tableData"
      :scroll="{ x: '100%', y: '720px' }"
      :row-selection="{
        type: 'checkbox',
        showCheckedAll: true,
        onlyCurrent: false,
      }"
      v-model:selectedKeys="selectedKeys"
      @page-change="pageChange"
      @page-size-change="pageSizeChange"
      row-key="templateId"
      :pagination="{
        pageSize: query.pageSize,
        total: query.total,
        current: query.pageNum,
        showJumper: true,
        showPageSize: true,
        showTotal: true,
      }"
    >
      <template #index="{ rowIndex }">
        <span>{{ rowIndex + 1 }}</span>
      </template>
      <template #tooltip> </template>
      <template #imgSrc="{ record }">
        <a-image :width="100" :height="45" :src="record.imgSrc" />
      </template>
      <template #optional="{ record }">
        <div class="flex gc-4 justify-center">
          <a-button size="mini" shape="circle" @click="draw(record)">
            <icon-bg-colors />
          </a-button>
          <a-button size="mini" shape="circle" @click="editTemplate(record)">
            <IconEdit />
          </a-button>
          <InDelete
            size="mini"
            shape="circle"
            @ok="delSelectItems(record.templateId)"
          >
            <IconDelete />
          </InDelete>
        </div>
      </template>
    </a-table>

    <a-modal
      draggable
      v-model:visible="modelBox"
      :footer="false"
      :title="t['操作']"
    >
      <a-form :model="form" @submit="saveOrUpdate" auto-label-width>
        <a-form-item field="templateName" :label="t['模板名称']">
          <a-input v-model="form.templateName" />
        </a-form-item>
        <a-form-item field="templateColor" :label="t['模板颜色']">
          <a-input :model-value="t[form.templateColor]" :disabled="true" />
        </a-form-item>
        <a-form-item field="name" :label="t['价签尺寸']">
          <a-select v-model="form.templateResolution">
            <a-option v-for="item in resolutionList" :value="item.value">
              {{ item.label }}
            </a-option>
          </a-select>
        </a-form-item>
        <a-form-item>
          <a-button type="primary" html-type="submit" size="mini">
            {{ t["保存"] }}
          </a-button>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { getResolution, resolutionList } from "./data";
import { columns } from "./columns";
import { form } from "./form";
import {
  delTemplate,
  listTemplate,
  updateTemplate,
} from "@/api/service/template/template";
import { Message, SelectOptionData } from "@arco-design/web-vue";
import InDelete from "../../components/InDelete.vue";
import translate, { useTranslateTable } from "@/hook/useTranslate";
import { ITemplate } from "@/api/service/template/types";
import { IQueryParams } from "@/interface/http/IAxios";
import { listResolution } from "@/api/service/resolution/resolution";
import { getResult } from "@/utils/form";
import router from "@/router";
import { onBeforeRouteUpdate } from "vue-router";
const t = translate("模板模块");
const query = ref<IQueryParams>({
  pageSize: 10,
  pageNum: 1,
  templateName: "",
  templateResolution: "",
  total: 0,
  orderByColumn: "create_time",
  isAsc: "desc",
});
const tableData = ref();
const modelBox = ref(false);
const watchColumn = useTranslateTable("模板模块", columns);
const ratioList = ref<Array<SelectOptionData>>([]);
/*  */
function pageChange(index: number) {
  query.value.pageNum = index;
  getList();
}
/* 编辑模板 */
function editTemplate(record: ITemplate) {
  getResolution();
  form.value = record;
  modelBox.value = true;
}
/* 已经选择的值 */
const selectedKeys = ref([]);
/* 价签尺寸列表 */
listResolution().then((res) => {
  ratioList.value = res.rows.map((item) => {
    return {
      label: item.description,
      value: item.resolutionId,
    };
  });
  ratioList.value.unshift({
    label: t.value["所有"],
    value: "",
  });
});

onMounted(() => {
  getList();
});

/* 添加新的模板 */
function addNew() {
  draw();
}

/* 保存或者更新 */
async function saveOrUpdate() {
  const result = await updateTemplate(form.value);
  getResult(result, getList, form.value);
  modelBox.value = false;
}

/* 删除选中的项目 */
async function delSelectItems(id: string) {
  let list = [];
  if (!!id) {
    list = [id];
  } else {
    list = selectedKeys.value;
  }
  const result = await delTemplate(list);
  getResult(result, getList, form.value);
}


const draw = (item?: ITemplate) => {
  if (item) {
    router.replace({
      path: "/paint",
      query: {
        id: item.templateId,
      },
    });
  } else {
    router.replace({
      path: "/paint",
    });
  }
};
/**
 * todo:
 *
 * */
const pageSizeChange = (size: number) => {
  query.value.pageSize = size;
  getList();
};
/**
 * todo:重置筛选
 *
 * */
const resetQuery = () => {
  query.value = {
    pageSize: 10,
    pageNum: 1,
    templateName: "",
    templateResolution: "",
    total: 0,
    orderByColumn: "create_time",
    isAsc: "desc",
  };
  getList();
};
const getList = () => {
  listTemplate(query.value).then((res) => {
    query.value.total = res.total;
    tableData.value = res.rows;
  });
};
</script>
