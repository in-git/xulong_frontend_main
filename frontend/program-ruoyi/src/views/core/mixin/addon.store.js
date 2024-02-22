export const togglePreview = function () {
  this.$store.commit("templateAddon/togglePreview");
};
/* 隐藏菜单 */
export const hideContextmenu = function () {
  this.$store.commit("templateAddon/hideContextmenu");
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
/* 是否显示预览界面 */
export const setPreview = function (src) {
  this.$store.commit("templateAddon/setPreview", src);
};
/* 打开预览界面 */
export const openPreview = function () {
  this.$store.commit("templateAddon/openPreview");
};
/* 关闭预览界面 */
export const closePreview = function () {
  this.$store.commit("templateAddon/closePreview");
};
/* 设置页面类型 */
export const setPageType = function (type) {
  this.$store.commit("templateAddon/setPageType", type);
};
export const openProcess = function () {
  this.$store.commit("templateAddon/openProcess");
};
export const closeProcess = function(){
  this.$store.commit("templateAddon/closeProcess");
}
export const showImageBox = function(){
  this.$store.commit("templateAddon/showImageBox");
}
export const closeImageBox = function(){
  this.$store.commit("templateAddon/closeImageBox");
}
