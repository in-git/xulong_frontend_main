const state = {
  status: {
    undo: false,
    redo: false,
  },
  /* 预览界面显示 */
  preview: {
    show: false,
    src: "",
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
  /* 配置页面类型 */
  configPageType: 1,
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
  /* 是否显示预览界面 */
  setPreview(state, config) {
    state.preview.show = config.show;
    state.preview.src = config.src;
  },
  /* 设置配置页面类型,切换模板,属性,图层 */
  setPageType(state, type) {
    state.configPageType = type;
  },
};

export default {
  namespaced: true,
  state,
  mutations,
};
