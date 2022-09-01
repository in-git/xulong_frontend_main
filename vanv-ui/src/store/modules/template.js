const state = {
  /* 模板 */
  stage: {
    w: 640,
    h: 384,
    parent: false,
    resizable: false,
    draggable: false,
    x: 0,
    y: 0,
    scale: 1,
    /* 父元素宽度 */
    pw: 0,
    /* 父元素高度 */
    ph: 0,
  },
  templateList: [],
  /* 右键菜单 */
  contextmenu: {
    x: 100,
    y: 100,
    show: false,
    list: [],
  },
};
/* 设置属性 */
function setAttr(state, { keyName, kv }) {
  for (const key in kv) {
    state[keyName][key] = kv[key];
  }
  console.log(state.stage);
}
const mutations = {
  // map:{w:12}
  setStage(state, kv) {
    setAttr(state, {
      keyName: "stage",
      kv,
    });
  },
  /* 重置画布 */
  resetStage(state) {
    let { pw, ph, w, h } = state.stage;
    state.stage.x = pw / 2 - w / 2;
    state.stage.y = ph / 2 - h / 2;
    console.log(state.stage.y, pw, ph);
    state.stage.scale = 1;
  },
  showContextmenu(state,kv) {
    setAttr(state, {
      keyName: "contextmenu",
      kv,
    });
    
  },
  hideContextmenu(stage) {
    stage.contextmenu.show = false;
  },
};

const actions = {};

export default {
  namespaced: true,
  state,
  mutations,
  actions,
};
