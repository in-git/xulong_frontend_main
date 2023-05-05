<template>
  <div>
    <a-table
      :columns="columns"
      :data="treeData"
      v-model:expandedKeys="expandedKeys"
      row-key="menuId"
    >
      <template #actions>
        <InDelete size="mini" shape="circle">
          <IconDelete />
        </InDelete>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { listMenu } from "@/api/service/system/menu";
import { ref } from "vue";
import { onMounted } from "vue";
import { columns } from "./columns";
import InDelete from "../../../admin/components/InDelete.vue";
/**
 * todo:构造递归结构
 *
 * */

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
    console.log(result);
    treeData.value = result;
  });
};

onMounted(() => {
  getList();
});
</script>

<style lang="scss" scoped></style>
