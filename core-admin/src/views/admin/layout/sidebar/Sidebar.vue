<template>
  <div class="left" :class="[storeConfig.theme]">
    <div
      class="logo"
      :style="{ backgroundImage: `url(${storeConfig.logo})` }"
      v-if="storeConfig.logo"
    ></div>
    <Tree v-model:selected="selected" :data="menus"></Tree>
    <div class="px-4" v-if="userInfo.user.platform === 'YI_JIE_TONG'">
      <a href="https://pricetag.ejtjq.com/#/ad/image">LCD管理</a>
    </div>
  </div>
</template>

<script setup lang="ts">
import { menus } from "@/api/service/common";
import { RouterMenu } from "@/api/service/menu/types";
import { userStore } from "@/store/modules/user/user";
import { ref, watch } from "vue";
import { useRoute } from "vue-router";
import { storeConfig } from "../../system/system";
import Tree from "./Tree.vue";

const selected = ref("-1");
const route = useRoute();
const userInfo = userStore();
/*

完善这个方法
在 treeArray中找到 name=target的那一项，
并且返回一个完整的搜索路径：[父级,子级]

*/
function bfcTraversal(treeArray: RouterMenu[], target: string): RouterMenu[] {
  if (!treeArray || treeArray.length === 0) return [];

  // 队列中存储节点及其路径
  const queue: { node: RouterMenu; path: RouterMenu[] }[] = treeArray.map((node) => ({
    node,
    path: [node]
  }));

  while (queue.length > 0) {
    const { node, path } = queue.shift()!;
    const routerName = target.split("/").pop();
    // 使用name字段进行精确匹配
    if (node.path === routerName) {
      selected.value = node.id;
      return path;
    }
    node.isExpand = false;
    if (node.children && node.children.length > 0) {
      // 将子节点加入队列，并记录路径
      queue.push(
        ...node.children.map((child) => ({
          node: child,
          path: [...path, child]
        }))
      );
    }
  }

  return []; // 未找到匹配项
}
watch(
  () => route.path,
  () => {
    if (menus.value.length > 0) {
      const paths = bfcTraversal(menus.value, route.path);
      paths.forEach((v) => {
        v.isExpand = true;
      });
    }
  },
  {
    immediate: true
  }
);
</script>

<style lang="scss" scoped>
.left {
  overflow-y: auto;
  min-width: 300px;
}
.light {
  background: white;
  color: #000;
}
.dark {
  background: #000;
  color: white;
}
.logo {
  @apply h-[120px] bg-center;
}
</style>
