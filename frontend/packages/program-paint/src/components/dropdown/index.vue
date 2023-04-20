<template>
  <div class="flex justify-between w-100">
    <div class="text-12 text-999 flex flex-s">{{ title }}</div>
    <div class="x-dropdown cursor-pointer relative" v-clickoutside="close">
      <div
        class="w-100 flex justify-between align-center drop-header"
        @click="show = true"
      >
        <span class="text-12 text-333 dropdown-title" v-if="list">
          {{ currentTitle?.title }}
        </span>
        <x-icon name="caret-down-fill"></x-icon>
      </div>
      <ul v-if="show" class="dropdown-list" v-show="!!list">
        <li
          v-for="(item, key) in list"
          class="px-16 text-12"
          @click="onSelect(item, key)"
          :key="item.title"
        >
          {{ item.title }}
        </li>
      </ul>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
const emits = defineEmits(["onChange", "update:value"]);
const show = ref(false);

var currentTitle=computed(() => {
  if (!props.list) return;
  var item = props.list.find((item) => {
    if (item.value === props.value) {
      return true;
    }
  });
  return item;
});
type ListType = {
  title: string;
  value: any;
};
var props = defineProps({
  list: Array<ListType>,
  value: {
    type: [String, Number],
  },
  title: String,
});
/**
 * todo: 点击外部关闭
 *
 * */
const close = () => {
  show.value = false;
};
/**
 * todo:选择触发
 *
 * */
const onSelect = (item: ListType, index: number) => {
  show.value = false;
  emits("onChange", item.value, index);
  emits("update:value", item.value, index);
};
</script>
<script lang="ts">
export default {
  name: "x-dropdown",
};
</script>

<style lang="scss" scoped>
.x-dropdown {
  color: #777;
  width: 98px;
  font-size: 12px;
  // border-radius: $radius-small;
  height: $item-height;
  line-height: $item-height;
  border: 1px solid transparent;
  z-index: 20;
  .drop-header {
    border-bottom: 1px solid #ddd;
  }
  .dropdown-title {
    white-space: nowrap;
    text-overflow: ellipsis;
  }
  /* 下拉列表 */
  ul {
    z-index: 20;
    background-color: #111;
    border: 1px solid #eee;
    width: 160%;
    left: -40%;
    border-radius: $radius-small;
    top: calc(100% + 12px);

    li {
      color: white;
      line-height: 32px;
      &:hover {
        color: white;
        background-color: $primary;
      }
    }
  }
  select {
    border: none;
    color: #333;
    width: 80px;
    cursor: pointer;
    option {
      cursor: pointer;
      background-color: #eee !important;
    }
  }
}
.dropdown-list {
  position: absolute;
  z-index: 10;
  left: 0;
  top: 100%;
}
</style>
