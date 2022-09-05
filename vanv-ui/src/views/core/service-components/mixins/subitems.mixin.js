import { setShapeConfig } from "../../mixin/store";

/* 子组件的行为 */
export default {
  data() {
    return {
      rectText: "",
    };
  },
  methods: {
    /* 矩形改变文字内容 */
    rectChangeText(item) {
      // item.draggable = false;
      // item.editable = true;
      // item.text = document.getElementById(item.id).textContent;
      let dom = document.getElementById(item.id);
      setShapeConfig.call(this, {
        draggable: false,
        editable: true,
        x: item.x,
        y: item.y,
        text: dom.textContent,
      });
    },
    rectComfirm(item) {
      item.draggable = true;
      item.editable = false;
    },
  },
};
