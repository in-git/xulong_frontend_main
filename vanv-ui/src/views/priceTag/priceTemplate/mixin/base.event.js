
/* 基础事件，包含框选 */

import { setActiveObject, setmultipleSelect } from "./store.utils";

/* 框选 */
export const selectRect = function () {
    var rect = document.querySelector(".select-area");
    if (!rect) {
        rect = document.createElement("div");
        rect.className = "select-area";
        document.body.append(rect);
    }

    this.$nextTick(() => {
        var that = this;
        window.addEventListener("mousedown", (evt) => {
            showSelection();
            /* 当点击区域不为画布中心时,不执行操作 */
            if (evt.target.classList.contains("canvas")) {
                rect.style.width = 0;
                rect.style.height = 0;
                var selectList = new Set;
                selectList.clear();
                document.addEventListener("mousemove", mousemove);
                document.addEventListener("mouseup", mouseup);
                rect.style.left = evt.x + "px";
                rect.style.top = evt.y + "px";
                function mousemove(event) {
                    var shapeList = document.querySelectorAll(".draggable-resizable");
                    shapeList.forEach(dom => {
                        var r1 = rect.getBoundingClientRect();
                        var r2 = dom.getBoundingClientRect();
                        /* 碰撞检测 */
                        if (r1.bottom > r2.top && r1.right > r2.left && r1.left < r2.right && r1.top < r2.bottom) {
                            selectList.add(dom)
                        }
                    })

                    rect.style.width = event.x - evt.x + 'px';
                    rect.style.height = event.y - evt.y + 'px';

                    if ((event.y - evt.y) < 0) {
                        rect.style.top = event.y + 'px';
                        rect.style.height = -(event.y - evt.y) + 'px';
                    }
                    if ((event.x - evt.x) < 0) {
                        rect.style.left = event.x + 'px';
                        rect.style.width = -(event.x - evt.x) + 'px';
                    }
                }
                function mouseup(_evt) {
                    rect.style.display = "none"
                    document.removeEventListener("mousemove", mousemove);
                    document.removeEventListener("mouseup", mouseup);
                    hideSelection()
                    that.$nextTick(() => {
                        var div = document.querySelector(".select-area");
                        /* 计算上下左右最大值最小值 */
                        var position = {
                            right: [],
                            bottom: [],
                            left: [],
                            top: []
                        }
                        for (const dom of selectList) {
                            var info = dom.getBoundingClientRect();
                            position.left.push(info.left);
                            position.right.push(info.right);
                            position.top.push(info.top);
                            position.bottom.push(info.bottom);
                        }
                        showSelection();
                        var domList = Array.from(selectList).map(dom => dom.getAttribute("data-key"));
                        var idList = Array.from(selectList).map(dom => dom.id);
                        setmultipleSelect.call(that,
                            domList,
                            idList,
                            "multipleSelect",

                        );
                        if (selectList.size > 0) {
                            setActiveObject.call(that, {
                                class: "multipleSelect",
                            })
                        }


                        var right = Math.max(...position.right);
                        var left = Math.min(...position.left);
                        var top = Math.min(...position.top);
                        var bottom = Math.max(...position.bottom);

                        var width = right - left;
                        var height = bottom - top;
                        div.style.height = height + 10 + "px";
                        div.style.left = left - 5 + "px";
                        div.style.width = width + 10 + "px";
                        div.style.top = top - 5 + "px";
                    })
                }

            }
        })
    })
}

/* 显示选择区域 */
function showSelection() {
    var selectArea = document.querySelector(".select-area");
    selectArea.style.display = "block"

}
/* 隐藏选择区域 */
export function hideSelection() {
    var selectArea = document.querySelector(".select-area");
    selectArea.style.width = 0
    selectArea.style.height = 0
    selectArea.style.display = "none"
}
