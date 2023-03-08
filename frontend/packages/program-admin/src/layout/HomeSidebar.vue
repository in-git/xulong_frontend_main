<template>
  <div class="home-sidebar py-8 flex justify-between flex-col">
    <div class="sidebar-top flex flex-col align-center gr-4">
      <div class="text-16 text-bold px-4 text-center">公司名字</div>
      <!-- <div class="avatar"></div> -->
      <a-tag type="primary">总店</a-tag>
      <div class="text-999">Lorem ipsum dolor, siicing</div>
    </div>
    <a-divider></a-divider>
    <div class="flex-1 px-4 navlist">
      <NavTree v-model:active="active" :data="comNav"  />
    </div>
    <div class="px-4 paint-info p-4 flex flex-col">
      <h3 class="text-white">模板绘制</h3>
      <div class="flex-1 text-999">Lorem ipsum dolor sit amet, consectetur</div>
      <a-button type="primary" block>立即前往</a-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { getRouters } from "@/api/service/user";
import { uuid } from "@/utils/utils";
import NavTree from "@/views/components/nav-tree/NavTree.vue";
function treeToArray(tree: Array<any>) {
  let res: Array<any> = [];
  for (const item of tree) {
    const { children, ...i } = item;
    if (children && children.length) {
      res = res.concat(treeToArray(children));
    }
    res.push(i);
  }
  return res;
}
/**
 * todo: 处理树形结构,如果目录下没有
 *
 * */

const active = ref("");
const treeSet = (arr: Array<any>) => {
  return arr.filter((item) => {
    if (item.path == "/") {
      item.meta = item.children[0].meta;
    }
    if (item.children) {
      treeSet(item.children);
    }
    if (!item.hidden) return item;
  });
};
var navList = ref([] as Array<any>);
const comNav = computed(() => {
  return treeSet(navList.value).filter((e) => {
    return e;
  });
});
onMounted(async () => {
  var routers = await getRouters();
  navList.value = routers.data;
});
</script>

<style lang="scss" scoped>
.home-sidebar {
  .paint-info {
    background-color: #e2e2e2b9;
    width: 80%;
    height: 200px;
    margin: auto;
    background-color: #414141;
    border-radius: $radius-lg;
  }
  .navlist {
    overflow-y: auto;
    &::-webkit-scrollbar {
      display: none;
    }
  }
  width: 260px;
  height: 100%;
  background-color: $dark;
  border-radius: $radius-lg;
  color: white;
  .avatar {
    width: 64px;
    height: 64px;
    background-color: #999;
    border-radius: 50%;
  }
}
</style>
