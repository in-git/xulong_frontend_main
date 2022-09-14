import {
  setStage,
  setShapeConfig,
  add,
  deleteCurrentShape,
  setRedo,
  setUndo,
  setActive,
  deleteSelectedShapes,
  setSelectedGroup,
  resetSelectedGroup,
} from "../mixin/store";
import { uuid } from "in-func";
import { isShowPreview } from "../mixin/addon.store";

export function keyMap() {
  return {
    space: {
      keydown: () => {
        setStage.call(this, { draggable: true });
      },
      keyup: () => {
        setStage.call(this, { draggable: false });
      },
      desc: "拖拽画布移动",
      keys: ["空格"],
    },
    esc: {
      keydown: () => {},
      keyup: () => {
        setStage.call(this, { draggable: false });
        isShowPreview.call(this);
      },
      desc: "长按取消各种弹窗",
      keys: ["esc"],
    },
    shift: {
      keydown: () => {
        setShapeConfig.call(this, {
          lockAspectRatio: true,
        });
      },
      desc: "长按等比缩放图形",
      keys: ["shift"],
    },
    "shift+a": {
      keydown: () => {
        setShapeConfig.call(this, {
          axis: "x",
        });
      },
      desc: "长按横轴移动",
      keys: ["shift", "a"],
    },
    "shift+s": {
      keydown: () => {
        setShapeConfig.call(this, {
          axis: "y",
        });
      },
      desc: "长按竖轴移动",
      keys: ["shift", "s"],
    },
    /* 复制 */
    "ctrl+c": {
      keydown: () => {
        if (this.active.editable && !this.active.editable) {
          copyShape.call(this);
        }
      },
      desc: "复制并粘贴图形",
      keys: ["ctrl", "c"],
    },
    "ctrl+x": {
      keydown: () => {
        if (this.active.editable && !this.active.editable) {
          setActive.call(this, this.active);
          deleteCurrentShape.call(this);
        }
      },
      desc: "剪切当前图形",
      keys: ["ctrl", "x"],
    },
    "ctrl+v": {
      keydown: () => {
        if (this.active.editable && !this.active.editable) {
          copyShape.call(this);
        }
      },
      desc: "粘贴图形",
      keys: ["ctrl", "v"],
    },
    /* 撤销 */
    "ctrl+z": {
      keydown: () => {
        setUndo.call(this);
      },
      desc: "撤销",
      keys: ["ctrl", "z"],
    },
    "ctrl+shift+z": {
      keydown: () => {
        setRedo.call(this);
      },
      desc: "反撤销",
      keys: ["ctrl", "shift", "z"],
    },
    /* 删除 */
    delete: {
      /* 删除框选中的图形 */
      keydown: () => {
        if (this.selectedGroup.list.length > 0) {
          deleteSelectedShapes.call(this);
          setSelectedGroup.call(this, {
            show: false,
          });
        } else {
          /* 删除单个激活的图形 */
          deleteCurrentShape.call(this);
        }
        resetSelectedGroup.call(this);
      },
      desc: "删除选中的图案",
      keys: ["delete"],
    },
    /* 箭头移动 */
    left: {
      keydown: () => {
        if (this.active) {
          if (this.active.x - 1 < 0) return;
          setShapeConfig.call(this, {
            x: --this.active.x,
          });
        }
      },
      desc: "图形左移",
      keys: ["←"],
    },
    right: {
      keydown: () => {
        var { w: maxWidth } = this.stage;

        if (this.active) {
          if (this.active.x + 1 > maxWidth) return;
          setShapeConfig.call(this, {
            x: ++this.active.x,
          });
        }
      },
      desc: "图形右移",
      keys: ["→"],
    },
    up: {
      keydown: () => {
        if (this.active) {
          setShapeConfig.call(this, {
            y: --this.active.y,
          });
        }
      },
      desc: "图形上移",
      keys: ["↑"],
    },
    down: {
      keydown: () => {
        if (this.active) {
          setShapeConfig.call(this, {
            y: ++this.active.y,
          });
        }
      },
      desc: "图形下移",
      keys: ["↓"],
    },
  };
}
export default {
  computed: {
    keyMap() {
      return keyMap.call(this);
    },
  },
};
function copyShape() {
  this.active.id = uuid();
  this.active.x += 5;
  this.active.y += 5;
  this.active.active = false;
  this.active.parent = true;
  add.call(this, JSON.parse(JSON.stringify(this.active)));
}
