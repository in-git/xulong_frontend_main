import { Publicize } from "@/api/service/publicize/types";
import { ScheduleTypeEnum } from "@/enum/system.enum";
import { getTimeZone } from "@/utils/utils";
import { ref } from "vue";

export const showForm = ref(false);

const formObj: Publicize = {
  name: "",
  publicizeSize: "800*450",
  materials: [],
  objects: [],
  publishTime: [],
  timeZone: getTimeZone(),
  publishStatus: "0",
  type: ScheduleTypeEnum.ONE_TIME
};
export const form = ref<Publicize>({
  ...formObj
});

export const resetForm = () => {
  form.value = {
    ...formObj
  };
};
