export interface Goods {
  goodsId: string;
  goodsName: string;
  barCode: string;
  salesUnit: null | string;
  retailPrice: number;
  memberPrice: null | number;
  salePrice: null | number;
  qrcodeUrl: null | string;
  refreshTimes: string;
  goodsPhoto: null | string;
  deptId: string;
  createTime: string;
  expands: null | any; // 或具体定义 expends 的结构
}
