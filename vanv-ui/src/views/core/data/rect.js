export default {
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
};
