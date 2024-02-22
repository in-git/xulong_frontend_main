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
  imageBox: {
    show: false,
  },
  /* 关闭弹出的组件 */
  mouseupEvent: null,
  /* 右侧配置展示 */
  configPageType: 0,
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
  /* 显示图片容器 */
  showImageBox(state) {
    state.imageBox.show = true;
  },
  /* 关闭图片容器 */
  closeImageBox(state) {
    state.imageBox.show = false;
  },
};

export default {
  namespaced: true,
  state,
  mutations,
};
