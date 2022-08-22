import { getDicts } from '@/api/system/dict/data';
const state = {
    /* 当前选中的图形 */
    activeObject: null,
    activeId: null,
    /* 全局设置 */
    stageConfig: {
        width: 600,
        height: 600,
        backgroundColor: "#fff",
        sizeDictValue: "4",
        colorDictValue: "2",
        templateName: "模板" + new Date().getTime(),
        /* 画布缩放 */
        scale: 1,
        showDashline: false,
    },
    advancedConfig: {
        showRule: true,
        /* 是否允许外层画布拖拽,影响核心画布的使用 */
        draggable: false,
        /* 外层画布拖拽的距离 */
        x: 220,
        y: 200,
    },
    templateJSON: [],
    /* 当前激活元素的索引 */
    active: -1,
    resolution: {
        dictValue: undefined,
        dictLabel: undefined,
        width: undefined,
        height: undefined,
        inch: undefined,
        pixel: undefined,
        list: [],
        selectList: []
    },
    tagColor: {
        dictValue: undefined,
        dictLabel: undefined,
        remark: undefined,
        color: undefined,
        list: [],
        selectList: []
    },
    /* 多选 */
    multipleSelect: {
        domList: [],
        idList: [],
        class: null,
    },
    rotateCanvas: false,
}

const mutations = {
    setActiveObject(state, config) {
        state.activeObject = config;
    },
    /* 场景 */
    setStageConfig(state, config) {
        for (let key in config) {
            state.stageConfig[key] = config[key];
        }
    },
    /* 设置任何形状的属性 */
    setShapeInfo(state, map) {
        if (!state.templateJSON[state.active]) return
        state.templateJSON[state.active][map.key] = map.value;
    },
    /**************************
        1.根据索引设置值
        2.参数.map:{
            index:索引,
            key:索引,
            value:值
        }
    ***************************/
    setShapeInfoByIndex(state, map) {
        state.templateJSON[map.index][map.key] = map.value;
    },
    /* 通过ID设置属性 */
    setAttrById(state, attr) {
        var { id, key, value } = attr;
        state.templateJSON.forEach((item, index) => {
            if (item.id == id) {
                state.templateJSON[index][key] = value
            }
        })
    },
    /* 元素操作 */

    /* 添加一个元素  */
    setTemplateJSON(state, config) {
        state.templateJSON.push(config);
    },
    resetTemplateJSON(state, json) {
        state.templateJSON = json
    },
    /* 删除一个元素  */
    removeShape(state, index) {
        state.templateJSON = state.templateJSON.filter((item, i) => {
            return i !== index
        })
    },
    /* 删除一个元素  */
    removeById(state, index) {
        state.templateJSON = state.templateJSON.filter((item, i) => {
            return item.id != index
        })
    },
    /* 根据ID设置值 */
    setShapeInfoById(state, { id, key, value }) {
        state.templateJSON.forEach((item, i) => {
            if (item.id == id) {
                item[key] = value
            }
        })
    },
    /* 设置激活元素 */
    setActive(state, index) {
        state.active = index;
    },
    setId(state, id) {
        state.activeId = id;
    },
    /* 设置价签基本属性 */
    setResolution(state, config) {
        state.resolution[config.key] = config.value;
    },
    /* 设置价签颜色 */
    setTagColor(state, config) {
        state.tagColor[config.key] = config.value;
    },
    /* 清除模板数据 */
    clearTemplateJSON(state) {
        state.templateJSON = []
    },
    setmultipleSelect(state, config,) {
        state.multipleSelect.domList = config.domList;
        state.multipleSelect.class = config.class;
        state.multipleSelect.idList = config.idList;
    },
    /* 旋转画布 */
    setRotateCanvas(state, flag) {
        state.rotateCanvas = flag;
    },
    removeShapeByConfig(state, config) {
        state.templateJSON = state.templateJSON.filter((item) => {
            return item.id != config.id
        });
    },
    clearMultipleSelect(state) {
        state.multipleSelect.domList = [];
        state.multipleSelect.idList = [];
        state.multipleSelect.class = null;
    },
    /* 放大 */
    enlargement(state, ratio) {
        if (ratio > 3.51) return;
        state.stageConfig.scale = ratio;
    },
    /* 缩小 */
    shrinkage(state, ratio) {
        if (ratio < 1) return;
        state.stageConfig.scale = ratio;
    },
    showRule(state, _boolean) {
        state.advancedConfig.showRule = _boolean;
    },
    setAdvancedConfig(state, { key, value }) {
        state.advancedConfig[key] = value;
    }
}

const actions = {
    /* 获取价签尺寸 */
    async tagResolution({ _, state }) {
        var res = await getDicts("tag_resolution");
        state.resolution.list = res.data
    },
    /* 价签颜色 */
    async tagColor({ _, state }) {
        var res = await getDicts("tag_color");
        state.tagColor.list = res.data;
    }
}

export default {
    namespaced: true,
    state,
    mutations,
    actions
}
