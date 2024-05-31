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
        v-for="item of routerList"
        :key="item.key"
        closable
        :title="tc[item.title] || item.title"
      >
      </a-tab-pane>
    </a-tabs>
  </div>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import { useCloned } from "@vueuse/core";
import { changeRouter, currentRouter, routerList } from "./data";

const tc = translate("菜单");
const handleDelete = (key: number | string) => {
  if (routerList.value.length === 1) {
    return;
  }

  routerList.value = routerList.value.filter((e, i) => {
    return e.key !== key;
  });
  // eslint-disable-next-line prefer-destructuring
  currentRouter.value = useCloned(routerList.value[0]).cloned.value;
  changeRouter(currentRouter.value?.key);
};
</script>

<style lang="scss" scoped>
:deep(.arco-tabs-content) {
  display: none;
}
</style>
