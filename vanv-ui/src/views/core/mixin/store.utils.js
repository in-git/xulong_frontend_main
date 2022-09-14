/* 这里存储借助store实现的工具类,但是不commit或者dispatch */
import { collide } from "./utils";
/* 获取与与ID相交的所有图形 */

export const getCollide = function (id) {
  let list = [];
  var current = getById.call(this, id);
  this.templateList.forEach((node) => {
    if (node === current) return;
    if (collide(current, node)) {
      list.push(node);
    }
  });
  return list;
};
export const getMaxZIndex = function () {
  var zArr = this.templateList.reduce((acc, item) => {
    acc.push(item.z);
    return acc;
  }, []);
  return Math.max(...zArr);
};

/* 根据ID获取信息 */
export const getById = function (id) {
  return this.templateList.find((item) => {
    if (item.id === id) return item;
  });
};
