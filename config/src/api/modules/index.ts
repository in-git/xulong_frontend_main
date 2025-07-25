import type { SQL, Store } from '@/views/Connection/types';
import axios from 'axios';
import type { IResponse } from './types';
type LabelValue = {
  label: string;
  value: string;
  children?: LabelValue[];
  selectable?: boolean;
};
/* 
database(数据库接口),scale(秤接口),api(api接口)
*/
export const fetchOptions = (type: 'database' | 'scale' | 'api' | string) =>
  axios.get<IResponse<LabelValue[]>>(`/dataType/${type}`, {
    params: {
      type,
    },
  });
interface DataToBeMatched {
  origin: string;
  target: string;
}
/* 获取待匹配的数据 */
export const retrieveTheDataToBeMatched = () =>
  axios.get<IResponse<DataToBeMatched[]>>(`/dataZhiYingConfig`);

type IDataConfig = {
  dataType: string;
} & SQL;
export const dataConfig = (data: IDataConfig) =>
  axios.post<IResponse<DataToBeMatched[]>>(`/dataConfig`, data);

export const apiConfig = (apiType: string) =>
  axios.get<
    IResponse<{
      data: SQL;
    }>
  >(`/apiConfig/${apiType}`);

interface IStoreResponse {
  sunlux: string;
}

export const fieldConfig = (data: DataToBeMatched[]) =>
  axios.post<IResponse<IStoreResponse>>('/fieldConfig', data);

export const accountConfig = (data: Store) => axios.post<IResponse>('/accountConfig', data);
export const getToken = (data: Store) => axios.post<IResponse>('/getToken', data);
