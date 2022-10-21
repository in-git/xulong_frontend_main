import undoRedoManager from "../mixin/redo.undo";
import { setPageType } from "./addon.store";
import { getById, getMaxIndex } from "./store.utils";

/* 设置整体画布 */
export const setStage = function (value) {
  this.$store.commit("template/setStage", value);
};
/* 放大缩小 */
export const zoom = function (number) {
  if (number > 1000 || number < 0.6) return;
  this.$store.commit("template/setStage", { scale: number });
};
/* 重置 */
export const resetStage = function () {
  this.$store.commit("template/resetStage");
};
/* 重置 */
export const stageToCenter = function () {
  this.$store.commit("template/stageToCenter");
};

/* 添加值 */
export const add = function (shape) {
  if (this.templateList.length === 0) {
    shape.z = 1;
  } else {
    shape.z = getMaxIndex.call(this) + 1;
  }
  setId.call(this, shape.id);
  undoRedoManager.execute(
    () => this.$store.commit("template/addShape", shape),
    () => this.$store.commit("template/remove", shape),
    shape
  );
  setPageType.call(this,1)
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
  var item = getById.call(this, this.id);
  undoRedoManager.execute(
    () => this.$store.commit("template/deleteCurrentShape"),
    () => this.$store.commit("template/addShape", item),
    item
  );
  setId.call(this, null);
};
/* 根据ID设置值 */
export const setById = function (id, config) {
  console.log(config);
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

/* 设置模板列表 */
export const setTemplateList = function (list) {
  this.$store.commit("template/setTemplateList", list);
};

/* 根据ID删除值 */
export const deleteById = function (id) {
  this.$store.commit("template/deleteById", id);
};
