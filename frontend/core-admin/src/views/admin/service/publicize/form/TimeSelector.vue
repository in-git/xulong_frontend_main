<template>
  <div class="flex gc-12 align-center justify-between">
    <div>
      <a-range-picker v-model="startTime" show-time @change="setTime" />
    </div>
    <div>
      <WeekPicker v-model="data.work" />
    </div>

    <a-button @click="del"> 删除 </a-button>
  </div>
</template>

<script setup lang="ts">
import WeekPicker from "@/components/WeekPicker.vue";
import { onMounted, ref, watch } from "vue";

interface PublishTime {
  type: string;
  start: string;
  end: string;
  work: string[];
}

const emit = defineEmits(["update:value", "del"]);
const startTime = ref();
const props = defineProps<{ value: PublishTime }>();
const data = ref<PublishTime>({
  type: "",
  start: "",
  end: "",
  work: []
});
const del = () => {
  emit("del");
};

const setTime = () => {
  const [start, end] = startTime.value;
  data.value.start = start;
  data.value.end = end;

  emit("update:value", data.value);
};
onMounted(() => {
  data.value = props.value;
});

watch(
  props,
  () => {
    startTime.value = [props.value.start, props.value.end];
  },
  { deep: true, immediate: true }
);
</script>

<style lang="scss" scoped></style>
