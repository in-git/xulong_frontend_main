export interface Resolution {
  resolutionId?: string;
  width: number|undefined;
  height: number|undefined;
  description: number|undefined;
  dpi: number;
  mode: string;
  scale: number;
  toRotate: number;
  show?:boolean
}
