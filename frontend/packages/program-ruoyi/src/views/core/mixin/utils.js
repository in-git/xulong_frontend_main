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
  if (!/\.(jpg|jpeg|png|GIF|JPG|PNG|jfif|webp|bmp)$/.test(fileName)) {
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

/* 获取设备DPI */
export function getDpi() {
  for (var i = 56; i < 2000; i++) {
    if (matchMedia("(max-resolution: " + i + "dpi)").matches === true) {
      return i;
    }
  }
}

//加
export function floatAdd(arg1, arg2) {
  var r1, r2, m;
  try {
    r1 = arg1.toString().split(".")[1].length;
  } catch (e) {
    r1 = 0;
  }
  try {
    r2 = arg2.toString().split(".")[1].length;
  } catch (e) {
    r2 = 0;
  }
  m = Math.pow(10, Math.max(r1, r2));
  return (arg1 * m + arg2 * m) / m;
}

//减
export function floatSub(arg1, arg2) {
  var r1, r2, m, n;
  try {
    r1 = arg1.toString().split(".")[1].length;
  } catch (e) {
    r1 = 0;
  }
  try {
    r2 = arg2.toString().split(".")[1].length;
  } catch (e) {
    r2 = 0;
  }
  m = Math.pow(10, Math.max(r1, r2));
  //动态控制精度长度
  n = r1 >= r2 ? r1 : r2;
  return parseFloat(((arg1 * m - arg2 * m) / m).toFixed(n));
}

//乘
export function floatMul(arg1, arg2) {
  var m = 0,
    s1 = arg1.toString(),
    s2 = arg2.toString();
  try {
    m += s1.split(".")[1].length;
  } catch (e) {}
  try {
    m += s2.split(".")[1].length;
  } catch (e) {}
  return (
    (Number(s1.replace(".", "")) * Number(s2.replace(".", ""))) /
    Math.pow(10, m)
  );
}

//除
export function floatDiv(arg1, arg2) {
  var t1 = 0,
    t2 = 0,
    r1,
    r2;
  try {
    t1 = arg1.toString().split(".")[1].length;
  } catch (e) {}
  try {
    t2 = arg2.toString().split(".")[1].length;
  } catch (e) {}

  r1 = Number(arg1.toString().replace(".", ""));

  r2 = Number(arg2.toString().replace(".", ""));
  return (r1 / r2) * Math.pow(10, t2 - t1);
}
export const uuid = (a) =>
  a
    ? (a ^ ((Math.random() * 16) >> (a / 4))).toString(16)
    : ([1e7] + -1e3 + -4e3 + -8e3 + -1e11).replace(/[018]/g, uuid);
