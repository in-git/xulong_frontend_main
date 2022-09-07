const state = {
  /* 模板样式配置 */
  stage: {
    /* 画布宽度 */
    w: 640,
    /* 画布高度 */
    h: 384,
    /* 是否允许超出父级元素? */
    parent: false,
    /* 可调整大小? */
    resizable: false,
    /* 可拖拽? */
    draggable: false,
    /* 双重锁定拖拽? */
    canDrag: false,
    /* 在画布外失焦? */
    preventDeactivation: false,
    /* 以下均为前端交互数据 */
    /* 画布x轴 */
    x: 0,
    /* 画布y轴 */
    y: 0,
    /* 画布放大倍数 */
    scale: 1,
    /* 父元素宽高 */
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
  preview: {
    show: false,
  },
};
/* 设置属性 */
function setAttr(state, { keyName, kv }) {
  for (const key in kv) {
    state[keyName][key] = kv[key];
  }
}
const mutations = {
  setStage(state, kv) {
    console.log(state.stage);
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
  setById(state, { id, config }) {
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
    if (!state.active) {
      state.active = {};
    }
    for (const key in config) {
      state.active[key] = config[key];
    }
  },
  /* 根据当前ID设置图形的属性 */
  setShapeConfig(state, config) {
    state.templateList = state.templateList.filter((item) => {
      if (item.id == state.id) {
        for (const key in config) {
          item[key] = config[key];
        }
      }
      return item;
    });
  },
  /* 清空画布 */
  clearStage(state) {
    state.templateList = [];
  },
  /* 设置模板 */
  setTemplateList(state, list) {
    state.templateList = list;
  },
  /* 删除当前激活的图形 */
  deleteCurrentShape(state) {
    if (!state.active) return;
    state.templateList = state.templateList.filter((item) => {
      return item.id !== state.active.id;
    });
  },
  togglePreview(state){
    state.preview = !state.preview
  }
};

export default {
  namespaced: true,
  state,
  mutations,
};
