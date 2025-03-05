export interface MediaQueue {
  queueId: string;
  mediaId: string;
  resolutionId: string;
  goodsId: string;
  goodsName: string;
  barCode: string;
  retailPrice: null;
  memberPrice: null;
  salePrice: null;
  sendTime: string;
  doneTime: null;
  retryTimes: null;
  status: string;
  triggerType: string;
  deptId: string;
  nlast: number;
}

export interface Media {
  mediaId: string;
  mac: string;
  status: string;
  location: string;
  uri: null;
  refreshTimes: null;
  lastUpdateTime: null;
  lastOnlineTime: null;
  templateId: null;
  resolutionId: string;
  deptId: string;
  fwVersion: string;
  storeName: null;
  goodsName: null;
  share: null;
  barcode: null;
  templateName: null;
  resolutionDesc: null;
  resolutionWidth: number;
  resolutionHeight: number;
  nlast: string;

  goodsList: any[];
  label: string | string[];
  display: string;
  offsetX: number;
  offsetY: number;
  brightness: number;
  volume: number;
  screenFlip: number;
  conn: string;
}
