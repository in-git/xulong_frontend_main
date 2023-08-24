<template>
  <div>
    <div class="flex justify-between">
      <div>
        <a-button type="primary" @click="newMenu">{{ t["新增"] }}</a-button>
      </div>
      <div class="flex">
        <a-button @click="getList">
          <IconRefresh />
        </a-button>
      </div>
    </div>
    <a-divider></a-divider>
    <a-table
      :columns="watchColumn"
      :pagination="{
        pageSize: 20,
      }"
      :data="treeData"
      v-model:expandedKeys="expandedKeys"
      row-key="menuId"
    >
      <!-- <template #visible="{ record }">
        <a-radio-group v-model="record.visible" disabled>
          <a-radio value="1">否</a-radio>
          <a-radio value="0">是</a-radio>
        </a-radio-group>
      </template> -->
      <template #menuName="{ record }">
        {{ record.menuName }}
      </template>
      <template #actions="{ record }">
        <div class="flex gc-4 justify-center">
          <a-button @click="editMenu(record)" size="mini" shape="circle">
            <IconEdit />
          </a-button>
          <InDelete size="mini" shape="circle" @ok="deleteById(record.menuId)">
            <IconDelete />
          </InDelete>
        </div>
      </template>
    </a-table>

    <a-modal
      v-model:visible="formData.show"
      :title="t['操作']"
      :footer="false"
      draggable
    >
      <a-form :model="formData" @submit="save" size="mini" auto-label-width>
        <a-form-item :label="t['菜单名称']" field="menuName">
          <a-input v-model="formData.menuName" disabled></a-input>
        </a-form-item>
        <!-- <a-form-item label="父级">
          <a-tree
            :expanded-keys="[]"
            v-model="formData.parentId"
            class="w-100"
            style="height: 200px; overflow-y: auto"
            tree-checked-strategy="parent"
            :data="selectedTree"
          ></a-tree>
        </a-form-item> -->
        <!-- <a-form-item>
          <a-button @click="setParent" status="danger"> 设为根目录 </a-button>
        </a-form-item> -->
        <a-form-item field="orderNum" :label="t['排序']">
          <a-input-number v-model="formData.orderNum"></a-input-number>
        </a-form-item>
        <a-form-item :label="t['路径']" field="path">
          <a-input v-model="formData.path"></a-input>
        </a-form-item>
        <a-form-item field="component" :label="t['组件路径']">
          <a-input v-model="formData.component"></a-input>
        </a-form-item>
        <a-form-item field="icon" :label="t['图标']">
          <a-input v-model="formData.icon"></a-input>
        </a-form-item>
        <a-form-item field="visible" :label="t['是否显示']">
          <a-radio-group v-model="formData.visible">
            <a-radio value="0">{{ t["是"] }}</a-radio>
            <a-radio value="1">{{ t["否"] }}</a-radio>
          </a-radio-group>
        </a-form-item>
        <a-form-item>
          <a-button html-type="submit">{{ t["保存"] }}</a-button>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { listMenu } from "@/api/service/system/menu";
import { ref } from "vue";
import { onMounted } from "vue";
import { columns } from "./columns";
import InDelete from "../../../admin/components/InDelete.vue";
import { addMenu, delMenu, updateMenu } from "@/api/service/menu/menu";
import { getResult, resetForm } from "@/utils/form";
import { formData } from "./form";
import translate, { useTranslateTable } from "@/hook/useTranslate";
import { Message } from "@arco-design/web-vue";
/**
 * 注释:构造递归结构
 *
 * */
const watchColumn = useTranslateTable("菜单管理", columns);
const t = translate("菜单管理");
const td = translate("菜单");
const treeData = ref();
const selectedTree = ref();
const expandedKeys = ref([]);
function buildTree(data: Array<any>, parentId = "0") {
  const result = [];
  for (const item of data) {
    if (item.parentId === parentId) {
      // item.menuName
      item.menuName = td.value[item.menuName] || "1";
      item.children = buildTree(data, item.menuId);
      if (item.children.length === 0) {
        delete item.children;
      }
      result.push(item);
    }
  }
  return result;
}

const setParent = () => {
  formData.value.parentId = "0";
  Message.success("success");
};
/**
 * 注释: 获取列表
 *
 * */
const getList = () => {
  listMenu().then((res) => {
    // selectedTree.value = res.data;
    treeData.value = buildTree(res.data);

    function build(data: Array<any>, parentId = "0") {
      const result = [];
      for (const item of data) {
        if (item.parentId === parentId) {
          item.children = build(data, item.menuId);
          if (item.children.length === 0) {
            delete item.children;
          }
          result.push({
            key: item.menuId,
            title: item.menuName,
            children: item.children,
          });
        }
      }
      return result;
    }

    selectedTree.value = build(res.data);
    // selectedTree.value = buildTree(res.data);
  });
};

const deleteById = async (id: string) => {
  if (id) {
    const result = await delMenu([id]);
    getResult(result, getList, null);
  }
};
onMounted(() => {
  getList();
});

/**
 * 注释: 新的菜单
 *
 * */
const editMenu = (item: any) => {
  formData.value = {
    ...item,
  };
  formData.value.show = true;
};

/**
 * 注释: 新的菜单
 *
 * */
const newMenu = () => {
  resetForm(formData.value);
  formData.value.visible = "0";
  formData.value.menuType = "C";
  formData.value.parentId = "0";
  formData.value.show = true;
};

/**
 * 注释: 保存
 *
 * */
const save = async () => {
  let result = null;
  if (formData.value.menuId) {
    result = await updateMenu(formData.value);
  } else {
    result = await addMenu(formData.value);
  }
  getResult(result, getList, formData.value);
};
</script>
