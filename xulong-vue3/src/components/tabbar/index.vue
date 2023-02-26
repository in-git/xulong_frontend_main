<template>
  <div>
    <div class="sidebar-header">
      <div class="flex border-bottom" @drop="onDrop" @dragover="cancelEvent">
        <div
          draggable="true"
          class="pr-2 cursor-pointer pl-4"
          v-for="(item, k) in navList"
          :class="{ active: k == index }"
          @click="selectNav(item, k)"
          @dragstart="dragstart(item, k)"
          :key="k"
        >
          {{ item.title }}
        </div>
      </div>
      <component class="mt-2 h-100" :is="component"></component>
    </div>
  </div>
</template>

<script lang="ts">
/**
 * todo:
 *
 * */
export default {
  name: "x-tabbar",
};
</script>
<script setup lang="ts">
import { INavType } from "@/interface/component/ITabbar";
import { defineAsyncComponent, markRaw, onMounted, ref } from "vue";
/* 缓存传进来的值 */
/* 确定删除 */
const emit = defineEmits([
  "update:index",
  "onDelete",
  "onAdd",
  "update:navList",
]);
function cancelEvent(e: DragEvent) {
  e.preventDefault();
}
/**
 * todo: 拖拽开始
 *
 * */
function dragstart(item: INavType, index: number) {
  const e = event as DragEvent;
  e.dataTransfer?.setData("nav-item", JSON.stringify(item));
  emit("onDelete", item, index);
}

/**
 * todo: 放下，执行添加操作
 * 并且删除一个节点
 *
 * */
function onDrop() {
  const e = event as DragEvent;
  if (!e.dataTransfer) return;
  var item = JSON.parse(e.dataTransfer.getData("nav-item"));
  emit("onAdd", item);
}
const component = ref();
const props = defineProps({
  navList: {
    type: Array<INavType>,
    default: [],
  },
  component: {
    type: Object,
  },
  index: {
    type: Number,
    default: 0,
  },
});
onMounted(() => {
  var componentPath = props.navList[props.index].component;
  component.value = markRaw(
    defineAsyncComponent(() => import("../../modules/" + componentPath))
  );
});
const selectNav = (item: INavType, k: number) => {
  emit("update:index", k);
  component.value = markRaw(
    defineAsyncComponent(() => import("../../modules/" + item.component))
  );
};
</script>

<style lang="scss" scoped>
.sidebar-header {
  line-height: $line-height;

  min-width: 180px;
  white-space: nowrap;
  .border-bottom {
    border-bottom: 1px solid #eee;
  }
}
.active {
  border: none;
  border-bottom: 1px solid $primary;
  font-weight: 600;
}
</style>
