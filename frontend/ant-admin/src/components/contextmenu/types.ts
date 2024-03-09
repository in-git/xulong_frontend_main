export type ContextmenuData = {
  title: string;
  action: (...arg: any) => any;
  icon?: any;
  disabled?: boolean;
};

export type ContextmenuConfig = {
  left: number;
  top: number;
  show: boolean;
  contextmenu: ContextmenuData[];
  /* 目标节点,右键菜单挂到这个位置 */
  target?: HTMLElement | undefined;
  data: any;
};
