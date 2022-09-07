import {
  setStage,
  setShapeConfig,
  add,
  deleteCurrentShape,
  setRedo,
  setUndo,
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
          this.active.id = uuid();
          this.active.x += 5;
          this.active.y += 5;
          this.active.active = false;
          this.active.parent = true;
          console.log(this.active);
          add.call(this, JSON.parse(JSON.stringify(this.active)));
        },
        /* 删除 */
        delete: () => {
          deleteCurrentShape.call(this);
        },
        /* 撤销 */
        "ctrl+z": () => {
          setUndo.call(this);
        },
        "ctrl+shift+z": () => {
          setRedo.call(this);
        },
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
