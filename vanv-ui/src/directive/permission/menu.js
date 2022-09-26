/* 针对全局菜单做的一些处理 */
export default {
  inserted(el, binding, vnode) {
    console.log("runsss", vnode);
    window.addEventListener("mousedown", mousedown.bind(this, el, vnode));
  },
  unbind() {
    window.removeEventListener("mousedown", mousedown);
  },
};

function mousedown(el, vnode) {
  const event = window.event;
  /* 在外面点击则关闭 */
  if (event.buttons === 1 && !el.contains(event.target)) {
    vnode.context.menu.show = false;
  } else {
  }
}
