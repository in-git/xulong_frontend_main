import type { Feedback, IQuery, ITableResponse } from '@/api/config/types';
import axios from 'axios';

export interface Station {
  stationId: string;
  stationNum: string;
  stationName: string;
  stationIp: string;
  mac: string;
  status: string;
  deptId: string;
  rangeTag: number;
  sendTimes: number;
  createTime: string;
  retainSend: number;
}

export const listStation = (query?: IQuery) => {
  return axios.get<ITableResponse<Station>>('/station/station/list', {
    params: query,
  });
};

export const queryStation = () => {
  return axios.get<Feedback<Station[]>>('/station/station/query');
};
