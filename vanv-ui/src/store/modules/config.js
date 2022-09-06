/* 所有图形都会有的公共属性 */
const state = {
  config: {
    /* 禁止用户选择 */
    disableUserSelect: false,
    /* 在画布外面点击失焦 */
    preventDeactivation: false,
    /* 锁定 */
    lock: false,
    /* x轴 */
    x: 0,
    /* y轴 */
    y: 0,
    /* 宽度 */
    w: 40,
    /* 高度 */
    h: 40,
    /* 是否被激活 */
    active: true,
    // 是否禁止拖拽
    draggable: true,
    // 是否禁止改变大小
    resizable: true,
    // zIndex
    z: 0,
    /* 控制手柄显示 */
    handles: ["tl", "tm", "tr", "mr", "br", "bm", "bl", "ml"],
    /* 拖拽偏移 */
    grid: [1, 1],
    /* 最小高度 */
    minHeight: 0,
    /* 最小宽度 */
    minWidth: 0,
    /* 唯一ID */
    id: "",
    /* 是否显示 */
    show: true,
    /* 禁止超出父元素 */
    parent: true,
    /* 吸附距离 */
    snapTolerance: 5,
    /* 允许吸附 */
    snap: true,
    /* 子元素 */
    children: [],
    /* 是否禁止重叠 */
    isConflictCheck: false,
    /* 允许横轴,竖轴移动 */
    axis: "both",
    /* 等比缩放 */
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
