import {
  setStage,
  setShapeConfig,
  add,
  deleteCurrentShape,
  setRedo,
  setUndo,
  deleteSelectedShapes,
  setSelectedGroup,
  resetSelectedGroup,
  setById,
} from "../mixin/store";
import { uuid } from "../mixin/utils";
import { closePreview, openPreview, togglePreview } from "../mixin/addon.store";
import { getById } from "../mixin/store.utils";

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
        closePreview.call(this);
      },
      desc: "长按取消各种弹窗",
      keys: ["esc"],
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
        copyShape.call(this);
      },
      desc: "复制并粘贴图形",
      keys: ["ctrl", "c"],
    },
    "ctrl+x": {
      keydown: () => {
        deleteCurrentShape.call(this);
      },
      desc: "剪切当前图形",
      keys: ["ctrl", "x"],
    },
    "ctrl+v": {
      keydown: (evt) => {
        // copyShape.call(this);
        var input = document.createElement("input");
        document.body.append(input);
        input.addEventListener("paste", (e) => {
          const clipboardData =
            e?.clipboardData || e.originalEvent?.clipboardData;
          console.log(clipboardData);
        });
        input.focus();
        document.execCommand("paste");
        input?.dispatchEvent(new Event("paste", { bubbles: true }));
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
        move.call(this, "x", -1);
      },
      desc: "图形左移",
      keys: ["←"],
    },
    right: {
      keydown: () => {
        move.call(this, "x", 1);
      },
      desc: "图形右移",
      keys: ["→"],
    },
    up: {
      keydown: () => {
        move.call(this, "y", -1);
      },
      desc: "图形上移",
      keys: ["↑"],
    },
    down: {
      keydown: () => {
        move.call(this, "y", 1);
      },
      desc: "图形下移",
      keys: ["↓"],
    },
    "ctrl+s": {
      keydown: () => {
        openPreview.call(this);
      },
    },
    "ctrl+a": {
      keydown: () => {},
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
  if (!this.id) return;
  else {
    var item = getById.call(this, this.id);
    var newItem = JSON.parse(JSON.stringify(item));
    newItem.id = uuid();
    newItem.x += 5;
    newItem.y += 5;
    add.call(this, newItem);
  }
}

/* 根据方向[direction]移动 [step] */
function move(direction, step) {
  if (this.id) {
    var item = getById.call(this, this.id);
    setShapeConfig.call(this, {
      [direction]: item[direction] + step,
    });
  }
}
