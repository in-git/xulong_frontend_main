import { mapGetters } from "vuex";
import { hideContextmenu, showContextmenu } from "../../mixin/addon.store";
import { clearStage, resetStage, setStage } from "../../mixin/store";

/* 主画布的相关操作 */
export default {
  data() {
    return {
      /* 菜单列表 */
      contextmenuList: [
        {
          text: "复原面板位置",
          icon: "el-icon-refresh-left",
          isChecked: false,
          action: () => {
            resetStage.call(this);
            hideContextmenu.call(this);
          },
        },
        {
          text: "手动调整画布尺寸",
          icon: "el-icon-star-off",
          isChecked: false,
          action: (that) => {
            setStage.call(this, {
              resizable: true,
              active: true,
            });
            hideContextmenu.call(this);
          },
        },
        {
          text: "清空画布",
          icon: "el-icon-delete",
          isChecked: false,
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
      /* 分组 */
      group: {
        w: 0,
        h: 0,
        x: 0,
        y: 0,
        show: false,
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
      if (show) {
        /* 框选显示逻辑 */
        if (mx < 0) {
          this.selector.x = evt.x;
          this.selector.w = Math.abs(mx);
        } else {
          this.selector.x = bx;
          this.selector.w = mx;
        }
        if (my < 0) {
          this.selector.y = evt.y;
          this.selector.h = Math.abs(my);
        } else {
          this.selector.y = by;
          this.selector.h = Math.abs(my);
        }
        /* 框选判断逻辑 */
        this.templateList.forEach((node) => {
          console.log(node);
          var { x: r1 } = node;
          var { x: r2 } = this.selector;
        });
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
