import { uuid } from "@/views/core/mixin/utils";

const state = {
  /* 模板样式配置 */
  stage: {
    /* 模板名称 */
    name: "模板" + uuid().slice(0, 8),
    /* 画布宽度 */
    w: 640,
    /* 画布高度 */
    h: 428,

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
    /* 关键字,用于辨别导入文件 */
    keyword: "template",
    /* 画布超出裁剪类型 */
    overflow: false,
    /* 已绑定的价签列表 */
    deviceList: [],
    /* 描述尺寸信息 */
    desc: "",
    /* 预览图 */
    imgSrc: "",
    /*
      更新模式|新增模式
      更新:true
      新增:false
    */
    mode: false,
    /* 价签尺寸ID */
    templateResolution: "",
    /* 设备颜色 */
    deviceColor: "黑白红",
    id: "",
  },
  templateList: [],

  id: "",
  /* 激活图形的参数 */
  // active: undefined,
  /* 框选中的数组 */
  selectedGroup: {
    list: [],
    w: 0,
    h: 0,
    x: 0,
    y: 0,
    show: false,
  },

};
/* 设置属性 */
function setAttr(state, { keyName, config }) {
  for (const key in config) {
    state[keyName][key] = config[key];
  }
}
const mutations = {
  setStage(state, config) {
    setAttr(state, {
      keyName: "stage",
      config,
    });
  },
  /* 重置画布 */
  resetStage(state) {
    let { pw, ph, w, h } = state.stage;
    state.stage.x = pw / 2 - w / 2;
    state.stage.y = ph / 2 - h / 2;
    state.stage.scale = 1;
  },
  /* 画布居中 */
  stageToCenter(state) {
    let { pw, ph, w, h } = state.stage;
    state.stage.x = pw / 2 - w / 2;
    state.stage.y = ph / 2 - h / 2;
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
    if (!state.id) return;
    state.templateList = state.templateList.filter((item) => {
      return item.id !== state.id;
    });
  },
  /* 删除框选的图片 */
  deleteSelectedShapes(state) {
    state.templateList = state.templateList.filter((item) => {
      if (
        !state.selectedGroup.list.find((id) => {
          if (id === item.id) return item;
        })
      ) {
        return item;
      }
    });
  },
  /* 设置框选 */
  setSelectedGroup(state, config) {
    setAttr(state, {
      keyName: "selectedGroup",
      config,
    });
    // state.selectedGroup = config;
  },
  setSelectedGroupList(state, list) {
    state.selectedGroup.list = list;
  },
  /* 重置框选 */
  resetSelectedGroup(state) {
    state.selectedGroup.list = [];
    state.selectedGroup.w = 0;
    state.selectedGroup.h = 0;
    state.selectedGroup.x = 0;
    state.selectedGroup.y = 0;
    state.selectedGroup.show = false;
  },
  deleteById(state, id) {
    state.templateList = state.templateList.filter((item) => {
      return item.id !== id;
    });
    state.id = null;
  },
  resetStageConfig(state) {
    state.stage = {
      /* 模板名称 */
      name: "模板" + uuid().slice(0, 8),
      /* 画布宽度 */
      w: 640,
      /* 画布高度 */
      h: 428,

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
      /* 关键字,用于辨别导入文件 */
      keyword: "template",
      /* 画布超出裁剪类型 */
      overflow: false,
      /* 已绑定的价签列表 */
      deviceList: [],
      /* 描述尺寸信息 */
      desc: "",
      /* 预览图 */
      imgSrc: "",
      /*
        更新模式|新增模式
        更新:true
        新增:false
      */
      mode: false,
      /* 价签尺寸ID */
      templateResolution: "",
      /* 设备颜色 */
      deviceColor: "黑白红",
      id: "",
    }
  }
};

export default {
  namespaced: true,
  state,
  mutations,
};
