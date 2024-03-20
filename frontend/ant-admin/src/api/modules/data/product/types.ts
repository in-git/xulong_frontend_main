export interface Product {
  goodsId: string;
  goodsName: string;
  sku?: any;
  barCode: string;
  salesUnit?: any;
  retailPrice?: any;
  memberPrice?: any;
  salePrice?: any;
  specif?: any;
  grade?: any;
  origin?: any;
  stock?: any;
  model?: any;
  itemNo?: any;
  promotionBegin?: any;
  promotionEnd?: any;
  productionDate?: any;
  warehouse?: any;
  freightSpace?: any;
  shelfLife?: any;
  mode?: any;
  qrcodeUrl?: any;
  refreshTimes: string;
  goodsPhoto?: any;
  category?: any;
  department: string;
  share: string;
  deptId: string;
  storeName?: any;
  createTime: string;
  disable: boolean;
  lastUpdate: string;
  tagCount?: any;
  expands?: any;
}
export interface ExpandsFields {
  expandId?: any;
  goodsId?: any;
  fieldId: string;
  value?: any;
  fieldCode: string;
  fieldName: string;
  status: string;
}
