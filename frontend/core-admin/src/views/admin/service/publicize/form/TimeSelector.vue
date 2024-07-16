<template>
  <a-card>
    <div class="mb-12">
      <a-radio-group v-model="data.type" :options="planOptions" @change="clear"></a-radio-group>
    </div>
    <div class="flex gc-12 align-center justify-between">
      <div v-if="data.type === '0' || data.type === '2'">
        <a-range-picker v-model="time" show-time @change="setDate" />
      </div>

      <div v-if="data.type === '1' || data.type === '3'">
        <a-time-picker v-model="time" type="time-range" @change="setDate" />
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

const time = ref();
const emit = defineEmits(["update:value", "del"]);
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
const setDate = () => {
  console.log(time.value);

  const [start, end] = time.value;
  data.value.start = start;
  data.value.end = end;
  emit("update:value", data.value);
};

const clear = () => {
  data.value.start = "";
  data.value.end = "";
  time.value = undefined;
  emit("update:value", data.value);
};
onMounted(() => {
  data.value = props.value;
});

watch(
  props,
  () => {
    time.value = [props.value.start, props.value.end];
  },
  { deep: true, immediate: true }
);
</script>

<style lang="scss" scoped></style>
