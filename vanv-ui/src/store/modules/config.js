const state = {
  config: {
    disableUserSelect: false,
    preventDeactivation: false,
    /* 锁定 */
    lock: false,
    x: 0,
    y: 0,
    w: 40,
    h: 40,
    /* 是否被激活 */
    active: true,
    // 是否禁止拖拽
    draggable: true,
    // 是否禁止改变大小
    resizable: true,
    // zIndex
    z: 0,
    handles: ["tl", "tm", "tr", "mr", "br", "bm", "bl", "ml"],
    /* 拖拽偏移 */
    grid: [1, 1],
    minHeight: 0,
    minWidth: 0,
    id: "",
    /* 是否显示 */
    show: true,
    parent: true,
    /* 吸附距离 */
    snapTolerance: 5,
    snap: true,

    /* 子元素 */
    children: [],
    isConflictCheck: false,
    axis: "both",
    lockAspectRatio: false,
  },
};

const mutations = {};

const actions = {};

export default {
  namespaced: true,
  state,
  mutations,
  actions,
};
