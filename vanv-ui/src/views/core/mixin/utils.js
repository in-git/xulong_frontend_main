export const isImage = function (str) {
  console.log(str);
  return (
    [
      "png",
      "jpg",
      "jpeg",
      "bmp",
      "gif",
      "webp",
      "psd",
      "svg",
      "tiff",
    ].findIndex((item) => {
      return item.includes(str.split(".")[1]);
    }) > -1
  );
};
/* 矩形相交检测 */
export const collide = function (rect1, rect2) {
  var maxX, maxY, minX, minY;
  maxX =
    rect1.x + rect1.w >= rect2.x + rect2.w
      ? rect1.x + rect1.w
      : rect2.x + rect2.w;
  maxY =
    rect1.y + rect1.h >= rect2.y + rect2.h
      ? rect1.y + rect1.h
      : rect2.y + rect2.h;
  minX = rect1.x <= rect2.x ? rect1.x : rect2.x;
  minY = rect1.y <= rect2.y ? rect1.y : rect2.y;

  if (maxX - minX <= rect1.w + rect2.w && maxY - minY <= rect1.h + rect2.h) {
    return true;
  } else {
    return false;
  }
};
