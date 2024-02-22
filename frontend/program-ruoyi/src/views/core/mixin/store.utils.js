/* 这里存储借助store实现的工具类,但是不commit或者dispatch */
import { collide } from "./utils";
/* 获取与与ID相交的所有图形 */

/* 获取最大图层值 */
export const getMaxIndex = function () {
  return Math.max(
   ... this.templateList.reduce((acc, node) => {
      acc.push(node.z);
      return acc;
    }, [])
  );
};

export const swapIndex = function (index1, index2) {
  if (!index1 || !index2) return;
  var item1 = findItemBydIndex.call(this, index1); //1
  var item2 = findItemBydIndex.call(this, index2); //9
  item1.z = item1.z + item2.z;
  item2.z = item1.z - item2.z;
  item1.z = item1.z - item2.z;
};

export const findItemBydIndex = function (index) {
  return this.templateList.find((item) => {
    if (item.z === index) {
      return item;
    }
  });
};
/* 获取图层对象的数组 */
export function getCollide(item) {
  let list = [];
  this.templateList.filter((node) => {
    if (node === item) return;
    if (collide(node, item)) {
      list.push(node.z);
    }
  }, []);
  return list.sort((a, b) => {
    return a - b;
  });
}
/* 根据ID获取信息 */
export const getById = function (id) {
  return this.templateList.find((item) => {
    if (item.id === id) return item;
  });
};
