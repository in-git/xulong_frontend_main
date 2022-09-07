import undoRedoManager from "../mixin/redo.undo";
/* 设置整体画布 */
export const setStage = function (value) {
  this.$store.commit("template/setStage", value);
};
/* 放大缩小 */
export const zoom = function (number) {
  if (number > 3 || number < 0.6) return;
  this.$store.commit("template/setStage", { scale: number });
};
/* 重置 */
export const resetStage = function () {
  this.$store.commit("template/resetStage");
};
/* 显示菜单 */
export const showContextmenu = function (x, y, list) {
  this.$store.commit("templateAddon/showContextmenu", {
    show: true,
    x,
    y,
    list,
  });
};
/* 隐藏菜单 */
export const hideContextmenu = function () {
  this.$store.commit("templateAddon/hideContextmenu");
};
/* 添加值 */
export const add = function (shape) {
  undoRedoManager.execute(
    () => this.$store.commit("template/addShape", shape),
    () => this.$store.commit("template/remove", shape),
    shape
  );
};

export const setRedo = function () {
  // undoRedoManager.redo();
  undoRedoManager.redo();
  setStatus.call(this);
};

export const setUndo = function () {
  // undoRedoManager.undo();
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
};
/* 根据ID设置值 */
export const setById = function (id, config) {
  this.$store.commit("template/setById", { id, config });
};
export const togglePreview = function () {
  this.$store.commit("templateAddon/togglePreview");
};
