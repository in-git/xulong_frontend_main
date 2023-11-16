import { SelectOptionData } from '@arco-design/web-vue';

export interface ITemplate {
  templateId?: string;
  templateName: string;
  resolutionId?: string;
  templateColor: string;
  templateData: null | any; // 根据实际情况改变类型
  imgSrc: string;
  scale: number;
  deptId: string;
  genre: '0' | '1';
  resolution: {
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
}
export type TemplateStatistics = {
  desc: string;
  options: SelectOptionData[];
  resolutionId: string;
  templateId: string;
};
