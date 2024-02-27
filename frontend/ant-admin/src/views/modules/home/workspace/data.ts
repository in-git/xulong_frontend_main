import allocate from '../assets/allocate.png';
import audit from '../assets/audit.png';
import font from '../assets/font.png';

export const tabs = [
  {
    title: '标签批量绑定',
    key: '1',
    desc: '同时绑定一批(商品,模板,标签),且更新标签',
  },
  {
    title: '商品批量添加',
    key: '2',
    desc: '录入一批商品到系统',
  },
  {
    title: '商品批量改价',
    key: '3',
    desc: '修改一批商品价格,且更新标签',
  },
];
export const menus = [
  {
    title: '分配标签',
    key: 'allocate',
    img: allocate,
  },
];
export const adminFunctions = [
  {
    title: '审核',
    img: audit,
  },
  {
    title: '字体',
    img: font,
  },
];
