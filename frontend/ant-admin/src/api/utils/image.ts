import type { COLOR } from '@/views/painter/types/enum';
import axios from 'axios';
import type { Feedback } from '../config/types';
export type BarcodeParams = {
  bgcolor: string;
  showText: boolean;
  text: string;
  textColor: string;
  w: number;
  h: number;
  margin: number;
};

export type QrcodeParams = {
  text: string;
  /* 二维码的大小 */
  size: number;
  bgcolor: COLOR;
  textColor: COLOR;
  margin: number;
};

export const previewBarCode = (data: BarcodeParams) => {
  return axios.post<Feedback>(`/template/template/previewBarCode`, data);
};
/* 预览二维码 */
export const previewQrCode = (data: QrcodeParams) => {
  return axios.post<Feedback>(`/template/template/previewQrCode`, data);
};
