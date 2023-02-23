<template>
  <div >
    <div class="sidebar-header">
      <div class="flex border-bottom">
        <div
          class="pr-2 cursor-pointer pl-4"
          v-for="(item, k) in navList"
          :class="{ active: item.active }"
          @click="selectNav(item, k)"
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
import { onMounted, ref } from "vue";
const emit = defineEmits(["update:index"]);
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
  component.value = props.navList[props.index].component;
});
const selectNav = (item: INavType, k: number) => {
  props.navList.forEach((item) => (item.active = false));
  item.active = true;
  emit("update:index", k);
  component.value = item.component;
};
</script>

<style lang="scss" scoped>
.sidebar-header {
  line-height: $line-height;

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
