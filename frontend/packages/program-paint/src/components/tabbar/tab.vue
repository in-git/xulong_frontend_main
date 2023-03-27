<template>
  <div class="x-tab" ref="tab">
    <ul class="text-14 table-title flex">
      <li
        v-for="(item, k) in data"
        :class="[{ active: index == k }, 'px-16']"
        @click="selectItem(item, k)"
      >
        {{ item.title }}
      </li>
    </ul>
    <slot></slot>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
var tab = ref();
const emit = defineEmits(["update:index"]);
var props = defineProps({
  index: Number,
  data: Array as any,
});
function selectItem(item: any, index: number) {
  toggleTab(index)
  emit("update:index", index);
}
onMounted(() => {
  toggleTab(props.index as number);
});

function toggleTab(index: number) {
  var el = tab.value as HTMLElement;
  var tabs = el.querySelectorAll("[data-tab]");
  var els = Array.from(tabs) as Array<HTMLElement>;

  els.forEach((ele: any, i) => {
    ele.style.display = "none";
  });
  els[index].style.display = "initial";
}
</script>
<script lang="ts">
export default {
  name: "x-tab",
};
</script>

<style lang="scss" scoped>
.x-tab {
  border-bottom: 1px solid transparent;

  li {
    height: $item-height;
    line-height: $item-height;
    cursor: pointer;
    color: #999;
  }
  .table-title {
    border-bottom: 1px solid #eee;
  }
  li.active {
    border-bottom: 1px solid $primary;
    color: $primary;
  }
}
</style>
