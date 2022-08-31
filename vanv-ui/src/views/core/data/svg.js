import baseConfig from "./base";
export default [
  /* 矩形 */
  {
    src: require("../image/rect.svg"),
    text: "矩形",
    show: true,
    config: {
      ...baseConfig,
      width: 30,
      height: 30,
      /* 非常重要，作为唯一ID */
      class: "rect",
      /* 是否允许编辑 */
      editable: false,
      desc: "矩形",
      text: "",
      bgcolor: "white",
      textColor: "black",
      // 对齐的类
      alignClass: "",
      id: "",
      borderWidth: 1,
      borderStyle: "solid",
      borderColor: "black",
      borderRadius: 0,
      minWidth: 1,
      minHeight: 1,
    },
  },
  {
    src: require("../image/line.svg"),
    text: "直线",
    show: true,
    config: {
      ...baseConfig,
      handles: ["mr", "ml"],
      width: 40,
      height: 2,
      class: "line",
      desc: "线",
      bgcolor: "black",
      minHeight: 2,
      minWidth: 40,
      maxHeight: 10,
    },
  },
  /* 星形 */
  {
    src: require("../image/star.svg"),
    text: "星形",
    show: true,
    config: {
      ...baseConfig,
      width: 40,
      height: 40,
      class: "star",
      desc: "线",
      bgcolor: "black",
      minHeight: 40,
      minWidth: 40,
      lockAspectRatio: true,
      /* svg专有属性 */
      stroke: "#000",
      fill: "#fff",
      /* svg专有属性-end */
    },
  },
  /* 圆形 */
  {
    src: require("../image/circle.svg"),
    text: "圆形",
    show: true,
    config: {
      ...baseConfig,
      /* svg专有属性 */
      stroke: "black",
      fill: "white",
      /* svg专有属性-end */
      width: 40,
      height: 40,
      class: "circle",
      desc: "圆形",
      bgcolor: "black",
      minHeight: 40,
      minWidth: 40,
      lockAspectRatio: true,
    },
  },
  /* 心形 */
  {
    src: require("../image/heart.svg"),
    text: "心形",
    show: true,
    config: {
      ...baseConfig,
      /* svg专有属性 */
      stroke: "black",
      fill: "#fff",
      /* svg专有属性-end */
      width: 40,
      height: 40,
      class: "heart",
      desc: "心形",
      bgcolor: "black",
      minHeight: 40,
      minWidth: 40,
      lockAspectRatio: true,
    },
  },
  /* 三角形 */
  {
    src: require("../image/triangle.svg"),

    text: "三角形",
    show: true,
    config: {
      ...baseConfig,
      /* svg专有属性 */
      stroke: "black",
      fill: "#fff",
      /* svg专有属性-end */
      width: 40,
      height: 40,
      class: "triangle",
      desc: "三角形",
      bgcolor: "black",
      minHeight: 40,
      minWidth: 40,
      lockAspectRatio: true,
    },
  },
];
