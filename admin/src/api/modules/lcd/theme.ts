import type { IQuery, IResponse, TableResponse } from '@/api/config/types';
import axios from 'axios';

export interface ThemeData {
  themeName: string;
  width: number;
  height: number;
  background: string;
  themeBoard: string;
  video?: any;
  image: DragBox[];
}

const baseURL = '/theme/template';

export const listTheme = (query?: IQuery) => {
  return axios.get<TableResponse<LcdTheme>>(`${baseURL}/list`, { params: query });
};

export interface DragBox {
  x: number;
  y: number;
  w: number;
  h: number;
  /* 用于区分主题模板 */
  templateId: string;
  /* 预览图 */
  imageSrc: string;
  /* 用于增删改查 */
  id: string;
  /* 是否可移动 */
  draggable: boolean;
  /* 是否可调整大小 */
  resizable: boolean;
  /* 商品ID */
  productIds: string[];
  /* 模板名 */
  name: string;
  /* 层级 */
  z: number;
  /* 版本号 */
  version: number;
  scale: number;
}
export interface LcdTheme {
  themeId: string;
  themeName: string;
  themeBoard: string;
  deptId: null;
  width?: number;
  height?: number;
  background: string;
  image: DragBox[];
  scale: number;
  imgSrc: string;
  category: string;
  share: '0' | '1';
  major: '0' | '1';
}

export const getTheme = (id: string) => {
  return axios.get<IResponse<LcdTheme>>(`${baseURL}/${id}`);
};

export const createTheme = (data: Partial<ThemeData>) => {
  return axios.post(`${baseURL}`, data);
};

export const updateTheme = (data: Partial<ThemeData>) => {
  return axios.put(`${baseURL}`, data);
};

export const deleteTheme = (ids: string[]) => {
  return axios.delete(`${baseURL}/${ids.join(',')}`);
};

export const previewTheme = (goodsId: string, componentId: string) => {
  return axios.get(`/theme/component/preview`, { params: { componentId, goodsId } });
};

export const themeFunc = (id: string) => {
  return axios.get(`/theme/template/func/${id}`);
};
