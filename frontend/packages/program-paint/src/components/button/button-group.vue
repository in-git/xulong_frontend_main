<template>
  <div class="x-button-group-container">
    <div class="text-12 text-999">{{ title }}</div>
    <div class="x-button-group inline-flex">
      <div
        v-for="item,k in data"
        :key="k"
        class="text-12 group-button"
        :class="{active:item.value ==active}"
        @click="onSelect(item)"
      >{{ item.title }}</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue";
const emits = defineEmits(["update:active", "onSelect"]);
var props = defineProps({
  data: Array as any,
  active: [Number,String,Object],
  title:String
});

function onSelect(item: any) {
  emits("onSelect", item.value);
  emits("update:active", item.value);
}
</script>
<script  lang="ts">
export default {
  name: "x-button-group",
};
</script>

<style lang="scss" scoped>
.x-button-group-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.x-button-group {
  font-size: 12px;
  border: 1px solid #eee;
  div.active {
    background-color: $primary;
    color: white;
  }
  .group-button {
    &:first-child {
      border-left: none;
    }
    line-height: 24px;
    text-align: center;
    padding: 0 16px;
    cursor: pointer;
    border-left: 1px solid #eee;
  }
  overflow: hidden;
  border-radius: $radius-small;
}
</style>