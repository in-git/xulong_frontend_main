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
/* 框选中的元素ID列表 */
export const setSelectedList = function(idList){
  this.$store.commit("templateAddon/setSelectedList",idList)
}
