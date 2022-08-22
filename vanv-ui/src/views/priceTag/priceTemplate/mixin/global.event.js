import { hideSelection } from './base.event';
import { clearMultipleSelect, enlargement, removeById, removeShape, setActive, setAdvancedConfig, shrinkage } from './store.utils';
const redo = require("js-undo-redo")
/* 全局事件，windows 按键相关 ,事件以win开头 */
const keyMap = {
    Delete() {
        var { idList } = this.multipleSelect;
        if (idList.length > 0) {
            idList.forEach(id => {
                removeById.call(this, parseInt(id));
                clearMultipleSelect.call(this);
            })
            hideSelection();
            return
        }
        else if (this.active >= 0) {
            removeShape.call(this, this.active);
        }
        setActive.call(this, -1);
    },
    Escape() {
        hideSelection()
    },
}
/* window按下 */
export const winKeydown = function () {
    window.addEventListener("keydown", () => {
        var key = event.key;
        event.cancelBubble = true;
        !!keyMap[key] && keyMap[key].call(this, key);
        if (event.ctrlKey && event.key === "z") {
            redo.undo()
        }
        if (event.keyCode === 32) {
            setAdvancedConfig.call(this, { key: "draggable", value: true })
            document.body.style.cursor = "move";
        }
    });
    window.addEventListener("keyup", () => {
        setAdvancedConfig.call(this, { key: "draggable", value: false })
        document.body.style.cursor = "default";
    })
}

/* 右键菜单 */
export const winContextmenu = function () {
    window.addEventListener("contextmenu", () => {
        event.preventDefault();
    });
}

export const winWheel = function () {
    window.addEventListener("wheel", (event) => {
        if (!event.ctrlKey) return
        if (event.deltaY < 0) {
            enlargement.call(this, this.stageConfig.scale + .1)
        } else {
            shrinkage.call(this, this.stageConfig.scale - .1)
        }
        event.preventDefault()
    }, { passive: false })
}