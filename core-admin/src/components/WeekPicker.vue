<template>
  <div class="week-picker gc-4 w-100">
    <div
      v-for="item in weeks"
      :key="item.value"
      class="week flex flex-s flex-wrap text-999"
      :class="{ active: selectedKeys.has(item.value) }"
      @click="selectItem(item.value)"
    >
      {{ item.label }}
    </div>
  </div>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import { ref, watch } from "vue";

const props = defineProps<{
  modelValue: any[];
}>();
const selectedKeys = ref<Set<string>>(new Set<string>());
const emit = defineEmits(["update:modelValue"]);
const t = translate("定时任务");
watch(
  props,
  () => {
    selectedKeys.value.clear();
    if (props.modelValue && typeof props.modelValue === "object") {
      props.modelValue.forEach((item: string) => {
        selectedKeys.value.add(item);
      });
    }
  },
  {
    deep: true,
    immediate: true
  }
);
const selectItem = (week: string) => {
  if (selectedKeys.value.has(week)) {
    selectedKeys.value.delete(week);
  } else {
    selectedKeys.value.add(week);
  }
  emit("update:modelValue", Array.from(selectedKeys.value));
};
const weeks = ref([
  {
    label: t.value["一"],
    value: "2"
  },
  {
    label: t.value["二"],
    value: "3"
  },
  {
    label: t.value["三"],
    value: "4"
  },
  {
    label: t.value["四"],
    value: "5"
  },
  {
    label: t.value["五"],
    value: "6"
  },
  {
    label: t.value["六"],
    value: "7"
  },
  {
    label: t.value["日"],
    value: "1"
  }
]);
</script>

<style lang="scss" scoped>
.week-picker {
  display: flex;
  width: 100%;
  .week {
    width: 36px;
    height: 36px;
    border: 1px solid #aaa;
    border-radius: 4px;
    cursor: pointer;
  }
  .active {
    background-color: var(--primary);
    color: white;
    border: 1px solid var(--primary);
  }
}
</style>
