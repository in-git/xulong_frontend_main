import baseConfig from "./base";
export default [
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
      borderWidth: 1,
      borderStyle: "solid",
      borderColor: "black",
      borderRadius: 0,
      minWidth: 1,
      minHeight: 1,
      shortcutKey: "Q" /* 快捷键 */,
    },
  },
  {
    src: require("../image/text.svg"),
    show: true,
    text: "文字",
    config: {
      /* 基础配置,重复则覆盖这些属性 */
      ...baseConfig,
      width: "普通文字".length * 16,
      height: 20,
      class: "text",
      desc: "文字",
      /* 默认字体 */
      text: "普通文字",
      /* 最小拉伸高度 */
      textColor: "black",
      bgcolor: "bg-white",
      /* flex 对齐属性 */
      alignClass: "justify-content-center",
      /* 字体大小 */
      fontSize: 12,
      /* 字体 */
      fontFamily: "普通文字",
      bold: "thin",
      editable: false,
      wrap: "nowrap",
      decoration: "none",
      shortcutKey: "W" /* 快捷键 */,
    },
  },
];
