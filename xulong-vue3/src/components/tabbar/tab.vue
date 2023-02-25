<template>
  <div class="x-tab">
    <ul class="text-14 table-title flex">
      <li
        v-for="(item, k) in data"
        :class="[{ active: active == k }, 'px-2']"
        @click="selectItem(item, k)"
      >
        {{ item.title }}
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue";

var props = defineProps({
  index: Number,
  data: Array as any,
});
const active = ref(0);
function selectItem(item: any, index: number) {
  active.value = index;
  var dom = document.getElementById(item.id);
  if (!dom) return;
  dom.scrollIntoView();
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
