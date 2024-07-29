import { computed } from "vue";
import { deviceData, queueData, stationData, tagData } from "./data";

export const stationOptions = computed(() => {
  return stationData.value;
});
export const queueOptions = computed(() => {
  return queueData.value;
});
export const tagOptions = computed(() => {
  return tagData.value;
});

export const deviceOptions = computed(() => {
  return deviceData.value;
});
