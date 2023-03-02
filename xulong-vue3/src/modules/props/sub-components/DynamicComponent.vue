<template>
  <div>
    <component :is="currentComponent?.component"></component>
  </div>
</template>

<script setup lang="ts">
import { currentShape } from "@/store/static/shapes";
import { computed, defineAsyncComponent, markRaw, ref } from "vue";
import { getFileName } from "@/utils/reg";

// 批量导入组件,必须以类型+config命名
const components = import.meta.glob("./**.vue");
var componentList = ref([] as Array<any>);
for (const [key, value] of Object.entries(components)) {
  componentList.value.push({
    type: getFileName(key).toLowerCase().replace("config", ""),
    component: markRaw(defineAsyncComponent(value as any)),
  });
}
const component = ref();
const currentComponent = computed(() => {
  return componentList.value.find((com: any) => {
    if (currentShape.value.type.replace("d-","") == com.type) {
      return com;
    }
  });
});
</script>

<style lang="scss" scoped></style>
