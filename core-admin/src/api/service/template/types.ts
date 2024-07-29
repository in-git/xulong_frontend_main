import { SelectOptionData } from "@arco-design/web-vue";

// eslint-disable-next-line no-shadow
export enum ENUM_MAJOR {
  MAIN = "0",
  SUB = "1"
}
export interface ITemplate {
  templateId?: string;
  templateName: string;
  resolutionId?: string;
  templateColor: string;
  templateData: null | any; // 根据实际情况改变类型
  imgSrc: string;
  scale: number;
  deptId: string;
  share: "0" | "1";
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
  templateList: Array<any>;
  /* 是否是主模板 */
  major: ENUM_MAJOR;
  goodsList?: any[];
}
export type TemplateStatistics = {
  desc: string;
  options: SelectOptionData[];
  resolutionId: string;
  templateId: string;
};
