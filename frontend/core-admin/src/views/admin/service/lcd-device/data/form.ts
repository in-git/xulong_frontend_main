import { Media } from "@/api/service/lcd-device/types";
import { ref } from "vue";

export const showForm = ref(false);
const formObj: Media = {
  mediaId: "",
  mac: "",
  location: "",
  resolutionId: "",
  deptId: "",
  status: "",
  uri: null,
  refreshTimes: null,
  lastUpdateTime: null,
  lastOnlineTime: null,
  templateId: null,
  fwVersion: null,
  storeName: null,
  goodsName: null,
  share: null,
  barcode: null,
  templateName: null,
  resolutionDesc: null,
  resolutionWidth: 0,
  resolutionHeight: 0,
  nlast: "",
  goodsList: []
};
export const form = ref<Media>({
  ...formObj
});

export const sizeResetForm = () => {
  form.value = {
    ...formObj
  };
};
export const dispatchModal = ref(false);
export const upgradeModal = ref(false);
export const showGroupModal = ref(false);
