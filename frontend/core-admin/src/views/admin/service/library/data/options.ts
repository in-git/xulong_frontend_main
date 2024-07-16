import { computed } from "vue";
import { librarySizeData } from "./table";

export const shareOptions = [
  {
    label: "所有素材",
    value: "3"
  },
  {
    label: "仅自己",
    value: "0"
  }
];
export const storeOptions = [
  {
    label: "云",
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
export const typeOptions = ref();
