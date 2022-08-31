const state = {
  stage: {
    /* 放大缩小界面 */
    scale: 1,
    w: 640,
    h: 384,
    parent: true,
    /* 默认禁止调整大小 */
    resizable: false,
    x: 0,
    y: 0,
  },
  templateList: [],
};

const mutations = {};

const actions = {};

export default {
  namespaced: true,
  state,
  mutations,
  actions,
};
