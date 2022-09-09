export const colorList = [
  {
    text: "红",
    value: "red",
    display: "#f72585",
  },
  {
    text: "黑",
    value: "black",
    display: "#2b2d42",
  },
  {
    text: "白",
    value: "white",
    display: "white",
  },
  {
    text: "透明",
    value: "transparent",
    display: "transparent",
  },
];

/* 通过value 来获取一个颜色的对象 */
export function getObjectByValue(value) {
  return colorList.find((item) => {
    if (item.value == value) {
      return item;
    }
  });
}
