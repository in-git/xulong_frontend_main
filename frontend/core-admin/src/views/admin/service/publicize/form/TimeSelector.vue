<template>
  <a-card>
    <div class="flex gc-12 align-center justify-between">
      <div v-if="type === '0' || type === '2'">
        <a-range-picker v-model="time" show-time @clear="setDate" @change="setDate" />
      </div>

      <div v-if="type === '1' || type === '3'">
        <a-time-picker v-model="time" type="time-range" @clear="setDate" @change="setDate" />
      </div>
      <div v-if="type === '3'">
        <WeekPicker v-model="data.work" @update:model-value="updateWeek" />
      </div>
      <a-button @click="del"> 删除 </a-button>
    </div>
  </a-card>
</template>

<script setup lang="ts">
import WeekPicker from "@/components/WeekPicker.vue";
import { ref, watch } from "vue";
import { ScheduleTypeEnum } from "@/enum/system.enum";

interface PublishTime {
  start: string;
  end: string;
  work: string[];
}

const time = ref();
const emit = defineEmits(["update:value", "del", "update:week"]);
const props = defineProps<{ value: PublishTime; type: ScheduleTypeEnum }>();
const data = ref<PublishTime>({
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
  if ([ScheduleTypeEnum.ONE_TIME, ScheduleTypeEnum.CUSTOM_DATE].includes(props.type)) {
    /* 执行一次 */
    const [startTime, endTime] = time.value;
    const [startDate, sTime] = startTime.split(" ");
    const [endDate, eTime] = endTime.split(" ");
    start = sTime;
    end = eTime;
    data.value.work = [startDate, endDate];
  } else if (props.type === ScheduleTypeEnum.DAILY) {
    const [startTime, endTime] = time.value;
    start = startTime;
    end = endTime;
    data.value.work = [startTime, endTime];
  } else if (props.type === ScheduleTypeEnum.WEEKLY) {
    /* 每周执行 */
    const [startTime, endTime] = time.value;
    start = startTime;
    end = endTime;
  }

  data.value.start = start;
  data.value.end = end;
  emit("update:value", data.value);
};
const updateWeek = (week: string[]) => {
  emit("update:week", week);
};
watch(
  props,
  () => {
    /* 回显日期 */
    if ([ScheduleTypeEnum.ONE_TIME, ScheduleTypeEnum.CUSTOM_DATE].includes(props.type)) {
      if (props.value.start && props.value.end) {
        time.value = [
          `${props.value.start} ${props.value.work[0]}`,
          `${props.value.end} ${props.value.work[1]}`
        ];
      }
    } else if (props.type === ScheduleTypeEnum.DAILY) {
      time.value = [`${props.value.start}`, `${props.value.end}`];
    } else if (props.type === ScheduleTypeEnum.WEEKLY) {
      time.value = [`${props.value.start}`, `${props.value.end}`];
    }
    data.value = props.value;
  },
  { deep: true, immediate: true }
);
</script>

<style lang="scss" scoped></style>
