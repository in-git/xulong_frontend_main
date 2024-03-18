import { Station } from "@/api/service/station/types";
import { ref } from "vue";

const formObject: Station = {
  stationId: "",
  stationNum: "",
  stationName: "",
  stationIp: "",
  mac: "",
  status: "",
  deptId: "",
  rangeTag: 0,
  sendTimes: 0,
  createTime: "",
  retainSend: 0
};
/* 表单元素 */
export const stationForm = ref<Station>({
  ...formObject
});
export const resetForm = () => {
  stationForm.value = {
    ...formObject
  };
};
