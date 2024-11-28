/*
 * @Author: in-git 444891953@qq.com
 * @Date: 2024-09-19 15:08:22
 * @LastEditors: in-git 444891953@qq.com
 * @LastEditTime: 2024-11-28 11:32:03
 * @FilePath: \core-admin\src\views\admin\service\lcd-device\data\form.ts
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
import { Media } from "@/api/service/lcd-device/types";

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
  fwVersion: "",
  storeName: null,
  goodsName: null,
  share: null,
  barcode: null,
  templateName: null,
  resolutionDesc: null,
  resolutionWidth: 0,
  resolutionHeight: 0,
  nlast: "",
  goodsList: [],
  label: "",
  display: "0",
  conn: "0",
  offsetX: 0,
  offsetY: 0,
  brightness: 0,
  volume: 0,
  screenFlip: 0
};
export const form = ref<Media>({
  ...formObj
});

export const resetForm = () => {
  form.value = {
    ...formObj
  };
};
export const dispatchModal = ref(false);
export const upgradeModal = ref(false);
export const showGroupModal = ref(false);
