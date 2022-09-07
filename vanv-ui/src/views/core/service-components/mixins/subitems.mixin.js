import {
  hideContextmenu,
  setActive,
  setById,
  setShapeConfig,
  showContextmenu,
} from "../../mixin/store";

/* 子组件的行为 */
export default {
  data() {
    return {
      rectText: "",
      /* 子项右键菜单功能 */
      subItemContextmenuList: [
        {
          text: "锁定/解锁",
          icon: "el-icon-lock",
          action: () => {
            var item = this.templateList.find((item) => {
              item.id === this.itemId;
              return item;
            });
            if (!item) return;
            setById.call(this, this.itemId, {
              resizable: !item.resizable,
              draggable: !item.draggable,
            });

            hideContextmenu.call(this);
          },
        },
      ],
      /* 取ID设置值 */
      itemId: null,
    };
  },
  methods: {
    onContextmenu(item) {
      var { x, y } = event;
      this.itemId = item.id;

      showContextmenu.call(this, x, y, this.subItemContextmenuList);
    },
    /* 矩形改变文字内容 */
    rectChangeText(item) {
      // item.draggable = false;
      // item.editable = true;
      // item.text = document.getElementById(item.id).textContent;
      let dom = document.getElementById(item.id);
      setShapeConfig.call(this, {
        draggable: false,
        editable: true,
        x: item.x,
        y: item.y,
        text: dom.textContent,
      });
    },
    rectComfirm(item) {
      item.draggable = true;
      item.editable = false;
    },
  },
};
