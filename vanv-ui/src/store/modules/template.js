const state = {
  /* 模板 */
  stage: {
    w: 640,
    h: 384,
    parent: false,
    resizable: false,
    draggable: false,
    canDrag: false,
    x: 0,
    y: 0,
    scale: 1,
    /* 父元素宽度 */
    pw: 0,
    ph: 0,
    /* 用于拖拽的坐标 */
    px: 0,
    py: 0,
  },
  templateList: [],
  /* 右键菜单 */
  contextmenu: {
    x: 100,
    y: 100,
    show: false,
    list: [],
  },
  id: "",
  active: null,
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
  /* 重置画布 */
  resetStage(state) {
    let { pw, ph, w, h } = state.stage;
    state.stage.x = pw / 2 - w / 2;
    state.stage.y = ph / 2 - h / 2;
    state.stage.scale = 1;
  },
  /* 显示菜单 */
  showContextmenu(state, kv) {
    setAttr(state, {
      keyName: "contextmenu",
      kv,
    });
  },
  /* 隐藏菜单 */
  hideContextmenu(stage) {
    stage.contextmenu.show = false;
  },
  /* 添加数据 */
  addShape(state, shape) {
    state.templateList.push(shape);
  },
  /* 删除数据 */
  remove(state, shape) {
    state.templateList = state.templateList.filter((item) => {
      return item.id !== shape.id;
    });
  },

  /* 子项配置 */
  setById(state, id, config) {
    state.templateList = state.templateList.filter((item) => {
      if (item.id === id) {
        for (const key in config) {
          item[key] = config[key];
        }
      }
      return item;
    });
  },
  /* 设置ID */
  setId(state, id) {
    state.id = id;
  },
  /* 设置当前激活的属性 */
  setActive(state, config) {
    if (!state.active ) {
      state.active = {};
    }
    for (const key in config) {
      state.active[key] = config[key];
    }
    // console.log(state.active);
  },
  setShapeConfig(state, config) {
    state.templateList = state.templateList.filter((item) => {
      if (item.id == state.id) {
        for (const key in config) {
          item[key] = config[key];
          // state.active[key] = config[key];
          console.log(state.active);
        }
      }
      return item;
    });
    console.log(state.templateList);
  },
};

const actions = {};

export default {
  namespaced: true,
  state,
  mutations,
  actions,
};
