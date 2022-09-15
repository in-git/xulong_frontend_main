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
/* 判断是否为图片 */
export const checkImgType = function (fileName) {
  if (!/\.(jpg|jpeg|png|GIF|JPG|PNG|jfif)$/.test(fileName)) {
    return false;
  } else {
    return true;
  }
};

/* 文件转base64 */
export const fileToBase64 = function (file) {
  let reader = new FileReader();
  return new Promise((res) => {
    reader.readAsDataURL(file);
    reader.onload = function (e) {
      res(e.target.result);
    };
  });
};
