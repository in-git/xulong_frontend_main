import type { IQuery, TableResponse } from '@/api/config/types';
import axios from 'axios';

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
  label: any;
  goodsList: any[];
  display: '0' | '1';
  conn: '0' | '1';
}

export const mediaQueue = (query?: IQuery) => {
  return axios.get<TableResponse<MediaQueue>>(`/media/queue/list`, {
    params: query,
  });
};
