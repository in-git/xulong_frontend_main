import {uuid} from "in-func"
export default {
  /* 锁定 */
  lock: false,
  x: 0,
  y: 0,
  /* 是否被激活 */
  active: false,
  // 是否禁止拖拽
  draggable: true,
  // 是否禁止改变大小
  resizable: false,
  // zIndex
  z: 0,
  handles: ["tl", "tm", "tr", "mr", "br", "bm", "bl", "ml"],
  /* 拖拽偏移 */
  grid: [1, 1],
  minHeight: 14,
  minWidth: 20,
  id: uuid(),
  /* 是否显示 */
  show: true,
  /* 放大 */
  scale: [1, 1],
  maxWidth: undefined,
  maxHeight: undefined,
};
