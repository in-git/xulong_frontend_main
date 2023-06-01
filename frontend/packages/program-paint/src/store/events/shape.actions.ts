import { nanoid } from "nanoid";
import { copySet, currentShape, selectSet } from "../../data/bus/shapes";
import { IShapeProps } from "@/interface/shape/IShape";
import { shapeList } from "../../data/bus/shapes";
import { unredo } from "../undo.redo";
import { allowPaste } from "@/data/bus/stage";

/**
 * todo: 根据ID删除一个图形
 *
 * */
export const deleteShapeById = (id: string) => {
  shapeList.value = shapeList.value.filter((item) => {
    return item.id !== id;
  });
  currentShape.value.id = "";
  unredo.save();
};

export const addShape = (item: IShapeProps) => {
  shapeList.value.unshift(item);
  unredo.save();
};

/* 更新组件的状态 */
export const updateShape = (item: IShapeProps) => {
  shapeList.value = shapeList.value.filter((e) => {
    if (e.id === item.id) {
      e = item;
    }
    return e;
  });
  unredo.save();
};

/* 隐藏图形 */
export const toggleById = (id: string) => {
  var shape = findShapeById(id);
  if (!shape) return;
  shape.show = !shape.show;
};

/**
 * todo:根据ID寻找图形的属性
 *
 * */
export const findShapeById = (id: string): IShapeProps => {
  return shapeList.value.find((e) => {
    if (e.id === id) {
      return e;
    }
  }) as IShapeProps;
};
/* 复制一个组件 */
export const copyShape = () => {
  if (!currentShape.value.id) return;
  copySet.value = currentShape.value;
};

/* 粘贴一个图形 */
export const pasteShape = () => {
  if (!allowPaste.value) return;
  if (!copySet.value) return;
  var newShape = JSON.parse(JSON.stringify(copySet.value));
  newShape.id = nanoid();
  newShape.z = getMaxIndex() + 1;
  newShape.x += 1;
  newShape.y += 1;
  var newShape = newShape;
  addShape(newShape);
};

/* 获取最大的层级 */
export const getMaxIndex = () => {
  return shapeList.value.length;
};

/**
 * todo: 根据层级查找对象
 *
 * */
const findByZ = (z: number) => {
  return shapeList.value.find((item) => {
    if (item.z === z) {
      return true;
    }
  });
};
var exchangeZ = (z1: number, z2: number) => {
  var current = findByZ(z1);
  var last = findByZ(z2);
  if (!current || !last) return;
  [current.z, last.z] = [last.z, current.z];
  selectSet.value.clear();
  resetShapeList();
};

/* 向上移动一层 */
export const moveUp = (z: number) => {
  exchangeZ(z, z + 1);
};
/* 向下移动一层 */
export const moveDown = (z: number) => {
  exchangeZ(z, z - 1);
};
/* 置顶 */
export const moveToTop = (z: number) => {
  var mz = getMaxIndex();
  exchangeZ(z, mz);
};
/* 置顶 */
export const moveToBottom = (z: number) => {
  exchangeZ(z, 1);
};
/**
 * todo: 重置列表
 *
 * */
export const resetShapeList = () => {
  shapeList.value = shapeList.value.sort((a: IShapeProps, b: IShapeProps) => {
    return b.z - a.z;
  });
  unredo.save();
};

/* 删除所有图形 */
export const deleteAllShapes = () => {
  shapeList.value = [];
  unredo.save();
};
