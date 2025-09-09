<template>
  <div>
    <template v-for="item in data" :key="item.path">
      <!-- 通过ID隐藏易捷通 -->
      <div
        v-if="!item.hidden || (item.id === '2497' && isYJT())"
        class="p-2"
        @click.stop="selectItem(item)"
      >
        <!-- 当前展示的信息 -->
        <div class="item" :class="{ active: item.id === selected }">
          <div class="flex gap-2">
            <div class="w-[16px] h-[16px]">
              <component :is="item.meta.icon" v-if="!item.meta.icon.includes('#')"></component>
            </div>
            <span>{{ t[item.meta.title] || item.meta.title }}</span>
          </div>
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
import { userStore } from "@/store/modules/user/user";
import { isYJT } from "@/utils/system";
const t = translate("公共模块");
const selected = defineModel<string>("selected");
const store = systemStore();
const user = userStore();
defineProps<{
  data: RouterMenu[];
}>();

const selectItem = (item: RouterMenu) => {
  item.isExpand = !item.isExpand;
  selected.value = item.id;

  if (router.hasRoute(item.name)) {
    /* 用于新创建的菜单 */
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
    background: #80808023;
  }
}
.active {
  background-color: var(--primary) !important;
  color: white;
}
</style>
