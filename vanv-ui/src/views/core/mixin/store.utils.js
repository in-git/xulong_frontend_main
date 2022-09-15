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
/* 获取最大图层值 */
export const getMaxZIndex = function () {
  let res = getMaxIndexItem.call(this);
  if (!res) return null;
  return res.z;
};
/* 获取最大图层值对的对象 */
export const getMaxIndexItem = function () {
  var res = getIndexItem.call(this);
  if (!res) return null;
  return res[0];
};
/* 获取最小图层对象 */
export const getMinIndexItem = function () {
  return getIndexItem.call(this)[this.templateList.length - 1];
};

/* 获取最小图层 */
export const getMinIndex = function () {
  return getMinIndexItem.call(this).z;
};
/* 获取图层对象的数组 */
function getIndexItem() {
  return this.templateList
    .reduce((acc, item) => {
      acc.push(item);
      return acc;
    }, [])
    .sort((a, b) => b.z - a.z);
}
/* 根据ID获取信息 */
export const getById = function (id) {
  return this.templateList.find((item) => {
    if (item.id === id) return item;
  });
};