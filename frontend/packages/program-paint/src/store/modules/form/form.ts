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
      goods: {
        defaultField: [
          "optional",
          "index",
          "goodsName",
          "storeName",
          "barCode",
          "retailPrice",
        ],
        tableConfig: {
          columnResizable: false,
          showJumper: false,
          /* 允许拖拽 */
          /* 是否显示边框 */
          bordered: {
            wrapper: false,
            cell: false,
            headerCell: false,
            bodyCell: false,
          },
          /* 是否显示选中效果 */
          hoverable: false,

          /* 固定宽高 */
          tableLayoutFixed: false,
          /* 尺寸 */
          size: "small" as any,
          /* 是否显示表头 */
          showHeader: true,
          stripe:false,
          /* 显示跳转页 */
          pagination: {},
          pagePosition: "bottom" as any,
        },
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
