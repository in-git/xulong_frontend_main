<template>
  <div class="sidebar-header">
    <div
      class="flex border-bottom"
      @drop="onDrop"
      @dragover="cancelEvent"
      @dragenter="dragActive = true"
      @dragleave="dragActive = false"
      :class="{ 'drag-active': dragActive }"
    >
      <div
        :draggable="navList.length > 1"
        class="px-16 cursor-pointer"
        v-for="(item, k) in navList"
        :class="{ active: item.component == component }"
        @click="selectNav(item, k)"
        @dragstart="dragstart(item, k)"
        :data-id="item.id"
        :key="k"
      >
        {{ item.title }}
      </div>
    </div>
    <component class="mt-8 h-100" :is="currentComponent"></component>
  </div>
</template>

<script setup lang="ts">
/**
 * todo: 有逻辑待处理,当拖拽完成后，需要将当前组件面板更新到剩下的那个组件
 *
 * */
import { INavType } from "@/interface/component/ITabbar";
import { markRaw, onMounted, onUpdated, ref } from "vue";
import SidebarLayer from "@/views/paint/modules/sidebar/SidebarLayer.vue";
import SidebarAsstes from "@/views/paint/modules/sidebar/SidebarAsstes.vue";
import DynamicShapeContainer from "@/views/paint/modules/sidebar/DynamicShapeContainer.vue";
import StageConfig from "@/views/paint/modules/props/StageConfig.vue";
import PropsConfig from "@/views/paint/modules/props/PropsConfig.vue";
let componentsMap: any = {
  SidebarLayer,
  SidebarAsstes,
  DynamicShapeContainer,
  StageConfig,
  PropsConfig,
};
const dragActive = ref(false);
const currentComponent = ref();
/* 缓存传进来的值 */
/* 确定删除 */
const emit = defineEmits([
  "update:index",
  "onDelete",
  "onChange",
  "onAdd",
  "onInterchange",
  "update:navList",
]);
function cancelEvent(e: DragEvent) {
  dragActive.value = true;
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
 * 如果是同一个数组的话就交换位置
 *
 * */
function onDrop() {
  dragActive.value = false;
  const e = event as DragEvent;
  var target = e.target as HTMLElement;
  var dropItemId = target.getAttribute("data-id");
  if (!e.dataTransfer) return;
  var item = JSON.parse(e.dataTransfer.getData("nav-item"));
  var isExist = props.navList.findIndex((e: any) => {
    return e.id === item.id;
  });
  if (isExist > -1) {
    emit("onInterchange", dropItemId, item.id);
    return;
  } else {
  }
  emit("onAdd", item);
}
const props = defineProps({
  navList: {
    type: Array<INavType>,
    default: [],
  },
  component: {
    type: String,
  },
  index: {
    type: Number,
    default: 0,
  },
});
onUpdated(() => {
  if (props.component) {
    currentComponent.value = markRaw(componentsMap[props.component]);
  }
});
const selectNav = (item: INavType, k: number) => {
  emit("update:index", k);
  emit("onChange", k);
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
.drag-active {
  background-color: $success;
  color: white;
}
</style>
<script lang="ts">
export default {
  name: "x-tabbar",
};
</script>
