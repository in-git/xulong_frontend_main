<template>
  <div class="x-dropdown cursor-pointer px-1 relative" v-clickoutside="close">
    <div class="w-100 flex justify-between px-1 align-center" @click="show = true">
      <span class="text-12 text-333 dropdown-title">{{ comTitle }}</span>
      <x-icon name="caret-down-fill"></x-icon>
    </div>
    <ul v-if="show" class="dropdown-list" v-show="!!list">
      <li v-for="item in list" class="px-2" @click="onSelect(item)">
        {{ item.title }}
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
const emits = defineEmits(["onChange", "update:value"]);
const show = ref(false);
type ListType = {
  title: string;
  value: any;
};
var props = defineProps({
  list: Array<ListType>,
  value: {
    type: [String, Number],
  },
});
/**
 * todo: 点击外部关闭
 *
 * */
const close = () => {
  show.value = false;
};
const comTitle = computed(() => {
  console.log(props.value);
  if (!props.list || props.value === undefined) {
    return "未选择";
  }
  return props.list.find((e) => {
    if (e.value == props.value) {
      return e;
    }
  })?.title;
});
/**
 * todo:选择触发
 *
 * */
const onSelect = (item: ListType) => {
  show.value = false;
  emits("onChange", item.value);
  emits("update:value", item.value);
};
</script>
<script lang="ts">
export default {
  name: "x-dropdown",
};
</script>

<style lang="scss" scoped>
.x-dropdown {
  display: inline-block;
  color: #333;
  width: 120px;
  border: 1px solid transparent;
  border-radius: $radius-small;
  height: 32px;
  line-height: 32px;
  .dropdown-title {
    white-space: nowrap;
    text-overflow: ellipsis;
  }
  /* 下拉列表 */
  ul {
    background-color: #111;
    border: 1px solid #eee;
    width: 160%;
    left: 0%;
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
  &:hover {
    border: 1px solid #eee;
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
  left: 0;
  top: 100%;
}
</style>
