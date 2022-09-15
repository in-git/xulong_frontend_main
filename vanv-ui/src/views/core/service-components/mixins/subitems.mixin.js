import { showContextmenu, hideContextmenu } from "../../mixin/addon.store";
import {
  deleteCurrentShape,
  setById,
  setId,
  setShapeConfig,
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
            var item = this.getItemById();
            if (!item) return;
            setById.call(this, this.itemId, {
              lock: !item.lock,
            });
            hideContextmenu.call(this);
          },
        },
        {
          text: "删除",
          icon: "el-icon-delete",
          action: () => {
            deleteCurrentShape.call(this);
            hideContextmenu.call(this);
          },
        },
        {
          text: "允许/禁止拖出父容器",
          icon: "el-icon-full-screen",
          isChecked: false,
          action: () => {
            var item = this.getItemById();
            setById.call(this, this.itemId, {
              parent: !item.parent,
            });
            hideContextmenu.call(this);
          },
        },
        {
          text: "关闭/开启吸附",
          icon: "el-icon-crop",
          isChecked: false,
          action: () => {
            var item = this.getItemById();
            setById.call(this, this.itemId, {
              snap: !item.snap,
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
    getItemById() {
      return this.templateList.find((item) => {
        if (item.id === this.itemId) {
          return item;
        }
      });
    },
    onContextmenu(item) {
      var { x, y } = event;
      this.itemId = item.id;
      setId.call(this, item.id);
      showContextmenu.call(this, x, y, this.subItemContextmenuList);
    },
    /* 矩形改变文字内容 */
    changeTextMode(item) {
      setShapeConfig.call(this, {
        draggable: false,
        editable: true,
        x: item.x,
        y: item.y,
        text: item.text,
      });
    },
    textComfirm(item) {
      item.draggable = true;
      item.editable = false;
    },
    /* 矩形样式 */
    rectStyle(item) {
      return {
        backgroundColor: item.bgcolor,
        color: item.textColor,
      };
    },
    /*  */
    borderStyle() {
      return {
        border: "",
      };
    },
    textStyle(item) {
      return {
        fontWeight: !item.bold ? 400 : 700,
        textDecoration: item.decoration,
        fontStyle: item.fontStyle ? "italic" : "normal",
        fontSize: item.fontSize + "px",
        color: item.textColor,
        fontFamily: item.fontFamily,
        backgroundColor: item.bgcolor,
        whiteSpace: item.wrap ? "initial" : "nowrap",
      };
    },
  },
};
