
export const setActiveObject = function (config) {
    this.$store.commit("template/setActiveObject", config)
}

/**************************
   1.   设置任何形状的属性 
   2.   map:{
            key: "width", 
            value: "100"
        }      
***************************/
export const setShapeInfo = function (key, value) {
    this.$store.commit("template/setShapeInfo", { key, value })
}
/* 根据ID删除图形 */
export const removeById = function (id) {
    this.$store.commit("template/removeById", id)
}

/* 根据索引设置信息 */
export const setShapeInfoByIndex = function (index, key, value) {
    this.$store.commit("template/setShapeInfoByIndex", { index, key, value })
}
export const setAttrById = function (id, key, value) {
    this.$store.commit("template/setAttrById", { id, key, value })
}
/* ***** 模板操作 ***** */
export const addShape = function (info) {
    this.$store.commit("template/setTemplateJSON", info)
}
/* 根据索引删除图形 */
export const removeShape = function (index) {
    this.$store.commit("template/removeShape", index)
}

/* 设置激活 */
export const setActive = function (index) {
    this.$store.commit("template/setActive", index)
}

export const setId = function (id) {
    this.$store.commit("template/setId", id)
}
/* 设置 */
export const setStageConfig = function (config) {
    this.$store.commit("template/setStageConfig", config)
}

export const setTemplateJSON = function (json) {
    json.forEach(data => {
        this.$store.commit("template/setTemplateJSON", data)
    });
}
export const resetTemplateJSON = function (data) {
    this.$store.commit("template/resetTemplateJSON", data)
}
/* 清除模板数据 */
export const clearTemplateJSON = function (json) {
    this.$store.commit("template/clearTemplateJSON", json)
}

export const setmultipleSelect = function (domList, idList, klass) {
    this.$store.commit("template/setmultipleSelect", { domList, idList, klass })
}

export const clearMultipleSelect = function () {
    this.$store.commit("template/clearMultipleSelect")
}

export const removeShapeByConfig = function (config) {
    this.$store.commit("template/removeShapeByConfig", config)
}
/* 放大比例 */
export const enlargement = function (ratio) {
    this.$store.commit("template/enlargement", ratio)
}

export const shrinkage = function (ratio) {
    this.$store.commit("template/shrinkage", ratio)
}
export const showRule = function (_boolean) {
    this.$store.commit("template/showRule", _boolean)
}
/* 高级功能配置 */
export const setAdvancedConfig = function (kv) {
    this.$store.commit("template/setAdvancedConfig", kv)
}
/* 根据id,key,value设置值 */
export const setShapeInfoById = function (id, key, value) {
    this.$store.commit("template/setShapeInfoById", { id, key, value })
}