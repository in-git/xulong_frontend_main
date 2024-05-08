import type { Resolution } from '../resolution/types';

export interface Template {
  templateId: string;
  templateName: string;
  resolutionId: string;
  templateColor: string;
  templateData?: any;
  imgSrc: string;
  share: '0' | '1';
  major: '0' | '1';
  split: string;
  alias: string;
  scale: number;
  deptId: string;
  createTime: string;
  updateTime?: string;
  storeName?: any;
  disable: boolean;
  goodsList: GoodsList[];
  resolution?: Resolution;
  resolutionDesc: string;
  resolutionWidth: number;
  resolutionHeight: number;
  templateList?: TemplateList[];
}

interface TemplateList {
  param: string;
  template: string;
}

interface GoodsList {
  label: string;
  value?: any;
}
