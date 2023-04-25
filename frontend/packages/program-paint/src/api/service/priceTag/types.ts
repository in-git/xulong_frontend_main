export interface Tag {
  tagId: string;
  tagCode: string;
  goodsId: string ;
  templateId: string;
  mac: null|string;
  tagResolution: string;
  stationId: string;
  tagColor: string;
  bindMode: boolean;
  bindingTime: string;
  lastUpdateTime: string;
  lastOnlineTime: string;
  status: string;
  rssi: number;
  refreshTimes: number;
  imgSrc: string;
  soc: number;
  centigrade: number;
  power: number;
  rate: number;
  fwVersion: string;
  type: string;
  deptId: string;
  stationName: string;
  stationNum: string;
  goodsName: string;
  templateName: string;
  resolutionDesc: string;
  resolutionWidth: number;
  resolutionHeight: number;
  vlast: number;
  light?:boolean
}
