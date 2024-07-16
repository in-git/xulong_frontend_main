<template>
  <a-card>
    <div class="mb-12">
      <a-radio-group v-model="data.type" :options="planOptions"></a-radio-group>
    </div>
    <div class="flex gc-12 align-center justify-between">
      <div v-if="data.type === '0' || data.type === '2'">
        <a-range-picker v-model="startTime" show-time @change="setTime" />
      </div>

      <div v-if="data.type === '1'">
        <a-time-picker v-model="startTime" type="time-range" @change="setTime" />
      </div>
      <div v-if="data.type === '3'">
        <WeekPicker v-model="data.work" />
      </div>

      <a-button @click="del"> 删除 </a-button>
    </div>
  </a-card>
</template>

<script setup lang="ts">
import WeekPicker from "@/components/WeekPicker.vue";
import { onMounted, ref, watch } from "vue";
import { planOptions } from "../../scheduled";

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
