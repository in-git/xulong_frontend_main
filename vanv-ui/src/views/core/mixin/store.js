import undoRedoManager from "../mixin/redo.undo";
/* 设置整体画布 */
export const setStage = function (value) {
  this.$store.commit("template/setStage", value);
};
/* 放大缩小 */
export const zoom = function (number) {
  if (number > 8 || number < -3) return;
  this.$store.commit("template/setStage", { perspective: number });
};
/* 重置 */
export const resetStage = function () {
  this.$store.commit("template/resetStage");
};
/* 显示菜单 */
export const showContextmenu = function (x, y, list) {
  this.$store.commit("template/showContextmenu", {
    show: true,
    x,
    y,
    list,
  });
};
/* 隐藏菜单 */
export const hideContextmenu = function () {
  this.$store.commit("template/hideContextmenu");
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
  undoRedoManager.redo();
  setStatus.call(this);
};
export const setUndo = function () {
  undoRedoManager.undo();
  setStatus.call(this);
};
export function setStatus() {
  this.$store.commit("redo/setUndo", undoRedoManager.canUndo);
  this.$store.commit("redo/setRedo", undoRedoManager.canRedo);
}
