import { mapGetters } from "vuex";
import {
  hideContextmenu,
  openPreview,
  setPageType,
  showContextmenu,
} from "../../mixin/addon.store";
import {
  clearStage,
  resetStage,
  setById,
  setStage,
  setSelectedGroup,
  resetSelectedGroup,
  setId,
} from "../../mixin/store";
import { collide } from "../../mixin/utils";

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
          action: () => {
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
        /* 预览 */
        {
          text: "预览画布",
          icon: "el-icon-eye",
          isChecked: false,
          action: () => {
            openPreview.call(this);
            hideContextmenu.call(this);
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
        /* 选中的元素列表 */
        list: new Set(),
      },
    };
  },
  methods: {
    stageDragover() {
      var event = window.event;
      event.preventDefault();
      this.dragMode = true;
    },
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
    /* 选择框拖拽 */
    selectDrag(x, y) {
      var mx = this.group.x - x;
      var my = this.group.y - y;
      Array.from(this.group.list).filter((id) => {
        var { x: bx, y: by } = this.templateList.find((item) => {
          if (item.id === id) {
            return item;
          }
        });
        setById.call(this, id, { x: bx - mx, y: by - my });
      });
      this.group.x = x;
      this.group.y = y;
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
        !!target.closest(".selected-rect") ||
        this.stage.draggable ||
        event.buttons !== 1
      ) {
        return;
      } else {
        setPageType.call(this, 0);
        /* 框选组 */
        this.group.show = false;
        this.group.w = 0;
        this.group.h = 0;
        this.group.list = new Set();
        resetSelectedGroup.call(this);
        /* 拖拽的框 */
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
          var dom = document.getElementById(node.id);
          var info = dom.getBoundingClientRect();
          var rect1 = {
            w: info.width,
            h: info.height,
            y: info.y,
            x: info.x,
          };
          if (collide(rect1, this.selector)) {
            this.group.list.add(node.id);
          }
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
      var list = [];
      var groupList = Array.from(this.group.list);

      /* 当只选中一个时 */
      if (this.group.list.size == 1) {
        this.group.show = false;
        var id = Array.from(this.group.list)[0];
        setId.call(this, id);
        setPageType.call(this, 1);
        return;
      }
      groupList.filter((id) => {
        this.templateList.filter((el) => {
          if (el.id === id) {
            list.push({
              x: el.x,
              y: el.y,
              bottom: el.y + el.h,
              right: el.x + el.w,
            });
          }
        });
      });
      var parmas = list.reduce(
        (acc, item) => {
          function sort(arr) {
            return arr.sort((a, b) => {
              return a - b;
            });
          }
          /* 添加 */
          acc.l.push(item.x);
          acc.t.push(item.y);
          acc.r.push(item.right);
          acc.b.push(item.bottom);

          /* 排序 */
          acc.l = sort(acc.l);
          acc.t = sort(acc.t);
          acc.r = sort(acc.r);
          acc.b = sort(acc.b);
          return acc;
        },
        {
          l: [],
          t: [],
          r: [],
          b: [],
        }
      );

      this.group.x = Math.min(...parmas.l);
      this.group.y = Math.min(...parmas.t);
      var gw = Math.max(...parmas.r) - this.group.x;
      var gh = Math.max(...parmas.b) - this.group.y;

      if (gw < 5 || gh < 5) return;
      this.group.w = gw;
      this.group.h = gh;
      this.group.show = true;
      this.group.list = Array.from(this.group.list);
      event.preventDefault();
      setSelectedGroup.call(this, this.group);
    },
    /* 设置父元素宽高 */
    setParentInfo() {
      var stageEl = document.getElementById("stage")
      let w = stageEl.offsetWidth;
      let h = stageEl.offsetHeight;
      setStage.call(this, {
        pw: w,
        ph: h,
      });
    },
    /* 主画布右键菜单 */
    stageContenxtmenu(event) {
      setPageType.call(this, 2);
      showContextmenu.call(this, event.x, event.y, this.contextmenuList);
    },
  },
  computed: {
    ...mapGetters(["stage"]),
  },
};
