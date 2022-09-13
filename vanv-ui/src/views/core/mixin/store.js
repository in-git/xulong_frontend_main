import undoRedoManager from "../mixin/redo.undo";
/* 设置整体画布 */
export const setStage = function (value) {
  this.$store.commit("template/setStage", value);
};
/* 放大缩小 */
export const zoom = function (number) {
  if (number > 4.1 || number < 0.6) return;
  this.$store.commit("template/setStage", { scale: number });
};
/* 重置 */
export const resetStage = function () {
  this.$store.commit("template/resetStage");
};

export const getMaxZIndex = function () {
  var zArr = this.templateList.reduce((acc, item) => {
    acc.push(item.z);
    return acc;
  }, []);
  return Math.max(...zArr);
};
/* 添加值 */
export const add = function (shape) {
  if (this.templateList.length === 0) {
    shape.z = 1;
  } else {
    shape.z = getMaxZIndex.call(this) + 1;
  }
  setActive.call(this, shape);
  setId.call(this, shape.id);
  undoRedoManager.execute(
    () => this.$store.commit("template/addShape", shape),
    () => this.$store.commit("template/remove", shape),
    shape
  );
};

export const setRedo = function () {
  undoRedoManager.redo();
  undoRedoManager.redo();
  setStatus.call(this);
};

export const setUndo = function () {
  undoRedoManager.undo();
  undoRedoManager.undo();
  setStatus.call(this);
};

export function setStatus() {
  this.$store.commit("templateAddon/setUndo", undoRedoManager.canUndo);
  this.$store.commit("templateAddon/setRedo", undoRedoManager.canRedo);
}

/* 设置激活的ID */
export const setId = function (id) {
  this.$store.commit("template/setId", id);
};

/* 设置激活的属性 */
export const setActive = function (config) {
  this.$store.commit("template/setActive", config);
};
/* 撤销属性改变 */
export const redoAttr = function (config) {
  undoRedoManager.execute(
    () => {
      this.$store.commit("template/setShapeConfig", config);
    },
    () => {
      this.$store.commit("template/setShapeConfig", config);
    },
    config
  );
};
export const setShapeConfig = function (config) {
  this.$store.commit("template/setShapeConfig", config);
};
/* 清空画布 */
export const clearStage = function (list) {
  if (this.templateList.length === 0) {
    this.$message.info("画布中没有内容,不需要清空");
    return;
  }
  this.$alert("将会清空画布", "警告", {
    confirmButtonText: "确定",
    type: "warning",
  })
    .then(() => {
      undoRedoManager.execute(
        () => {
          this.$store.commit("template/clearStage", []);
        },
        () => {
          console.log("撤销", list);
          this.$store.commit("template/setTemplateList", list);
        },
        list
      );
      setId.call(this, null);
      this.$message({
        type: "success",
        message: `清除成功`,
      });
    })
    .catch((err) => {});
};
/* 删除激活的图形 */
export const deleteCurrentShape = function () {
  setActive.call(this, null);
  undoRedoManager.execute(
    () => this.$store.commit("template/deleteCurrentShape"),
    () => this.$store.commit("template/addShape", this.active),
    this.active
  );
  setId.call(this, null);
};
/* 根据ID设置值 */
export const setById = function (id, config) {
  this.$store.commit("template/setById", { id, config });
};
/* 删除框选的图形 */
export const deleteSelectedShapes = function () {
  this.$store.commit("template/deleteSelectedShapes");
};
/* 清空框选组 */
export const resetSelectedGroup = function () {
  this.$store.commit("template/resetSelectedGroup");
};
/* 设置框选参数 */
export const setSelectedGroup = function (config) {
  this.$store.commit("template/setSelectedGroup", config);
};
/* 根据ID获取信息 */
export const getById = function (id) {
  return this.templateList.find((item) => {
    if (item.id === id) return item;
  });
};
/* 设置模板列表 */
export const setTemplateList = function (list) {
  this.$store.commit("template/setTemplateList", list);
};
