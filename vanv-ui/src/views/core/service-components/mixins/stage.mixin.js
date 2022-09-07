import { mapGetters } from "vuex";
import {
  clearStage,
  hideContextmenu,
  resetStage,
  setStage,
  showContextmenu,
} from "../../mixin/store";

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
        {
          text: "手动调整画布尺寸",
          icon: "el-icon-star-off",
          action: () => {
            setStage.call(this, {
              resizable: true,
              active: true,
            });
            hideContextmenu.call(this);
          },
        },
        {
          text: "允许/禁止画布拖拽溢出",
          icon: "el-icon-star-off",
          action: () => {
            var flag = this.stage.parent
            setStage.call(this, {
              parent: !flag,
            });
            hideContextmenu.call(this);
          },
        },
        {
          text: "清空画布",
          icon: "el-icon-delete",
          action: () => {
            hideContextmenu.call(this);
            clearStage.call(this, this.templateList);
          },
        },
      ],
      /* 框选参数 */
      selector: {
        w: 0,
        h: 0,
        x: 0,
        y: 0,
        show: false,
        /* 记录点击前的坐标 */
        bx: 0,
        by: 0,
      },
    };
  },
  methods: {
    /* 失焦禁止调整大小 */
    stageDeactivated() {
      setStage.call(this, {
        resizable: false,
      });
    },
    /* 重置画布 */
    resetStage() {
      resetStage.call(this);
    },
    /* 主画布被拖拽 */
    stageDrag(x, y) {
      setStage.call(this, { x, y });
    },
    /* 画布鼠标放下 */
    stageMousedown(event) {
      var target = event.target;
      // 该区域不允许选中,在拖动画布的时候也不允许框选
      if (
        !!target.closest(".subitem-class") ||
        this.stage.draggable ||
        event.buttons !== 1
      ) {
        return;
      } else {
        this.selector.bx = this.selector.x = event.x;
        this.selector.by = this.selector.y = event.y;
        this.selector.show = true;
        hideContextmenu.call(this);
        window.addEventListener("mousemove", this.stageMousemove);
        window.addEventListener("mouseup", this.stageMouseup);
      }
    },
    /* 画布鼠标移动 */
    stageMousemove(evt) {
      var { bx, by, show } = this.selector;
      var mx = evt.x - bx;
      var my = evt.y - by;
      if (show && (mx > 5 || my > 5)) {
        this.selector.w = mx;
        this.selector.h = my;
      }
    },
    /* 画布鼠标抬起 */
    stageMouseup(event) {
      this.selector.show = false;
      this.selector.w = 0;
      this.selector.h = 0;
      this.selector.bx = 0;
      this.selector.by = 0;
      event.preventDefault();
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
  computed: {
    ...mapGetters(["stage"]),
  },
};
