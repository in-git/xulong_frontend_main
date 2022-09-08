const state = {
  status: {
    undo: false,
    redo: false,
  },
  /* 预览界面显示 */
  preview: {
    show: false,
  },
  /* 右键菜单 */
  contextmenu: {
    x: 100,
    y: 100,
    show: false,
    list: [],
  },
  /* 关闭弹出的组件 */
  mouseupEvent: null,
  /* 框选中的数组 */
  selectedList: [],
};
/* 设置属性 */
function setAttr(state, { keyName, kv }) {
  for (const key in kv) {
    state[keyName][key] = kv[key];
  }
}
const mutations = {
  /* 撤销 */
  setUndo(state, value) {
    state.status.undo = value;
  },
  /* 反撤销 */
  setRedo(state, value) {
    state.status.redo = value;
  },
  /* 切换预览显示 */
  togglePreview(state) {
    state.preview.show = !state.preview.show;
  },
  /* 显示菜单 */
  showContextmenu(state, kv) {
    setAttr(state, {
      keyName: "contextmenu",
      kv,
    });
  },
  /* 隐藏菜单 */
  hideContextmenu(state) {
    state.contextmenu.show = false;
  },
  /* 设置鼠标抬起的事件 */
  setMouseup(state, event) {
    state.mouseupEvent = event;
  },
  /*  */
  setSelectedList(state, idList) {
    state.selectedList = idList;
  },
};

export default {
  namespaced: true,
  state,
  mutations,
};
