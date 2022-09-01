/* 设置整体画布 */
export const setStage = function (value) {
  this.$store.commit("template/setStage", value);
};

export const zoom = function (number) {
  if (number > 3 || number < 0.6) return;
  console.log(number > 3, number < 0.6);
  this.$store.commit("template/setStage", { scale: number });
};

export const resetStage = function () {
  this.$store.commit("template/resetStage");
};

export const showContextmenu = function (x, y, list) {
  this.$store.commit("template/showContextmenu", {
    show: true,
    x,
    y,
    list,
  });
};
export const hideContextmenu = function () {
  this.$store.commit("template/hideContextmenu");
};
