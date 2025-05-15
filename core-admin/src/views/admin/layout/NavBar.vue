<template>
  <div class="sticky top-0 bg-white">
    <a-tabs
      v-model:active-key="currentRouter"
      type="card-gutter"
      :editable="true"
      auto-switch
      @tab-click="changeRouter"
      @delete="handleDelete"
    >
      <a-tab-pane v-for="item of store.routerList" :key="item.path" closable>
        <template #title>
          {{ t[item?.meta.title] || item?.meta.title || item?.title }}
        </template>
      </a-tab-pane>
    </a-tabs>
  </div>
</template>

<script setup lang="ts">
import router from "@/router";
import { systemStore } from "@/store/modules/system/system";
const currentRouter = ref();

const route = useRoute();
const store = systemStore();
const t = translate("菜单");
const changeRouter = (key: string) => {
  router.push(key);
};

const handleDelete = (key: number | string) => {
  if (store.routerList.length === 1) {
    return;
  }
  let delIndex = -1;
  store.routerList = store.routerList.filter((v, i) => {
    if (v.path !== key) {
      return v;
    } else {
      delIndex = i;
    }
  });
  if (delIndex > store.routerList.length - 1) {
    delIndex = store.routerList.length - 1;
  }
  let i = delIndex > 1 ? delIndex : 1;

  const lastItem = store.routerList[i];
  if (lastItem) {
    router.push(lastItem.path);
  }
};
store.routerList.forEach((v) => {
  if (v["title"]) {
    store.routerList = [];
  }
});
watch(
  () => route.path,
  () => {
    store.routerList.forEach((v) => {
      const name = route.path.split("/").pop();
      if (name?.includes(v.path)) {
        currentRouter.value = v.path;
      }
    });
  },
  {
    immediate: true,
    deep: true
  }
);
</script>

<style lang="scss" scoped>
:deep(.arco-tabs-content) {
  display: none;
}
</style>
