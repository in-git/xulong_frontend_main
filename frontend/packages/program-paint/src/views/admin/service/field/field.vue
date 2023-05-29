<template>
  <div class="p-16">
    <div class="flex justify-between">
      <a-button size="mini" @click="addNew" type="primary">
        {{ t["新增"] }}
      </a-button>
      <div class="flex gc-4">
        <a-popover trigger="click" position="bl">
          <a-button size="mini">
            <IconFilter />
          </a-button>
          <template #content>
            <div class="flex align-center gc-4">
              <div>{{ t["使用状态"] }}</div>
              <a-radio-group
                size="small"
                v-model="query.status"
                @change="getList"
              >
                <a-radio value="">{{ t["所有"] }}</a-radio>
                <a-radio value="0">{{ t["正常"] }}</a-radio>
                <a-radio value="1">{{ t["停用"] }}</a-radio>
              </a-radio-group>
            </div>
          </template>
        </a-popover>
        <a-input-search
          v-model="query.fieldName"
          search-button
          size="mini"
          @search="getList"
        ></a-input-search>
        <a-button size="mini" status="danger" @click="resetQuery">
          <IconRefresh />
        </a-button>
      </div>
      <InDelete @ok="delByIds" :disabled="selectedKeys.length <= 0" />
    </div>
    <a-divider></a-divider>
    <a-table
      v-bind="comTableConfig"
      page-position="bottom"
      :bordered="{ cell: true }"
      :columns="watchColumn"
      :data="tableData"
      :row-selection="rowSelection"
      v-model:selectedKeys="selectedKeys"
      @page-change="pageChange"
      :scroll="{ x: '100%', y: '720px' }"
      @page-size-change="pageSizeChange"
      row-key="fieldId"
      :pagination="{
        pageSize: query.pageSize,
        total: query.total,
        current: query.pageNum,
        showJumper: true,
        showPageSize: true,
        showTotal:true,
      }"
    >
      <template #fieldName="{ record }">
        <span v-if="record.isDel === 'N'">
          {{ tm[record.fieldName] }}
        </span>
        <span v-else>
          {{ record.fieldName }}
        </span>
      </template>
      <template #status="{ record }">
        <a-tag>{{ getBoolean(record.status) }}</a-tag>
      </template>
      <template #optional="{ record }">
        <a-space>
          <a-button
            size="mini"
            @click="editItem(record)"
            :disabled="record.isDel === 'N'"
            shape="circle"
            ><IconEdit />
          </a-button>
          <InDelete
            :disabled="record.isDel === 'N'"
            @ok="delByIds(record.fieldId)"
            shape="circle"
            size="mini"
          >
            <IconDelete />
          </InDelete>
        </a-space>
      </template>
    </a-table>
    <a-modal
      v-model:visible="form.modal"
      :draggable="true"
      :title="tc['操作']"
      :footer="false"
      :mask-closable="false"
    >
      <a-form
        :model="form"
        @submit="submit"
        size="small"
        :wrapper-col-props="{ span: 16 }"
        :label-col-props="{ span: 8 }"
      >
        <a-form-item
          field="fieldCode"
          :rules="{ required: true, message: tc['校验失败'] }"
          :label="t['字段代码']"
        >
          <a-input
            allow-clear
            :max-length="18"
            v-model="form.fieldCode"
            show-word-limit
          />
        </a-form-item>
        <a-form-item
          field="fieldName"
          :rules="{ required: true, message: tc['校验失败'] }"
          :label="t['字段名']"
        >
          <a-input
            allow-clear
            :max-length="18"
            v-model="form.fieldName"
            show-word-limit
          />
        </a-form-item>
        <a-form-item
          field="fieldName"
          :rules="{ required: true, message: tc['校验失败'] }"
          :label="t['使用状态']"
        >
          <a-radio-group v-model="form.status">
            <a-radio value="0">{{ t["是"] }}</a-radio>
            <a-radio value="1">{{ t["否"] }}</a-radio>
          </a-radio-group>
        </a-form-item>
        <a-form-item>
          <a-button size="mini" type="primary" html-type="submit">
            {{ t["保存"] }}
          </a-button>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import useTableConfig from "@/hook/useTableConfig";
import { Message } from "@arco-design/web-vue";
import { onMounted, ref } from "vue";
import InDelete from "../../components/InDelete.vue";
import { columns } from "./columns";
import {
  addField,
  delField,
  listField,
  updateField,
} from "@/api/service/field/field";
import translate, { useTranslateTable } from "@/hook/useTranslate";
import { form } from "./form";
import { Field } from "@/api/service/field/type";
import { getResult, resetForm } from "@/utils/form";
import { getBoolean } from "@/data/system/status";
const watchColumn = useTranslateTable("商品字段", columns);
const t = translate("商品字段");
const tm = translate("商品信息");
const tc = translate("公共模块");
const { rowSelection, selectedKeys, comTableConfig } = useTableConfig(columns);
const tableData = ref([] as Array<Field>);
const query = ref({
  orderByColumn: "create_time",
  pageNum: 1,
  pageSize: 10,
  total: 0,
  isAsc: "desc",
  status: "",
  fieldName: "",
});

function getList() {
  listField(query.value).then((res) => {
    tableData.value = res.rows;
    query.value.total = res.total;
  });
}
onMounted(() => {
  getList();
});
function pageChange(index: number) {
  query.value.pageNum = index;
  getList();
}

async function delByIds(id: string) {
  let ids = [];
  if (id) {
    ids = [id];
  } else {
    ids = selectedKeys.value;
  }
  const result = await delField(ids);
  getResult(result, getList, form.value);
}

/**
 * todo: 更改页数
 *
 * */
const pageSizeChange = (size:number)=>{
  console.log("run",size);
  query.value.pageSize=size
  getList()

}
/**
 * todo: 获取状态
 *
 * */

function success(msg: string) {
  Message.success(msg);
  getList();
  resetForm(form.value);
}
/**
 * todo:
 *
 * */
const addNew = () => {
  resetForm(form.value);
  form.value.modal = true;
};

/**
 * todo:保存
 *
 * */
const submit = async (validate: any) => {
  if (!validate.errors) {
    if (!form.value.fieldId) {
      const res = await addField(form.value);
      success(res.msg);
    } else {
      const res = await updateField(form.value);
      success(res.msg);
    }
  }
};
/**
 * todo:重置筛选
 *
 * */
const resetQuery = () => {
  query.value = {
    orderByColumn: "create_time",
    pageNum: 1,
    pageSize: 10,
    total: 0,
    isAsc: "desc",
    status: "",
    fieldName: "",
  };
  selectedKeys.value = [];
};
/**
 * todo: 编辑
 *
 * */
const editItem = (item: Field) => {
  form.value = {
    ...item,
    modal: true,
  };
};
</script>
