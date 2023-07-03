import {
  createText,
  createQrcode,
  createBarcode,
  createImage,
} from "./../store/events/shape.create";
import { allowPaste, stageConfig } from "../data/bus/stage";
import {
  currentShape,
  mouseDirection,
  resetCurrentShape,
  shapeList,
} from "../data/bus/shapes";
import { copyShape, pasteShape } from "@/store/events/shape.actions";
import { createRect } from "@/store/events/shape.create";
import { unredo } from "@/store/undo.redo";
import { mutipleSelectMode, selectSet } from "../data/bus/shapes";
import { dynamicShapeConfig } from "@/plugins/dynamic-shape";
import { mediaPlugin } from "@/plugins/media";
let altMap: any = {
  /* 渲染矩形 */
  1() {
    mediaPlugin.value = true;
  },
  2() {
    createBarcode();
  },
  3() {
    createImage();
  },
  4() {
    createQrcode();
  },
  q() {
    createRect();
  },
  w() {
    createText();
  },
  e() {
    dynamicShapeConfig.value = true;
    event?.preventDefault();
  },
};

/* 带ctrl的快捷键 */
let ctrlMap: any = {
  /* 撤销 */
  z() {
    unredo.redo();
  },
  /* 反撤销 */
  y() {
    unredo.undo();
  },
  v() {
    if (allowPaste.value) {
      pasteShape();
    }
  },
  c() {
    copyShape();
  },
};
/* 全局响应的快捷键 */
let keyMap: any = {
  Delete() {
    Array.from(selectSet.value).forEach((id) => {
      shapeList.value = shapeList.value.filter((item) => {
        return item.id !== id;
      });
    });
    selectSet.value.clear();
    resetCurrentShape();
    unredo.save();
  },
  /* 向上移动 */
  ArrowUp() {
    if (currentShape.value.y <= 0) return;
    currentShape.value.y--;
  },
  ArrowRight() {
    if (currentShape.value.x + currentShape.value.w >= stageConfig.value.w)
      return;
    currentShape.value.x++;
  },
  ArrowLeft() {
    if (currentShape.value.x <= 0) return;
    currentShape.value.x--;
  },
  ArrowDown() {
    if (currentShape.value.y + currentShape.value.h >= stageConfig.value.h)
      return;
    currentShape.value.y++;
  },
  /* 取消 */
  Escape() {
    selectSet.value.clear();
  },
};
/**
 * todo:全局快捷键
 *
 * */

var keydown = (e: KeyboardEvent) => {
  if (e.ctrlKey) {
    /* 多选模式 */
    if (!mutipleSelectMode.value) {
      mutipleSelectMode.value = !mutipleSelectMode.value;
    }

    !!ctrlMap[e.key] && ctrlMap[e.key]();
  }
  if (e.altKey) {
    !!altMap[e.key] && altMap[e.key]();
  }
  /* 直接响应的按键 */
  if (!!keyMap[e.key]) {
    if(allowPaste.value)
    keyMap[e.key]();
  }
  if (e.shiftKey && mouseDirection.value) {
    currentShape.value.axis = "y";
  } else if (e.shiftKey) {
    currentShape.value.axis = "x";
  }
  if (e.shiftKey) {
    currentShape.value.lockAspectRatio = true;
  }
};
/**
 * todo: 键盘弹起释放事件
 *
 * */
const keyup = (e: KeyboardEvent) => {
  currentShape.value.lockAspectRatio = false;
  /*ctrlKey键多选 */
  if (!e.ctrlKey && mutipleSelectMode.value) {
    /* 多选模式 */
    mutipleSelectMode.value = false;
  }
  currentShape.value.axis = "both";
  if (
    currentShape.value.type === "qrcode" ||
    currentShape.value.type === "d-qrcode"
  ) {
    currentShape.value.lockAspectRatio = true;
  }
};
/* 键盘按下的快捷键 */
window.addEventListener("keydown", keydown);
window.addEventListener("keyup", keyup);
window.addEventListener("blur", () => {
  currentShape.value.axis = "both";
});
