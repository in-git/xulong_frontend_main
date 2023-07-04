import { defineStore } from "pinia";
import { tableConfigData } from "./data";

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
        tableConfig: tableConfigData,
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
        tableConfig: tableConfigData,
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
