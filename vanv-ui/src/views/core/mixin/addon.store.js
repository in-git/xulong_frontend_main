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
export const setPreview = function (config) {
  // config={show,src}
  this.$store.commit("templateAddon/setPreview", config);
};
export const setPageType = function (type) {
  this.$store.commit("templateAddon/setPageType", type);
};
