/* 设置整体画布 */
export const setStage = function (valueMap) {
  this.$store.commit("template/setStage", valueMap);
};

export const zoom = function (number) {
  if (number > 3 || number < 0.6) return;
  console.log(number > 3, number < 0.6);
  this.$store.commit("template/setStage", { scale: number });
};

export const resetStage = function () {
  this.$store.commit("template/resetStage");
};
