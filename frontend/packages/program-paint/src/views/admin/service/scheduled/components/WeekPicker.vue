<template>
  <div class="weekpick gc-4 w-100">
    <div
      class="week flex flex-s flex-wrap text-999"
      :class="{ active: selectedKeys.has(item.value) }"
      v-for="item in weeks"
      :key="item.value"
      @click="selectItem(item.value)"
    >
      {{ item.lable }}
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, watch } from "vue";
var props = defineProps<{
  modelValue: any[];
}>();
const selectedKeys = ref(new Set());
const emit = defineEmits(["update:modelValue"]);

watch(
  props,
  () => {
    selectedKeys.value.clear()
    console.log(props.modelValue);
    props.modelValue.forEach((item: string) => {
      if (typeof item === "string") return;
      selectedKeys.value.add(item);
    });
  },
  {
    deep: true,
    immediate: true,
  }
);
const selectItem = (week: number) => {
  if (selectedKeys.value.has(week)) {
    selectedKeys.value.delete(week);
  } else {
    selectedKeys.value.add(week);
  }
  emit("update:modelValue", Array.from(selectedKeys.value));
};
const weeks = ref([
  {
    lable: "一",
    value: 1,
  },
  {
    lable: "二",
    value: 2,
  },
  {
    lable: "三",
    value: 3,
  },
  {
    lable: "四",
    value: 4,
  },
  {
    lable: "五",
    value: 5,
  },
  {
    lable: "六",
    value: 6,
  },
  {
    lable: "日",
    value: 7,
  },
]);
</script>

<style lang="scss" scoped>
.weekpick {
  display: flex;
  width: 100%;
  .week {
    width: 50px;
    height: 50px;
    border: 1px solid #aaa;
    border-radius: 4px;
    cursor: pointer;
  }
  .active {
    background-color: $primary;
    color: white;
    border: 1px solid $primary;
  }
}
</style>
