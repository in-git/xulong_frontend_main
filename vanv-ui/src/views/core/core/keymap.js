import { setStage, setShapeConfig, add, deleteCurrentShape, togglePreview } from "../mixin/store";
import { uuid } from "in-func";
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
            console.log("up");
            setStage.call(this, { draggable: false });
          },
        },
        /* ESC取消 */
        esc: () => {
          setStage.call(this, { draggable: false });
          togglePreview.call(this)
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
            console.log("down");
            setShapeConfig.call(this, {
              axis: "x",
            });
          },
        },
        "shift+s": {
          keydown: () => {
            console.log("down");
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
          console.log(this.active);
          add.call(this,JSON.parse( JSON.stringify(this.active)));
        },
        /* 删除 */
        "delete":()=>{
          deleteCurrentShape.call(this)
        }
      };
    },
  },
};
