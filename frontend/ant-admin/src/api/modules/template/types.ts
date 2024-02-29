export interface Template {
  templateId: string;
  templateName: string;
  resolutionId: string;
  templateColor: string;
  templateData?: any;
  imgSrc: string;
  share: '0' | '1';
  major: string;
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

interface Resolution {
  resolutionId: string;
  width: number;
  height: number;
  code: string;
  color: string;
  description: string;
  dpi: number;
  mode: string;
  scale: number;
  toRotate: number;
}

interface GoodsList {
  label: string;
  value?: any;
}
