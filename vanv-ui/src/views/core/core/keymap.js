import {
  setStage,
  setShapeConfig,
  add,
  deleteCurrentShape,
  setRedo,
  setUndo,
  setActive,
  deleteSelectedShapes, 
} from "../mixin/store";
import { uuid } from "in-func";
import { togglePreview } from "../mixin/addon.store";
export default {
  computed: {
    keyMap() {
      return {
        /* 按下空格拖拽 */
        space: {
          keydown: () => {
            setStage.call(this, { draggable: true });
          },
          keyup: () => {
            setStage.call(this, { draggable: false });
          },
        },
        /* ESC取消 */
        esc: () => {
          setStage.call(this, { draggable: false });
          togglePreview.call(this);
        },
        /* SHIFT键锁定横轴竖轴 */
        shift: {
          keydown: () => {
            setShapeConfig.call(this, {
              lockAspectRatio: true,
            });
          },
        },
        "shift+a": {
          keydown: () => {
            setShapeConfig.call(this, {
              axis: "x",
            });
          },
        },
        "shift+s": {
          keydown: () => {
            setShapeConfig.call(this, {
              axis: "y",
            });
          },
        },

        alt: {
          keydown: () => {
            // setShapeConfig.call(this, {
            //   axis: "y",
            // });
          },
        },
        /* 复制 */
        "ctrl+c": () => {
          copyShape.call(this);
        },
        /* 删除 */
        delete: () => {
          /* 删除框选中的图形 */

          if (this.selectedGroup.list.length > 0) {
            deleteSelectedShapes.call(this)
          } else {
            /* 删除单个激活的图形 */
            if (!this.active) return;
            deleteCurrentShape.call(this);
          }
        },
        /* 撤销 */
        "ctrl+z": () => {
          setUndo.call(this);
        },
        "ctrl+shift+z": () => {
          setRedo.call(this);
        },
        "ctrl+x": () => {
          setActive.call(this, this.active);
          console.log(this.active);
          deleteCurrentShape.call(this);
        },
        "ctrl+v": () => {
          copyShape.call(this);
        },
        /* 箭头移动 */
        left: () => {
          if (this.active) {
            if (this.active.x - 1 < 0) return;
            setShapeConfig.call(this, {
              x: --this.active.x,
            });
          }
        },
        right: () => {
          var { w: maxWidth } = this.stage;

          if (this.active) {
            if (this.active.x + 1 > maxWidth) return;
            setShapeConfig.call(this, {
              x: ++this.active.x,
            });
          }
        },
        up: () => {
          if (this.active) {
            setShapeConfig.call(this, {
              y: --this.active.y,
            });
          }
        },
        down: () => {
          if (this.active) {
            setShapeConfig.call(this, {
              y: ++this.active.y,
            });
          }
        },
      };
    },
  },
};
function copyShape() {
  this.active.id = uuid();
  this.active.x += 5;
  this.active.y += 5;
  this.active.active = false;
  this.active.parent = true;
  add.call(this, JSON.parse(JSON.stringify(this.active)));
}
