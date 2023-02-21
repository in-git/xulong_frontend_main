<template>
  <div>
    <div class="sidebar-header">
      <div class="flex border-bottom">
        <div
          class="pr-2 cursor-pointer pl-4"
          v-for="item in navList"
          :class="{ active: item.active }"
          @click="selectNav(item)"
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
import { onMounted, ref } from "vue";
const emit = defineEmits(["update:component"]);
const component = ref();
const props = defineProps({
  navList: {
    type: Array<_NavType>,
    default: [],
  },
  component: {
    type: Object,
  },
});
onMounted(() => {
  component.value = props.component;
});
const selectNav = (item: _NavType) => {
  props.navList.forEach((item) => (item.active = false));
  item.active = true;
  emit("update:component");
  component.value = item.component;
};
type _NavType = {
  title: string;
  icon?: string;
  component: any;
  active: boolean;
};
</script>

<style lang="scss" scoped>
.sidebar-header {
  white-space: nowrap;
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
