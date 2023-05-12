<template>
  <div class="p-16">
    <div class="flex justify-between">
      <div>
        <a-button type="primary" @click="newMenu">新增</a-button>
      </div>
      <div class="flex">
        <a-button @click="getList">
          <IconRefresh />
        </a-button>
      </div>
    </div>
    <a-divider></a-divider>
    <a-table
      :columns="initColums()"
      :data="treeData"
      v-model:expandedKeys="expandedKeys"
      row-key="menuId"
    >
      <template #actions="{ record }">
        <div class="flex gc-4">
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
      title="操作"
      :footer="false"
      draggable
    >
      <a-form :model="formData" @submit="save" size="mini">
        <a-form-item label="菜单名">
          <a-input v-model="formData.menuName"></a-input>
        </a-form-item>
        <a-form-item label="显示顺序">
          <a-input v-model="formData.orderNum"></a-input>
        </a-form-item>
        <a-form-item label="路由地址">
          <a-input v-model="formData.path"></a-input>
        </a-form-item>
        <a-form-item label="组件路径">
          <a-input v-model="formData.component"></a-input>
        </a-form-item>
        <a-form-item label="是否显示">
          <a-radio-group v-model="formData.visible">
            <a-radio value="0">是</a-radio>
            <a-radio value="1">否</a-radio>
          </a-radio-group>
        </a-form-item>
        <a-form-item>
          <a-button html-type="submit">保存</a-button>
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
import { delMenu, updateMenu } from "@/api/service/menu/menu";
import { getResult, resetForm } from "@/utils/form";
import useTableConfig from "@/hook/useTableConfig";
import { formData } from "./form";
import { formModal } from "../resolution/form";
/**
 * todo:构造递归结构
 *
 * */
const { initColums } = useTableConfig(columns);
const treeData = ref();
const expandedKeys = ref([]);
function buildTree(data: Array<any>, parentId = "0") {
  const result = [];
  for (const item of data) {
    if (item.parentId === parentId) {
      item.children = buildTree(data, item.menuId);
      if (item.children.length === 0) {
        delete item.children;
      }
      result.push(item);
    }
  }
  return result;
}
/**
 * todo: 获取列表
 *
 * */
const getList = () => {
  listMenu().then((res) => {
    const result = buildTree(res.data);
    treeData.value = result;
  });
};
/**
 * todo:
 *
 * */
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
 * todo: 新的菜单
 *
 * */
const editMenu = (item: any) => {
  console.log(item);

  formData.value = {
    ...item,
  };
  formData.value.show = true;
};

/**
 * todo: 新的菜单
 *
 * */
const newMenu = () => {
  resetForm(formData.value);
  formData.value.show = true;
};
/**
 * todo: 保存
 *
 * */
const save = async () => {
  const result = await updateMenu(formData.value);
  getResult(result, getList, formData.value);
};
</script>

<style lang="scss" scoped></style>
