export interface Tag {
  tagId: string;
  tagCode: string;
  goodsId?: any;
  templateId?: string;
  mac?: any;
  resolutionId: string;
  stationId?: any;
  tagColor: '0' | '1' | '2';
  tagModel: string;
  bindMode: string;
  bindingTime?: string;
  lastUpdateTime?: any;
  lastOnlineTime?: any;
  status: string;
  rssi: number;
  refreshTimes?: any;
  imgSrc?: string;
  soc: number;
  centigrade?: any;
  power?: any;
  rate?: any;
  fwVersion?: any;
  fwTarget: string;
  location: string;
  deptId: string;
  storeName?: any;
  upgraded: string;
  stationName?: any;
  stationNum?: any;
  goodsName?: any;
  share?: string;
  barcode?: any;
  templateName?: string;
  resolutionDesc: string;
  resolutionWidth: number;
  resolutionHeight: number;
  nlast: number;
  goodsList: GoodsList[];
}

interface GoodsList {
  label: string;
  value?: any;
}
