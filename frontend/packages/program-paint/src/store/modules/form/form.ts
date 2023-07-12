import { defineStore } from "pinia";
import { getTableConfig } from "./data";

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
        tableConfig: getTableConfig(),
      },
      goods: {
        defaultField: [
          "optional",
          "index",
          "goodsName",
          "storeName",
          "barCode",
          "retailPrice",
        ],
        tableConfig: getTableConfig(),
      },
      queue: {
        defaultField: [
          "tagCode",
          "goodsName",
          "status",
          "err",
          "sendTime",
          "index",
          "optional",
        ],
      },
    };
  },
  persist: true,
});
