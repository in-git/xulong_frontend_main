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
  },
  templateList: [],
};
/* 设置属性 */
function setAttr(state, { keyName, kv }) {
  for (const key in kv) {
    state[keyName][key] = kv[key];
  }
}
const mutations = {
  // map:{w:12}
  setStage(state, kv) {
    setAttr(state, {
      keyName: "stage",
      kv,
    });
  },
  resetStage(state) {
    state.stage.x = 0;
    state.stage.y = 0;
    state.stage.scale = 1;
  },
};

const actions = {};

export default {
  namespaced: true,
  state,
  mutations,
  actions,
};
