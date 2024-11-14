<template>
  <div v-if="currentRouter">
    <a-tabs
      v-model:active-key="currentRouter.key"
      type="card-gutter"
      :editable="true"
      auto-switch
      @tab-click="changeRouter"
      @delete="handleDelete"
    >
      <a-tab-pane
        v-for="item of store.$state.routerList"
        :key="item.key"
        closable
        :title="tc[item.title] || item.title"
      >
      </a-tab-pane>
    </a-tabs>
  </div>
</template>

<script setup lang="ts">
import { useCloned } from "@vueuse/core";
import { changeRouter, currentRouter } from "./data";
import { systemStore } from "@/store/modules/system/system";

const store = systemStore();
const tc = translate("菜单");
const handleDelete = (key: number | string) => {
  if (store.$state.routerList.length === 1) {
    return;
  }

  store.$state.routerList = store.$state.routerList.filter((e: any) => {
    return e.key !== key;
  });
  // eslint-disable-next-line prefer-destructuring
  currentRouter.value = useCloned(store.$state.routerList[0]).cloned.value;
  changeRouter(currentRouter.value?.key);
};
</script>

<style lang="scss" scoped>
:deep(.arco-tabs-content) {
  display: none;
}
</style>
