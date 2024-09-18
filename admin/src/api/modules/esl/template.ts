import type { IQuery, IResponse, TableResponse } from '@/api/config/types';
import type { LabelValueType } from 'ant-design-vue/es/vc-tree-select/interface';
import axios from 'axios';
export interface ITemplate {
  templateId?: string;
  templateName: string;
  resolutionId?: string;
  templateColor: string;
  templateData: null | any; // 根据实际情况改变类型
  imgSrc: string;
  scale: number;
  deptId: string;
  share: '0' | '1';
  resolution?: {
    resolutionId: string;
    width: number;
    height: number;
    description: string;
    dpi: number;
    scale: number;
    toRotate: number;
  };
  resolutionDesc: string;
  resolutionWidth: number;
  resolutionHeight: number;
  templateList: Array<any>;
  /* 是否是主模板 */
  major: any;
  goodsList?: any[];
}
export type TemplateStatistics = {
  desc: string;
  options: LabelValueType[];
  resolutionId: string;
  templateId: string;
};
const prefix = '/template/template';

export const listTemplate = (query?: IQuery) => {
  return axios.get<TableResponse<ITemplate>>(`${prefix}/list`, { params: query });
};

export const listMarket = (query?: IQuery) => {
  return axios.get(`${prefix}/market`, { params: query });
};

export const previewTpl = (data: any) => {
  return axios.post<IResponse<string>>(`${prefix}/previewTpl`, data);
};

export const addTpl = (data: { stage: any; templateList: string[] }) => {
  return axios.post(`${prefix}/addTpl`, data);
};

export const getTemplate = (id: string) => {
  return axios.get<IResponse<ITemplate>>(`${prefix}/${id}`);
};

export const saveTpl = (data: { stage: any; lcd: boolean }, immediately = false) => {
  return axios.post(`${prefix}/saveTpl`, data, { params: { immediately } });
};

export const updateTemplate = (data: ITemplate) => {
  return axios.put<IResponse<any>>(`${prefix}`, data);
};

export const delTemplate = (id: Array<string | number>) => {
  return axios.delete<IResponse<any>>(`${prefix}/${id}`);
};

export const copyTemplate = (data: { copyList: string[]; rename: string }) => {
  return axios.post<IResponse>(`${prefix}/copy`, data);
};

export const refOptions = (id: string) => {
  return axios.get<IResponse<any>>(`${prefix}/refOptions`, {
    params: { scope: 3, templateId: id },
  });
};

export const getBoundCount = (id: string) => {
  return axios.get<IResponse<any>>(`${prefix}/getBoundCount`, { params: { templateId: id } });
};

export const templateQuery = (queryType?: 0) => {
  return axios.get<IResponse<TemplateStatistics[]>>(`${prefix}/query`, { params: { queryType } });
};
