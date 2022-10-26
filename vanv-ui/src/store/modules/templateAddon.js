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
  /* 右侧配置展示 */
  configPageType: 0,
  /* 展示进度的模块 */
  process: {
    /* 显示模块 */
    show: false,
    // 当前的进程
    current: 0,
  },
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
  closePreview(state) {
    state.preview.show = false;
  },
  openPreview(state) {
    state.preview.show = true;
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
  setPreview(state, src) {
    state.preview.src = src;
  },
  /* 设置配置页面类型,切换模板,属性,图层 */
  setPageType(state, type) {
    state.configPageType = type;
  },
  /* 打开预览组件 */
  openProcess(state) {
    state.process.show = true;
  },
  /* 关闭预览组件 */
  closeProcess(state) {
    state.process.show = false;
  },
};

export default {
  namespaced: true,
  state,
  mutations,
};
