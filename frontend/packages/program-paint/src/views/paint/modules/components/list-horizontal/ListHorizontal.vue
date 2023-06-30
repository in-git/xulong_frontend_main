<template>
  <div class="list-horizontal flex">
    <ul class="flex flex-col gr-4">
      <li
        v-for="item in list"
        class="py-4 px-8 text-12"
        :class="{ active: item.value === currentValue }"
        @click="selectItem(item)"
      >
        {{ item.title }}
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
const emits = defineEmits(["update:modelValue"]);
const props = defineProps<{
  list: any[];
  modelValue: string;
}>();
const currentValue = ref();
onMounted(() => {
  currentValue.value = props.modelValue;
});
const selectItem = (item: any) => {
  console.log(item);
  currentValue.value = item.value;
  emits("update:modelValue", item.value);
};
</script>

<style lang="scss" scoped>
.list-horizontal {
  ul {
    li {
      background-color: #f2f3f5;
      width: 140px;
      border-radius: 4px;
      cursor: pointer;
      color: #666;
    }
    .active {
      background-color: $primary;
      color: white;
    }
  }
}
</style>
