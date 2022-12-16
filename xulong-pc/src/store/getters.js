const getters = {
  sidebar: (state) => state.app.sidebar,
  langMap: (state) => state.app.lang,
  size: (state) => state.app.size,
  device: (state) => state.app.device,
  visitedViews: (state) => state.tagsView.visitedViews,
  cachedViews: (state) => state.tagsView.cachedViews,
  token: (state) => state.user.token,
  avatar: (state) => state.user.avatar,
  name: (state) => state.user.name,
  introduction: (state) => state.user.introduction,
  roles: (state) => state.user.roles,
  permissions: (state) => state.user.permissions,
  permission_routes: (state) => state.permission.routes,
  topbarRouters: (state) => state.permission.topbarRouters,
  defaultRoutes: (state) => state.permission.defaultRoutes,
  sidebarRouters: (state) => state.permission.sidebarRouters,

  /* 模板相关 */
  stage: (state) => state.template.stage,
  /* 所有配置 */
  templateList: (state) => state.template.templateList,

  /* 激活的ID */
  id: (state) => state.template.id,
  active: (state) => state.template.active,
  /* 框选 */
  selectedGroup: (state) => state.template.selectedGroup,
  /* 全局配置 */
  config: (state) => state.config.config,
  /* end */
  /* 模板附加操作 */
  /* 预览界面 */
  preview: (state) => state.templateAddon.preview,
  /* 撤销反撤销 */
  status: (state) => state.templateAddon.status,
  /* 右键菜单 */
  contextmenu: (state) => state.templateAddon.contextmenu,
  /* 鼠标弹起事件,用于关闭弹窗 */
  mouseupEvent: (state) => state.templateAddon.mouseupEvent,
  /* 配置页面类型 */
  configPageType: (state) => state.templateAddon.configPageType,
  /* 图片容器 */
  imageBox: (state) => state.templateAddon.imageBox,
  /* end */
};
export default getters;
