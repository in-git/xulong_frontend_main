const getters = {
  sidebar: state => state.app.sidebar,
  size: state => state.app.size,
  device: state => state.app.device,
  visitedViews: state => state.tagsView.visitedViews,
  cachedViews: state => state.tagsView.cachedViews,
  token: state => state.user.token,
  avatar: state => state.user.avatar,
  name: state => state.user.name,
  introduction: state => state.user.introduction,
  roles: state => state.user.roles,
  permissions: state => state.user.permissions,
  permission_routes: state => state.permission.routes,
  topbarRouters: state => state.permission.topbarRouters,
  defaultRoutes: state => state.permission.defaultRoutes,
  sidebarRouters: state => state.permission.sidebarRouters,

  // 模板
  activeObject: state => state.template.activeObject,
  activeId: state => state.template.activeId,
  stageConfig: state => state.template.stageConfig,
  rect: state => state.template.rect,
  text: state => state.template.text,
  templateJSON: state => state.template.templateJSON,
  active: state => state.template.active,
  resolution: state => state.template.resolution,
  tagColor: state => state.template.tagColor,
  multipleSelect: state => state.template.multipleSelect,//多选
  rotateCanvas: state => state.template.rotateCanvas,//旋转画布
  advancedConfig: state => state.template.advancedConfig,
}
export default getters
