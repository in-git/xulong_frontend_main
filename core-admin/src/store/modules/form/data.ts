export const tableConfigData = {
  columnResizable: true,
  /* 允许拖拽 */
  /* 是否显示边框 */
  bordered: {
    wrapper: false,
    cell: true,
    headerCell: false,
    bodyCell: false
  },
  /* 是否显示选中效果 */
  hoverable: true,

  /* 固定宽高 */
  tableLayoutFixed: false,
  /* 尺寸 */
  size: "small" as any,
  /* 是否显示表头 */
  showHeader: true,
  stripe: false,
  /* 显示跳转页 */
  pagination: {
    showJumper: true,
    /* 显示页大小 */
    showPageSize: true,
    /* 显示全部 */
    showTotal: true,
    /* 显示更多 */
    showMore: true,
    /* 简单模式 */
    simple: true
  },
  height: 720,
  pagePosition: "bottom" as any
};

export const getTableConfig = () => {
  return JSON.parse(JSON.stringify(tableConfigData));
};
