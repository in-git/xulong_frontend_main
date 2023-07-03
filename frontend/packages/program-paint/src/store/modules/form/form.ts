import { defineStore } from "pinia";

export const formStore = defineStore("form", {
  state: () => {
    return {
      tag: {
        defaultField: [
          "index",
          "tagCode",
          "storeName",
          "refreshTimes",
          "resolutionDesc",
          "centigrade",
          "soc",
          "optional",
        ],
      },
      goods:{
        defaultField:["optional", "index", "goodsName", "storeName", "barCode","retailPrice"]
      }
    };
  },
  persist: true,
});
