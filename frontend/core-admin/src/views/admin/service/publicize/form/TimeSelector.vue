<template>
  <a-card>
    <div class="mb-12">
      <a-radio-group v-model="data.type" :options="planOptions" @change="clear"></a-radio-group>
    </div>
    <div class="flex gc-12 align-center justify-between">
      <div v-if="data.type === '0' || data.type === '2'">
        <a-range-picker v-model="time" show-time @clear="setDate" @change="setDate" />
      </div>

      <div v-if="data.type === '1' || data.type === '3'">
        <a-time-picker v-model="time" type="time-range" @clear="setDate" @change="setDate" />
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
import { ref, watch } from "vue";
import { ScheduleTypeEnum } from "@/enum/system.enum";
import { planOptions } from "../../scheduled";

interface PublishTime {
  type: any;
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
  let start = "";
  let end = "";
  if (!time.value) return;
  /* 每天都执行|自定义日期 */
  if ([ScheduleTypeEnum.ONE_TIME, ScheduleTypeEnum.CUSTOM_DATE].includes(data.value.type)) {
    /* 执行一次 */
    const [startTime, endTime] = time.value;
    const [startDate, sTime] = startTime.split(" ");
    const [endDate, eTime] = endTime.split(" ");
    start = sTime;
    end = eTime;
    console.log("单次", start, end, startDate, endDate);

    data.value.work = [startDate, endDate];
  } else if (data.value.type === ScheduleTypeEnum.DAILY) {
    const [startTime, endTime] = time.value;
    start = startTime;
    end = endTime;
  }
  /* 每周执行 */
  if (data.value.type === ScheduleTypeEnum.WEEKLY) {
    const [startTime, endTime] = time.value;
    start = startTime;
    end = endTime;
    data.value.work = [startTime, endTime];
  }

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

watch(
  props,
  () => {
    /* 回显日期 */
    if ([ScheduleTypeEnum.ONE_TIME, ScheduleTypeEnum.CUSTOM_DATE].includes(data.value.type)) {
      if (props.value.start && props.value.end) {
        time.value = [
          `${props.value.start} ${props.value.work[0]}`,
          `${props.value.end} ${props.value.work[1]}`
        ];
      }
    }
    if (data.value.type === ScheduleTypeEnum.DAILY) {
      time.value = [`${props.value.start}`, `${props.value.end}`];
    }
    data.value = props.value;
  },
  { deep: true, immediate: true }
);
</script>

<style lang="scss" scoped></style>
