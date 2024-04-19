import { computed } from "vue";
import { librarySizeData } from "./table";

// eslint-disable-next-line import/prefer-default-export
export const typeOptions = [
  {
    label: "图片",
    value: "0"
  },
  {
    label: "视频",
    value: "1"
  },
  {
    label: "字体",
    value: "2"
  },
  {
    label: "文档",
    value: "3"
  },
  {
    label: "归档",
    value: "4"
  },
  {
    label: "其他",
    value: "5"
  }
];
export const shareOptions = [
  {
    label: "所有",
    value: "3"
  },
  {
    label: "本门店",
    value: "0"
  }
];
export const storeOptions = [
  {
    label: "OSS",
    value: "0"
  },
  {
    label: "本地",
    value: "1"
  }
];
export const sizeOptions = computed(() => {
  return librarySizeData.value.map((e) => {
    return {
      label: e.sizeDesc,
      value: e.sizeId
    };
  });
});
export const isShare = [
  {
    label: "是",
    value: "1"
  },
  {
    label: "否",
    value: "0"
  }
];
