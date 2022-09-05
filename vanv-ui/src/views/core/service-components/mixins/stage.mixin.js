import { hideContextmenu, resetStage, setStage, showContextmenu } from "../../mixin/store";

/* 主画布的相关操作 */
export default {
  data() {
    return {
      /* 菜单列表 */
      contextmenuList: [
        {
          text: "复原面板位置",
          icon: "el-icon-star-off",
          action: () => {
            resetStage.call(this);
            hideContextmenu.call(this);
          },
        },
      ],
    };
  },
  methods: {
    /* 重置画布 */
    resetStage() {
      resetStage.call(this);
    },
    /* 主画布被拖拽 */
    stageDrag(x, y) {
      setStage.call(this, { x, y });
    },
    /* 设置父元素宽高 */
    setParentInfo() {
      const stage = this.$refs.stage;
      let w = stage.offsetWidth;
      let h = stage.offsetHeight;
      setStage.call(this, {
        pw: w,
        ph: h,
      });
    },
    /* 主画布右键菜单 */
    stageContenxtmenu(event) {
      showContextmenu.call(this, event.x, event.y, this.contextmenuList);
    },
  },
};
