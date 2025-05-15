<template>
  <div>
    <template v-for="item in data" :key="item.path">
      <div v-if="!item.hidden" class="p-2" @click.stop="selectItem(item)">
        <!-- 当前展示的信息 -->
        <div class="item" :class="{ active: item.id === selected }">
          <span>{{ t[item.meta.title] || item.meta.title }}</span>
          <span class="cursor-pointer" v-if="allowExpand(item)">
            {{ !item.isExpand ? "+" : "-" }}
          </span>
        </div>
        <!-- 子级 -->
        <div v-if="item.isExpand">
          <Tree
            v-if="allowExpand(item)"
            :data="item.children!"
            class="ml-4"
            v-model:selected="selected"
          ></Tree>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { RouterMenu } from "@/api/service/menu/types";
import router from "@/router";
import { systemStore } from "@/store/modules/system/system";
const t = translate("菜单");
const selected = defineModel<string>("selected");
const store = systemStore();
defineProps<{
  data: RouterMenu[];
}>();

const selectItem = (item: RouterMenu) => {
  item.isExpand = !item.isExpand;
  selected.value = item.id;

  if (router.hasRoute(item.name)) {
    const isExist = store.routerList.find((v) => {
      if (v.id === item.id) {
        return v;
      }
    });
    if (!isExist) {
      store.routerList.push(item);
    }

    router.push({
      name: item.name
    });
  }
};

const allowExpand = (item: RouterMenu) => item.children && item.children.length > 0;
</script>

<style lang="scss" scoped>
.item {
  @apply flex justify-between py-1 px-2  cursor-pointer;
  &:hover {
    background: #332d2dee;
  }
}
.active {
  background-color: var(--primary) !important;
  color: white;
}
</style>
