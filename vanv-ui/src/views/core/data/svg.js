import baseConfig from "./base";
export default [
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
      shortcutKey: "E",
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
      desc: "星形",
      bgcolor: "black",
      minHeight: 40,
      minWidth: 40,
      lockAspectRatio: true,
      /* svg专有属性 */
      stroke: "#000",
      fill: "#fff",
      /* svg专有属性-end */
      shortcutKey: "R",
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
      shortcutKey: "" /* 快捷键 */,
      shortcutKey: "A",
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
      shortcutKey: "S" /* 快捷键 */,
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
      shortcutKey: "D" /* 快捷键 */,
    },
  },
];
